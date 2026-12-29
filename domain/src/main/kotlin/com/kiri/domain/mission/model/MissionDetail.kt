package com.kiri.domain.mission.model

import java.time.LocalDate
import com.kiri.domain.mission.repository.MissionReview

enum class Condition { LESS_WALKING, MORE_REST, LOWER_BUDGET, AVOID_CROWDS }
// imageUrl: 초대 수락 현황에 보여줄 역할별 캐릭터 이미지. 없으면 수락·대기 아이콘을 쓴다
data class DetailParticipant(val name: String, val participating: Boolean, val imageUrl: String? = null)
data class DetailSuggestion(val title: String, val description: String)
data class NearbyPlace(
    val id: String,
    val title: String,
    val address: String,
    val description: String,
    val distanceMeters: Int? = null,
    val restAvailable: Boolean? = null,
    val costWon: Int? = null,
    /** Only populated from a reliable source, never inferred from the place name. */
    val crowdLevel: Int? = null,
    // 장소(없으면 미션) 사진 주소. 없으면 카드의 기본 이미지를 쓴다
    val imageUrl: String? = null,
    // 1인 기준 요금(원). 무료면 0, 확인할 수 없으면 null. 표시용이며 앱의 정렬(rankNearby)에는 쓰지 않는다
    val priceWon: Int? = null,
    val missionId: Long? = null,
    val distance: Double? = null,
)

data class MissionDetail(
    val id: String,
    val title: String,
    val familyName: String,
    val date: LocalDate?,
    val startTime: String?,
    val place: String?,
    val expectedSteps: Int?,
    val durationMinutes: Int?,
    val participants: List<DetailParticipant>,
    val completed: Boolean,
    val activities: List<DetailSuggestion>,
    val essentials: List<DetailSuggestion>,
    val nearby: List<NearbyPlace>,
    val conditions: Set<Condition> = emptySet(),
    // 걸음수 대신 서버가 주는 예상 걷기량("적음·보통·많음"). 걸음수가 있으면 걸음수를 먼저 보여준다
    val walkingLevel: String? = null,
    // 활동시간이 범위로 오면 durationMinutes 가 최소, 이 값이 최대다
    val durationMaxMinutes: Int? = null,
    // 미션 설명 (서버가 화면 3줄 기준 최대 90자로 줄여 준다). 없으면 설명 문단을 숨긴다
    val description: String? = null,
    // 장소 좌표. 없으면 지도를 숨긴다
    val location: GeoLocation? = null,
) {
    val stepsLabel: String get() = expectedSteps?.let { "${it}보" } ?: walkingLevel ?: "정보 없음"
    val durationLabel: String get() {
        val min = durationMinutes ?: return durationMaxMinutes?.let { "최대 ${formatMinutes(it)}" } ?: "정보 없음"
        val max = durationMaxMinutes
        return if (max == null || max == min) formatMinutes(min) else "${formatMinutes(min)} ~ ${formatMinutes(max)}"
    }

    private fun formatMinutes(minutes: Int) = when {
        minutes < 60 -> "${minutes}분"
        minutes % 60 == 0 -> "${minutes / 60}시간"
        else -> "${minutes / 60}시간 ${minutes % 60}분"
    }
}

/** Each known criterion contributes a normalized rank. Missing data is not invented.
 * With no usable criteria, the source order is preserved. The main mission is untouched.
 */
fun rankNearby(places: List<NearbyPlace>, conditions: Set<Condition>): List<NearbyPlace> {
    val scores = DoubleArray(places.size)
    conditions.forEach { condition ->
        val values = places.map { place -> when (condition) {
            Condition.LESS_WALKING -> place.distanceMeters
            Condition.MORE_REST -> place.restAvailable?.let { if (it) 0 else 1 }
            Condition.LOWER_BUDGET -> place.costWon
            Condition.AVOID_CROWDS -> place.crowdLevel
        } }
        val known = values.filterNotNull().distinct().sorted()
        if (known.isNotEmpty()) values.forEachIndexed { index, value ->
            scores[index] += if (value == null) 1.0 else known.indexOf(value).toDouble() / known.size
        }
    }
    return places.indices.sortedBy { scores[it] }.map(places::get)
}

data class MissionPreview(val detail: MissionDetail, val reviews: List<MissionReview> = emptyList(), val curated: Boolean = false)

// 위도·경도. 범위를 벗어난 좌표는 지도에 찍을 수 없으니 만들지 않는다 (of 가 null)
data class GeoLocation(val latitude: Double, val longitude: Double) {
    companion object {
        fun of(latitude: Double?, longitude: Double?): GeoLocation? {
            if (latitude == null || longitude == null) return null
            if (!latitude.isFinite() || !longitude.isFinite()) return null
            if (latitude !in -90.0..90.0 || longitude !in -180.0..180.0) return null
            // 서버가 값이 없을 때 0,0 을 보내는 경우가 있어 바다 한가운데를 찍지 않도록 버린다
            if (latitude == 0.0 && longitude == 0.0) return null
            return GeoLocation(latitude, longitude)
        }
    }
}
