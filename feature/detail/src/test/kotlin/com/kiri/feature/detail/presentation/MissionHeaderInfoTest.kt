package com.kiri.feature.detail.presentation

import com.kiri.domain.mission.model.MissionDetail
import com.kiri.domain.mission.model.NearestSubway
import com.kiri.domain.mission.model.RecommendationAnswer
import com.kiri.domain.mission.model.RecommendationReason
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

// 상세 상단의 장소·지하철·걸음수 줄과 추천 이유 문구 (Figma 11886:2450)
class MissionHeaderInfoTest {
    private fun detail(
        place: String? = null,
        address: String? = null,
        expectedSteps: Int? = null,
        walkingLevel: String? = null,
    ) = MissionDetail(
        id = "1", title = "미션", familyName = "", date = null, startTime = null, place = place,
        expectedSteps = expectedSteps, durationMinutes = null, participants = emptyList(), completed = false,
        activities = emptyList(), essentials = emptyList(), nearby = emptyList(), walkingLevel = walkingLevel,
        address = address,
    )

    private fun answer(id: Long, name: String, answered: Boolean = true, text: String? = "답변$id") =
        RecommendationAnswer(id, name, null, false, answered, text?.takeIf { answered })

    @Test fun placeLinePrefersAddressThenNameThenUndecided() {
        assertEquals("서울 종로구 세종대로 172", detail(place = "세종문화회관", address = "서울 종로구 세종대로 172").placeLine())
        assertEquals("세종문화회관", detail(place = "세종문화회관").placeLine())
        assertEquals("장소 미정", detail().placeLine())
    }

    @Test fun stepsLineUsesStepsThenWalkingLevel() {
        assertEquals("20000보", detail(expectedSteps = 20000, walkingLevel = "보통").stepsLine())
        assertEquals("걷기량 보통", detail(walkingLevel = "보통").stepsLine())
        assertEquals("걷기량 정보 없음", detail().stepsLine())
    }

    @Test fun subwayTextDropsMissingParts() {
        assertEquals("광화문역 2번 출구에서 143m", NearestSubway("광화문역", listOf("5호선"), "2", 143).text())
        assertEquals("광화문역에서 143m", NearestSubway("광화문역", emptyList(), null, 143).text())
        assertEquals("광화문역 1-1번 출구", NearestSubway("광화문역", emptyList(), "1-1", null).text())
    }

    @Test fun subwayLineLabelShowsNumberOrShortName() {
        assertEquals("5", subwayLineLabel("5호선"))
        assertEquals("신분당", subwayLineLabel("신분당선"))
        assertEquals("공항철도", subwayLineLabel("공항철도"))
        assertEquals("인천1호", subwayLineLabel("인천1호선"))
    }

    @Test fun unknownLineGetsNeutralColor() {
        assertEquals(subwayLineColor("없는노선"), subwayLineColor("또없는노선"))
        assertNotEquals(subwayLineColor("2호선"), subwayLineColor("없는노선"))
    }

    @Test fun subjectParticleFollowsFinalConsonant() {
        assertEquals("가", subjectParticle("마마"))
        assertEquals("가", subjectParticle("돌돌이"))
        assertEquals("이", subjectParticle("아들"))
        assertEquals("가", subjectParticle("Mom"))
        assertEquals("가", subjectParticle(""))
    }

    @Test fun longAnswerIsShortenedWithEllipsis() {
        assertEquals("한강 보면서 걷기", shortenAnswer("  한강 보면서 걷기 "))
        assertEquals("가".repeat(20) + "…", shortenAnswer("가".repeat(25)))
        assertEquals("가".repeat(20), shortenAnswer("가".repeat(20)))
    }

    @Test fun contributorsAreHeadlineThenAnsweredMembersUpToThree() {
        val headline = answer(3, "마마")
        val reason = RecommendationReason(
            headline = headline,
            question = null,
            questionDate = null,
            answers = listOf(
                headline,
                answer(5, "딸"),
                answer(4, "빠빠", answered = false),
                answer(6, "돌돌이"),
                answer(7, "아들"),
            ),
        )

        assertEquals(listOf("마마", "딸", "돌돌이"), reason.contributors().map { it.nickname })
    }
}
