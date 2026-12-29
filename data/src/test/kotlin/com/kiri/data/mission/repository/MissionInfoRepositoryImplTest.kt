package com.kiri.data.mission.repository

import com.kiri.data.common.network.KiriApiException
import com.kiri.data.common.network.apiBaseUrl
import com.kiri.data.common.network.kiriJson
import com.kiri.domain.mission.model.MissionBucketState
import com.kiri.domain.mission.model.MissionGuide
import com.kiri.domain.mission.model.MissionNotFoundException
import com.kiri.domain.mission.model.MissionPlace
import com.kiri.domain.mission.model.MissionStatus
import com.kiri.domain.mission.model.NearestSubway
import com.kiri.domain.mission.model.RecommendationAnswer
import com.kiri.domain.mission.model.WalkingLevel
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.kiri.data.mission.remote.MissionApi

// 미션 상세 API 응답을 도메인 미션으로 바꾸고, 실패 코드를 도메인 오류로 바꾸는지 확인한다
class MissionInfoRepositoryImplTest {

    private val server = MockWebServer()

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.close()

    private fun repository(): MissionInfoRepositoryImpl {
        val api = Retrofit.Builder()
            .baseUrl(apiBaseUrl(server.url("/").toString()))
            .client(OkHttpClient())
            .addConverterFactory(kiriJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(MissionApi::class.java)
        return MissionInfoRepositoryImpl(api, kiriJson)
    }

    private fun enqueue(code: Int, body: String) {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    @Test
    fun 미션_id_경로로_GET_요청하고_미션_장소_단계를_돌려준다() = runTest {
        enqueue(200, SUCCESS)

        val mission = repository().getMission(130).getOrThrow()

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/missions/130", request.url.encodedPath)
        assertEquals(130L, mission.id)
        assertEquals("국립현대미술관 서울 관람하기", mission.title)
        assertEquals("EXHIBITION", mission.category)
        assertEquals(MissionStatus.ACTIVE, mission.status)
        assertEquals("한국관광공사 (공공누리 제1유형)", mission.imageSource)
        assertNull(mission.startDate)
        assertEquals(LocalTime.of(10, 0), mission.openingTime)
        assertEquals(LocalTime.of(18, 0), mission.closingTime)
        assertTrue(mission.isFree)
        assertEquals(60, mission.durationMinMinutes)
        assertEquals(120, mission.durationMaxMinutes)
        assertEquals(WalkingLevel.MEDIUM, mission.walkingLevel)
        assertEquals(MissionPlace(52, "국립현대미술관 서울", "서울특별시 종로구 삼청로 30", 37.5786, 126.98), mission.place)
        assertEquals(listOf(MissionGuide("상설 전시 관람하기", "마음에 드는 작품 고르기")), mission.steps)
        assertEquals(MissionBucketState.NONE, mission.bucketState)
        assertNull(mission.averageRating)
        assertEquals(0, mission.reviewCount)
    }

    @Test
    fun 이번_주_미션의_추천_이유와_가까운_지하철_출구를_읽는다() = runTest {
        enqueue(200, WEEKLY)

        val mission = repository().getMission(130).getOrThrow()

        assertTrue(mission.weeklyMission)
        assertEquals(NearestSubway("안국역", listOf("3호선"), "1", 812), mission.place?.nearestSubway)
        assertEquals("https://map.naver.com/p/search/%EA%B5%AD%EB%A6%BD", mission.place?.mapUrl)
        val reason = mission.recommendationReason!!
        assertEquals(RecommendationAnswer(3, "마마", "https://cdn.kiri.app/characters/mother.png", false, true, "미술관에서 그림 구경하기"), reason.headline)
        assertEquals("이번 주 가족과 함께 한 시간의 여유가 생기면 무엇을 하고 싶나요?", reason.question)
        assertEquals(LocalDate.of(2026, 12, 17), reason.questionDate)
        assertEquals(listOf("마마", "딸", "빠빠"), reason.answers.map { it.nickname })
        // 답하지 않은 구성원은 답변 없이 남긴다
        assertEquals(RecommendationAnswer(4, "빠빠", "https://cdn.kiri.app/characters/father.png", false, false, null), reason.answers[2])
        assertTrue(reason.answers[1].isMe)
    }

    @Test
    fun 이번_주_미션이_아니거나_대표_답변이_비면_추천_이유를_숨기고_역_이름이_없으면_지하철을_숨긴다() = runTest {
        // 이번 주 미션이 아닌데 추천 이유가 오는 경우
        enqueue(200, WEEKLY.replace("\"weeklyMission\": true", "\"weeklyMission\": false"))
        // 대표 답변이 비어 있는 경우
        enqueue(200, WEEKLY.replace("\"answer\": \"미술관에서 그림 구경하기\"", "\"answer\": \" \""))
        // 역 이름이 비어 있는 경우
        enqueue(200, WEEKLY.replace("\"stationName\": \"안국역\"", "\"stationName\": \"\""))
        val repository = repository()

        val notWeekly = repository.getMission(130).getOrThrow()
        val blankHeadline = repository.getMission(130).getOrThrow()
        val noStation = repository.getMission(130).getOrThrow()

        assertNull(notWeekly.recommendationReason)
        assertTrue(blankHeadline.weeklyMission)
        assertNull(blankHeadline.recommendationReason)
        assertNull(noStation.place!!.nearestSubway)
    }

    @Test
    fun 새_필드가_없는_예전_응답도_읽는다() = runTest {
        enqueue(200, SUCCESS)

        val mission = repository().getMission(130).getOrThrow()

        assertEquals(false, mission.weeklyMission)
        assertNull(mission.recommendationReason)
        assertNull(mission.place!!.nearestSubway)
        assertNull(mission.place!!.mapUrl)
    }

    @Test
    fun 비어_있거나_앱이_모르는_값은_정보_없음으로_둔다() = runTest {
        enqueue(
            200,
            """{"isSuccess":true,"code":"MISSION200_2","message":"미션 상세 조회 성공","result":{""" +
                """"missionId":7,"title":"산책","status":"PAUSED","imageUrl":null,"imageSource":"출처",""" +
                """"openingTime":"bad","price":null,"walkingLevel":"EXTREME","bucketState":"UNKNOWN"}}""",
        )

        val mission = repository().getMission(7).getOrThrow()

        assertNull(mission.status)
        // 이미지가 없으면 출처도 쓰지 않는다
        assertNull(mission.imageSource)
        assertNull(mission.openingTime)
        assertNull(mission.price)
        assertNull(mission.walkingLevel)
        assertNull(mission.place)
        assertTrue(mission.steps.isEmpty())
        assertEquals(MissionBucketState.NONE, mission.bucketState)
    }

    @Test
    fun 없거나_노출할_수_없는_미션은_MissionNotFoundException_으로_바꾼다() = runTest {
        enqueue(404, """{"isSuccess":false,"code":"MISSION404_1","message":"존재하지 않는 미션입니다.","result":null}""")
        enqueue(400, """{"isSuccess":false,"code":"COMMON400_1","message":"잘못된 요청입니다.","result":null}""")

        assertTrue(repository().getMission(1).exceptionOrNull() is MissionNotFoundException)
        assertEquals("COMMON400_1", (repository().getMission(1).exceptionOrNull() as KiriApiException).code)
    }

    @Test
    fun 맞춤템은_별도_경로에서_조회하고_빈_배열도_성공으로_처리한다() = runTest {
        enqueue(200, """{"isSuccess":true,"code":"MISSION200_5","message":"성공","result":[{"title":"신분증","description":"공식 준비물이에요."}]}""")
        enqueue(200, """{"isSuccess":true,"code":"MISSION200_5","message":"성공","result":[]}""")
        val repository = repository()

        assertEquals(listOf(MissionGuide("신분증", "공식 준비물이에요.")), repository.getMissionEssentials(130).getOrThrow())
        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/missions/130/essentials", request.url.encodedPath)
        assertTrue(repository.getMissionEssentials(131).getOrThrow().isEmpty())
        assertEquals("/api/v1/missions/131/essentials", server.takeRequest().url.encodedPath)
    }

    private companion object {
        // 명세의 이번 주 미션 응답 예시 (추천 이유·가까운 지하철 출구 포함)
        const val WEEKLY = """{
  "isSuccess": true,
  "code": "MISSION200_2",
  "message": "미션 상세 조회 성공",
  "result": {
    "missionId": 130,
    "title": "국립현대미술관 서울 관람하기",
    "place": {
      "placeId": 52,
      "name": "국립현대미술관 서울",
      "address": "서울특별시 종로구 삼청로 30",
      "latitude": 37.5786,
      "longitude": 126.98,
      "mapUrl": "https://map.naver.com/p/search/%EA%B5%AD%EB%A6%BD",
      "nearestSubway": { "stationName": "안국역", "lines": ["3호선"], "exitNo": "1", "distanceMeters": 812 }
    },
    "steps": [],
    "bucketState": "NONE",
    "reviewCount": 0,
    "weeklyMission": true,
    "recommendationReason": {
      "headline": { "memberId": 3, "nickname": "마마", "familyRole": "MOTHER", "characterImageUrl": "https://cdn.kiri.app/characters/mother.png", "isMe": false, "isAnswered": true, "answer": "미술관에서 그림 구경하기" },
      "question": "이번 주 가족과 함께 한 시간의 여유가 생기면 무엇을 하고 싶나요?",
      "questionDate": "2026-12-17",
      "answers": [
        { "memberId": 3, "nickname": "마마", "familyRole": "MOTHER", "characterImageUrl": "https://cdn.kiri.app/characters/mother.png", "isMe": false, "isAnswered": true, "answer": "미술관에서 그림 구경하기" },
        { "memberId": 5, "nickname": "딸", "familyRole": "DAUGHTER", "characterImageUrl": "https://cdn.kiri.app/characters/daughter.png", "isMe": true, "isAnswered": true, "answer": "전시 보고 카페 가기" },
        { "memberId": 4, "nickname": "빠빠", "familyRole": "FATHER", "characterImageUrl": "https://cdn.kiri.app/characters/father.png", "isMe": false, "isAnswered": false, "answer": null }
      ]
    }
  }
}"""

        // 명세의 성공 응답 예시
        const val SUCCESS = """{
  "isSuccess": true,
  "code": "MISSION200_2",
  "message": "미션 상세 조회 성공",
  "result": {
    "missionId": 130,
    "title": "국립현대미술관 서울 관람하기",
    "description": "한국 근현대 미술 작품을 상설·기획 전시로 만날 수 있는 미술관입니다.",
    "category": "EXHIBITION",
    "missionType": "PERMANENT",
    "status": "ACTIVE",
    "indoorOutdoor": "INDOOR",
    "imageUrl": "https://tong.visitkorea.or.kr/cms/resource/00/0000000_image2_1.jpg",
    "imageSource": "한국관광공사 (공공누리 제1유형)",
    "startDate": null,
    "endDate": null,
    "openingTime": "10:00",
    "closingTime": "18:00",
    "price": 0,
    "durationMinMinutes": 60,
    "durationMaxMinutes": 120,
    "walkingLevel": "MEDIUM",
    "sourceUrl": "https://korean.visitkorea.or.kr/detail/ms_detail.do?cotid=...",
    "place": {
      "placeId": 52,
      "name": "국립현대미술관 서울",
      "address": "서울특별시 종로구 삼청로 30",
      "latitude": 37.5786,
      "longitude": 126.98
    },
    "steps": [
      { "title": "상설 전시 관람하기", "description": "마음에 드는 작품 고르기" }
    ],
    "bucketSaved": false,
    "bucketState": "NONE",
    "averageRating": null,
    "reviewCount": 0
  }
}"""
    }
}
