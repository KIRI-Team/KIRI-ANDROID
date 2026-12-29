package com.kiri.data.mission.remote

import com.kiri.data.common.network.ApiResponse
import com.kiri.domain.mission.model.MissionBucketState
import com.kiri.domain.mission.model.MissionGuide
import com.kiri.domain.mission.model.MissionInfo
import com.kiri.domain.mission.model.MissionPlace
import com.kiri.domain.mission.model.MissionStatus
import com.kiri.domain.mission.model.NearestSubway
import com.kiri.domain.mission.model.RecommendationAnswer
import com.kiri.domain.mission.model.RecommendationReason
import com.kiri.domain.mission.model.WalkingLevel
import java.time.LocalDate
import java.time.LocalTime
import java.util.Locale
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.QueryMap

internal interface MissionApi {
    @retrofit2.http.POST("api/v1/missions/{missionId}/bucket")
    suspend fun saveBucket(
        @Path("missionId") missionId: Long,
        @Query("kiriPickId") kiriPickId: Long? = null,
    ): ApiResponse<kotlinx.serialization.json.JsonElement>

    @GET("api/v1/missions")
    suspend fun getFeed(@QueryMap filters: Map<String, String>): ApiResponse<MissionFeedResponse>

    @GET("api/v1/missions/recommendations")
    suspend fun getWeeklyRecommendation(): ApiResponse<WeeklyRecommendationResponse>

    // 로그인 토큰이 필요하다. 없거나 노출할 수 없는 미션이면 MISSION404_1, id 형식이 틀리면 COMMON400_1 로 거절된다
    @GET("api/v1/missions/{missionId}")
    suspend fun getMission(@Path("missionId") missionId: Long): ApiResponse<MissionResponse>

    @GET("api/v1/missions/{missionId}/essentials")
    suspend fun getMissionEssentials(@Path("missionId") missionId: Long): ApiResponse<List<MissionGuideResponse>>
}

@Serializable
internal data class MissionFeedResponse(
    val missions: List<MissionFeedItem>,
    val nextCursor: Long? = null,
    val hasNext: Boolean,
)

@Serializable
internal data class MissionFeedItem(
    val missionId: Long,
    val title: String,
    val category: String,
    val placeName: String? = null,
    val imageUrl: String? = null,
    val imageSource: String? = null,
    val price: Int? = null,
    val distance: Double? = null,
    val kiriPick: KiriPickResponse? = null,
)

@Serializable
internal data class KiriPickResponse(
    val kiriPickId: Long,
    val headline: String? = null,
    val description: String? = null,
    val imageUrl: String? = null,
)

@Serializable
internal data class WeeklyRecommendationResponse(
    val missionId: Long,
    val title: String,
    val description: String? = null,
    val category: String? = null,
    val imageUrl: String? = null,
    val recommendationReason: String? = null,
)

// 날짜는 "2026-11-17", 시간은 "10:00" 처럼 온다. 앱이 모르는 값이 와도 상세는 보여줄 수 있도록 상태 값은 문자열로 받는다
@Serializable
internal data class MissionResponse(
    val missionId: Long,
    val title: String,
    val description: String? = null,
    val category: String? = null,
    val missionType: String? = null,
    val status: String? = null,
    val indoorOutdoor: String? = null,
    val imageUrl: String? = null,
    val imageSource: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val openingTime: String? = null,
    val closingTime: String? = null,
    val price: Int? = null,
    val durationMinMinutes: Int? = null,
    val durationMaxMinutes: Int? = null,
    val walkingLevel: String? = null,
    val sourceUrl: String? = null,
    val place: MissionPlaceResponse? = null,
    val steps: List<MissionGuideResponse> = emptyList(),
    val bucketState: String? = null,
    val averageRating: Double? = null,
    val reviewCount: Int = 0,
    val weeklyMission: Boolean = false,
    val recommendationReason: RecommendationReasonResponse? = null,
)

@Serializable
internal data class MissionPlaceResponse(
    val placeId: Long,
    val name: String,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val nearestSubway: NearestSubwayResponse? = null,
    val mapUrl: String? = null,
)

@Serializable
internal data class NearestSubwayResponse(
    val stationName: String? = null,
    val lines: List<String> = emptyList(),
    val exitNo: String? = null,
    val distanceMeters: Int? = null,
)

// questionDate 는 "2026-12-17" 처럼 온다
@Serializable
internal data class RecommendationReasonResponse(
    val headline: RecommendationAnswerResponse? = null,
    val question: String? = null,
    val questionDate: String? = null,
    val answers: List<RecommendationAnswerResponse> = emptyList(),
)

@Serializable
internal data class RecommendationAnswerResponse(
    val memberId: Long,
    val nickname: String,
    val familyRole: String? = null,
    val characterImageUrl: String? = null,
    val isMe: Boolean = false,
    val isAnswered: Boolean = false,
    val answer: String? = null,
)

internal fun NearestSubwayResponse.toNearestSubway(): NearestSubway? {
    val station = stationName?.takeIf(String::isNotBlank) ?: return null
    return NearestSubway(
        stationName = station,
        lines = lines.filter(String::isNotBlank),
        exitNo = exitNo?.takeIf(String::isNotBlank),
        distanceMeters = distanceMeters?.takeIf { it >= 0 },
    )
}

private fun RecommendationAnswerResponse.toRecommendationAnswer() = RecommendationAnswer(
    memberId = memberId,
    nickname = nickname,
    characterImageUrl = characterImageUrl,
    isMe = isMe,
    // 답했다고 와도 답변이 비어 있으면 답하지 않은 것으로 본다
    answered = isAnswered && !answer.isNullOrBlank(),
    answer = answer?.takeIf { isAnswered && it.isNotBlank() },
)

// 대표 답변이 없거나 대표 답변이 비어 있으면 추천 이유를 보여줄 수 없으니 null 로 둔다
internal fun RecommendationReasonResponse.toRecommendationReason(): RecommendationReason? {
    val headline = headline?.toRecommendationAnswer()?.takeIf { it.answered } ?: return null
    return RecommendationReason(
        headline = headline,
        question = question?.takeIf(String::isNotBlank),
        questionDate = questionDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
        answers = answers.map { it.toRecommendationAnswer() },
    )
}

@Serializable
internal data class MissionGuideResponse(
    val title: String,
    val description: String? = null,
)

internal fun MissionGuideResponse.toMissionGuide() = MissionGuide(title, description)

// 날짜·시간을 읽지 못하면 그 값만 비우고 나머지는 보여준다
internal fun MissionResponse.toMissionInfo() = MissionInfo(
    id = missionId,
    title = title,
    description = description,
    category = category,
    missionType = missionType,
    status = MissionStatus.entries.firstOrNull { it.name == status },
    indoorOutdoor = indoorOutdoor,
    imageUrl = imageUrl,
    imageSource = imageSource?.takeIf { imageUrl != null },
    startDate = startDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
    endDate = endDate?.let { runCatching { LocalDate.parse(it) }.getOrNull() },
    openingTime = openingTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
    closingTime = closingTime?.let { runCatching { LocalTime.parse(it) }.getOrNull() },
    price = price,
    durationMinMinutes = durationMinMinutes,
    durationMaxMinutes = durationMaxMinutes,
    walkingLevel = WalkingLevel.entries.firstOrNull { it.name == walkingLevel },
    sourceUrl = sourceUrl,
    place = place?.let {
        MissionPlace(
            it.placeId, it.name, it.address, it.latitude, it.longitude,
            nearestSubway = it.nearestSubway?.toNearestSubway(),
            mapUrl = it.mapUrl?.takeIf(String::isNotBlank),
        )
    },
    steps = steps.map(MissionGuideResponse::toMissionGuide),
    bucketState = MissionBucketState.entries.firstOrNull { it.name == bucketState } ?: MissionBucketState.NONE,
    averageRating = averageRating,
    reviewCount = reviewCount,
    weeklyMission = weeklyMission,
    // 서버는 이번 주 미션이 아니면 null 로 보내지만, 앱도 이번 주 미션일 때만 쓴다
    recommendationReason = recommendationReason?.takeIf { weeklyMission }?.toRecommendationReason(),
)

internal fun Double?.toMissionCardRating(): String? =
    this?.takeIf { it.isFinite() && it in 1.0..5.0 }?.let { String.format(Locale.ROOT, "%.1f", it) }

internal fun String?.toMissionCardRegion(): String? {
    val regions = orEmpty().split(Regex("\\s+")).filter { it.matches(Regex("[가-힣]+(구|군|시)")) }
        .filterNot { it == "대구" || it.endsWith("특별시") || it.endsWith("광역시") }
    return regions.firstOrNull { it.endsWith("구") || it.endsWith("군") } ?: regions.firstOrNull()
}
