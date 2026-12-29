package com.kiri.feature.detail.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.unit.dp
import com.kiri.domain.mission.model.GeoLocation
import com.kiri.feature.detail.model.DetailUiState
import com.kiri.uikit.KiriTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// 상세 상단의 설명 문단과 장소 지도 (Figma 11886:2450). 실제 네이버 지도 대신 가짜 지도를 넣는다
class MissionLocationMapTest {
    @get:Rule val compose = createComposeRule()

    private val location = GeoLocation(37.5284, 126.9327)
    private val drawn = mutableListOf<GeoLocation>()

    private fun show(state: DetailUiState) {
        compose.setContent {
            KiriTheme {
                CompositionLocalProvider(
                    LocalMissionLocationMap provides { location, modifier ->
                        drawn += location
                        Box(modifier.fillMaxSize().testTag("fake_map"))
                    },
                ) {
                    MissionDetailScreen(state, {})
                }
            }
        }
    }

    @Test
    fun showsDescriptionAndMapForPlaceWithCoordinates() {
        show(
            DetailUiState(
                false,
                figmaDetailSample().copy(description = "한강을 따라 걷는 축제예요.", location = location),
            ),
        )

        compose.onNodeWithTag("mission_description").assertIsDisplayed()
        compose.onNodeWithText("한강을 따라 걷는 축제예요.").assertIsDisplayed()
        compose.onNodeWithTag("mission_location_map").performScrollTo().assertIsDisplayed()
            .assertHeightIsEqualTo(183.dp)
        compose.onNodeWithTag("fake_map", useUnmergedTree = true).assertIsDisplayed()
        assertTrue(drawn.isNotEmpty())
        assertEquals(location, drawn.last())
    }

    @Test
    fun hidesMapAndDescriptionWithoutThem() {
        show(DetailUiState(false, figmaDetailSample().copy(description = null, location = null)))

        compose.onNodeWithTag("mission_location_map").assertDoesNotExist()
        compose.onNodeWithTag("mission_description").assertDoesNotExist()
        assertTrue(drawn.isEmpty())
        // 지도가 없어도 정보 박스는 그대로 보인다
        compose.onNodeWithText("활동시간", substring = true).assertIsDisplayed()
    }

    @Test
    fun draggingOnMapDoesNotScrollTheScreen() {
        show(DetailUiState(false, figmaDetailSample().copy(location = location)))
        compose.onNodeWithTag("mission_location_map").performScrollTo()
        val before = compose.onNodeWithTag("mission_location_map").fetchSemanticsNode().positionInRoot

        // 지도를 누른 뒤(화면 스크롤이 꺼진 뒤) 위로 끌어도 화면은 움직이지 않는다
        compose.onNodeWithTag("mission_location_map").performTouchInput { down(center) }
        compose.waitForIdle()
        compose.onNodeWithTag("mission_location_map").performTouchInput {
            moveBy(Offset(0f, -height * 0.8f))
            up()
        }
        compose.waitForIdle()

        val after = compose.onNodeWithTag("mission_location_map").fetchSemanticsNode().positionInRoot
        assertEquals(before, after)
    }
}
