package com.kiri.uikit.color

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter

/**
 * 현재 색상 모드. KiriTheme이 정하고, KiriColor/KiriComponentColor가 읽는다.
 *
 * 토큰을 쓰는 코드가 Composable 밖(그리기 람다, 기본 인자 등)에도 있어서
 * CompositionLocal 대신 스냅샷 상태로 둔다. Compose 안에서 읽으면 모드가 바뀔 때 다시 그려진다.
 * 한 화면 안에서 두 모드를 동시에 쓸 수는 없다.
 */
object KiriColorMode {
    var isLight: Boolean by mutableStateOf(false)
        internal set
}

// 다크 값은 기존 앱 색을 유지하고, 라이트 값은 Figma KIRI / Semantic의 Light 모드를 따른다
internal fun themed(dark: Color, light: Color): Color = if (KiriColorMode.isLight) light else dark

/**
 * 라이트 모드에서만 아이콘 이미지에 색을 입힌다. 다크에서는 null 이라 이미지 원래 색이 그대로 나온다.
 * 다크 배경에 맞춰 만든 PNG 아이콘을 라이트에서 Figma 색으로 맞출 때 쓴다.
 */
fun lightOnlyTint(color: Color): ColorFilter? = if (KiriColorMode.isLight) ColorFilter.tint(color) else null
