package com.kiri.feature.detail.presentation

import android.content.Context
import android.content.pm.PackageManager
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.kiri.domain.mission.model.GeoLocation
import com.kiri.uikit.color.KiriColor
import com.naver.maps.geometry.LatLng
import com.naver.maps.map.CameraPosition
import com.naver.maps.map.CameraUpdate
import com.naver.maps.map.MapView
import com.naver.maps.map.NaverMapOptions
import com.naver.maps.map.NaverMapSdk
import com.naver.maps.map.overlay.Marker

// 상세 화면 장소 지도를 그리는 방법. UI 테스트는 실제 지도(네트워크·클라이언트 ID 필요) 대신 가짜를 넣는다
val LocalMissionLocationMap = staticCompositionLocalOf<@Composable (GeoLocation, Modifier) -> Unit> {
    { location, modifier -> NaverLocationMap(location, modifier) }
}

// 장소 지도 박스 (Figma 11886:2497, 가로 꽉 참 × 183). 손가락으로 지도를 움직이고 확대할 수 있다.
// 지도를 누르고 있는 동안에는 화면 세로 스크롤이 지도 조작을 가로채지 않도록 onTouchingChange 로 알린다
@Composable
internal fun MissionLocationMap(
    location: GeoLocation,
    onTouchingChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val currentOnTouchingChange by rememberUpdatedState(onTouchingChange)
    Box(
        modifier
            .testTag("mission_location_map")
            // 지도보다 먼저(Initial) 눌림을 보기만 하고 소비하지 않아, 지도는 그대로 제스처를 받는다
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    currentOnTouchingChange(true)
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                        } while (event.changes.any { it.pressed })
                    } finally {
                        currentOnTouchingChange(false)
                    }
                }
            },
    ) {
        LocalMissionLocationMap.current(location, Modifier)
    }
}

// 네이버 지도에 장소를 마커로 찍는다. 클라이언트 ID 가 없으면(local.properties 미설정) 시안의 빈 박스를 보여준다
@Composable
internal fun NaverLocationMap(location: GeoLocation, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val hasClient = remember(context) { context.hasNaverMapClientId() }
    if (!hasClient) {
        Box(modifier.background(KiriColor.Bg.Tertiary).testTag("mission_location_map_placeholder"))
        return
    }
    val latLng = LatLng(location.latitude, location.longitude)
    val mapView = remember(context) {
        val options = NaverMapOptions()
            .camera(CameraPosition(latLng, DEFAULT_ZOOM))
            // 세로 스크롤 화면 안에 있어 SurfaceView 대신 TextureView 로 그린다 (스크롤 중 지도가 비거나 겹쳐 보이지 않게)
            .useTextureView(true)
            // 박스가 작아 확대 버튼·축척 바는 숨기고, 두 손가락으로 확대한다. 기울이기는 막는다
            .zoomControlEnabled(false)
            .scaleBarEnabled(false)
            .tiltGesturesEnabled(false)
        MapView(context, options).apply { onCreate(null) }
    }
    MapViewLifecycle(mapView)
    // 장소가 바뀌면 마커와 화면 중심을 옮긴다
    DisposableEffect(mapView, latLng) {
        val marker = Marker().apply { position = latLng }
        mapView.getMapAsync { map ->
            map.moveCamera(CameraUpdate.scrollTo(latLng))
            marker.map = map
        }
        onDispose { marker.map = null }
    }
    AndroidView(factory = { mapView }, modifier = modifier)
}

// MapView 는 화면 생명주기를 직접 전달해야 지도를 그리고 멈추고 정리한다
@Composable
private fun MapViewLifecycle(mapView: MapView) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(lifecycle, mapView) {
        var started = false
        var resumed = false
        var destroyed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (!started) { mapView.onStart(); started = true }
                Lifecycle.Event.ON_RESUME -> if (!resumed) { mapView.onResume(); resumed = true }
                Lifecycle.Event.ON_PAUSE -> if (resumed) { mapView.onPause(); resumed = false }
                Lifecycle.Event.ON_STOP -> if (started) { mapView.onStop(); started = false }
                Lifecycle.Event.ON_DESTROY -> if (!destroyed) { mapView.onDestroy(); destroyed = true }
                else -> Unit
            }
        }
        // 지금 상태까지의 이벤트(ON_START·ON_RESUME)를 바로 받는다
        lifecycle.addObserver(observer)
        onDispose {
            lifecycle.removeObserver(observer)
            // 화면에서 지도가 빠지면(다른 화면으로 이동 등) 거꾸로 정리한다
            if (resumed) mapView.onPause()
            if (started) mapView.onStop()
            if (!destroyed) mapView.onDestroy()
        }
    }
}

private fun Context.hasNaverMapClientId(): Boolean = runCatching {
    val info = packageManager.getApplicationInfo(packageName, PackageManager.GET_META_DATA)
    !info.metaData?.getString(NaverMapSdk.METADATA_NAME_NCP_KEY_ID).isNullOrBlank()
}.getOrDefault(false)

// 건물·골목이 보이는 정도
private const val DEFAULT_ZOOM = 16.0
