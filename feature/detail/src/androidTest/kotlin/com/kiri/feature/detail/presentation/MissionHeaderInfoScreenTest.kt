package com.kiri.feature.detail.presentation

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.UriHandler
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.unit.dp
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.kiri.domain.mission.model.MissionPreview
import com.kiri.domain.mission.model.NearestSubway
import com.kiri.domain.mission.model.RecommendationAnswer
import com.kiri.domain.mission.model.RecommendationReason
import com.kiri.feature.detail.model.DetailUiState
import com.kiri.feature.detail.model.MissionPreviewUiState
import com.kiri.uikit.KiriTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// 상세 상단의 정보 줄(장소·지하철·활동시간·걸음수)과 이번 주 미션 추천 이유 (Figma 11886:2450)
class MissionHeaderInfoScreenTest {
    @get:Rule val compose = createComposeRule()

    private val mother = RecommendationAnswer(3, "마마", null, false, true, "한강 보면서 천천히 걷기")
    private val daughter = RecommendationAnswer(5, "딸", null, true, true, "축제 공연 보기")
    private val father = RecommendationAnswer(4, "빠빠", null, false, false, null)

    private val weekly = figmaDetailSample().copy(
        address = "서울 종로구 세종대로 172",
        subway = NearestSubway("광화문역", listOf("5호선"), "2", 143),
        expectedSteps = 20000,
        weeklyMission = true,
        recommendationReason = RecommendationReason(mother, "이번 주말 가족과 뭐 할까요?", null, listOf(mother, daughter, father)),
    )

    // 지하철 문구를 눌렀을 때 연 주소. 실제 브라우저를 띄우지 않는다
    private val opened = mutableListOf<String>()

    private fun showPreview(detail: com.kiri.domain.mission.model.MissionDetail) {
        compose.setContent {
            CompositionLocalProvider(
                LocalUriHandler provides object : UriHandler {
                    override fun openUri(uri: String) { opened += uri }
                },
            ) {
                KiriTheme {
                    MissionPreviewScreen(MissionPreviewUiState(loading = false, preview = MissionPreview(detail)), {}, {}, {})
                }
            }
        }
    }

    @Test
    fun tappingSubwayTextOpensNaverMapLink() {
        val url = "https://map.naver.com/p/search/%EA%B4%91%ED%99%94%EB%AC%B8"
        showPreview(weekly.copy(mapUrl = url))

        compose.onNodeWithTag("mission_subway_row").performScrollTo().assertHasClickAction().performClick()

        assertEquals(listOf(url), opened)
    }

    @Test
    fun subwayTextWithoutLinkIsNotClickable() {
        showPreview(weekly.copy(mapUrl = null))

        compose.onNodeWithTag("mission_subway_row").performScrollTo().assertHasNoClickAction().performClick()

        assertTrue(opened.isEmpty())
    }

    @Test
    fun missingPhotoShowsDefaultImageWithoutSource() {
        showPreview(weekly.copy(imageUrl = null, imageSource = null))

        compose.onNodeWithTag("mission_photo").performScrollTo().assertIsDisplayed().assertHeightIsEqualTo(183.dp)
        compose.onNodeWithTag("mission_photo_default", useUnmergedTree = true).assertIsDisplayed()
        compose.onNodeWithTag("mission_photo_source", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun photoSourceIsCredited() {
        // 테스트에서는 실제 사진을 받지 않으니 기본 이미지 위에 출처만 확인한다
        showPreview(weekly.copy(imageUrl = "https://example.invalid/photo.jpg", imageSource = "한국관광공사 (공공누리 제1유형)"))

        compose.onNodeWithTag("mission_photo").performScrollTo()
        compose.onNodeWithText("한국관광공사 (공공누리 제1유형)").assertIsDisplayed()
        compose.onNodeWithContentDescription("${weekly.title} 사진").assertExists()
    }

    @Test
    fun weeklyMissionShowsBadgeInfoRowsAndReason() {
        showPreview(weekly)

        compose.onNodeWithText("이번 주 미션").assertIsDisplayed()
        compose.onNodeWithText("서울 종로구 세종대로 172").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("5").assertIsDisplayed()
        compose.onNodeWithText("광화문역 2번 출구에서 143m").assertIsDisplayed()
        compose.onNodeWithText("20000보").assertIsDisplayed()
        compose.onNodeWithText("마마가 \"한강 보면서 천천히 걷기\"라고 답해서 골랐어요").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun reasonExpandsToAnsweredFamilyAndCollapses() {
        showPreview(weekly)
        compose.onNodeWithTag("mission_recommendation_answers").assertDoesNotExist()

        compose.onNodeWithTag("mission_recommendation_reason").performScrollTo().performClick()

        compose.onNodeWithTag("mission_recommendation_answers").assertIsDisplayed()
        compose.onNodeWithText("딸  축제 공연 보기").assertIsDisplayed()
        // 답하지 않은 가족은 근거에 넣지 않는다
        compose.onNodeWithText("빠빠", substring = true).assertDoesNotExist()

        compose.onNodeWithTag("mission_recommendation_reason").performClick()
        compose.onNodeWithTag("mission_recommendation_answers").assertDoesNotExist()
    }

    @Test
    fun notWeeklyHidesReasonAndMissingSubwayHidesRow() {
        showPreview(weekly.copy(weeklyMission = false, subway = null))

        compose.onNodeWithText("이번 주 미션").assertDoesNotExist()
        compose.onNodeWithTag("mission_recommendation_reason").assertDoesNotExist()
        compose.onNodeWithTag("mission_subway_row").assertDoesNotExist()
        compose.onNodeWithText("서울 종로구 세종대로 172").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun missionDetailHidesParticipationStatus() {
        showPreview(weekly)

        compose.onNodeWithText("참여상태", substring = true).assertDoesNotExist()
        compose.onNodeWithText("김주연").assertDoesNotExist()
    }

    @Test
    fun appointmentDetailStillShowsParticipationStatus() {
        compose.setContent {
            KiriTheme { MissionDetailScreen(DetailUiState(false, figmaDetailSample()), {}) }
        }

        compose.onNodeWithText("참여상태", substring = true).assertIsDisplayed()
        compose.onNodeWithText("김주연").assertIsDisplayed()
    }

    @Test
    fun scheduleDetailShowsPlaceNameWhenAddressMissing() {
        compose.setContent {
            KiriTheme { MissionDetailScreen(DetailUiState(false, figmaDetailSample().copy(place = "여의도 한강공원")), {}) }
        }

        compose.onNodeWithText("여의도 한강공원").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("활동시간", substring = true).assertIsDisplayed()
    }
}
