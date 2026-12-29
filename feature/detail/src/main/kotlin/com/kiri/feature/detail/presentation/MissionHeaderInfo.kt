package com.kiri.feature.detail.presentation

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kiri.domain.mission.model.MissionDetail
import com.kiri.domain.mission.model.NearestSubway
import com.kiri.domain.mission.model.RecommendationAnswer
import com.kiri.domain.mission.model.RecommendationReason
import com.kiri.feature.detail.R as DetailR
import com.kiri.uikit.KiriTypography
import com.kiri.uikit.R as UiR
import com.kiri.uikit.color.KiriColor
import com.kiri.uikit.component.KiriAsyncImage

// 미션 대표 사진 (Figma 11886:2497 자리). 사진이 없거나 불러오는 중·실패면 기본 이미지를 보여준다.
// 공공누리 사진은 출처를 밝혀야 하므로 출처가 있으면 사진 오른쪽 아래에 적는다
@Composable
internal fun MissionPhoto(imageUrl: String?, imageSource: String?, title: String, modifier: Modifier = Modifier) {
    Box(modifier.clip(RectangleShape).testTag("mission_photo")) {
        KiriAsyncImage(imageUrl, "$title 사진", Modifier.matchParentSize()) {
            Image(
                painterResource(UiR.drawable.kiri_place_card_image),
                null,
                Modifier.matchParentSize().testTag("mission_photo_default"),
                contentScale = ContentScale.Crop,
            )
        }
        imageSource?.let { source ->
            Text(
                source,
                Modifier
                    .align(Alignment.BottomEnd)
                    .background(Color.Black.copy(alpha = 0.4f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .testTag("mission_photo_source"),
                color = Color.White,
                style = KiriTypography.BodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// KIRI/Label/Medium (Pretendard Medium 14 / 20)
private val LabelMedium = KiriTypography.BodyMedium.copy(lineHeight = 20.sp, fontWeight = FontWeight.Medium)

// Figma 11886:2480: 장소 주소, 가까운 지하철 출구, 활동시간, 걸음수를 아이콘과 함께 한 줄씩 (줄 간격 4)
@Composable
internal fun MissionInfoRows(detail: MissionDetail, modifier: Modifier = Modifier) {
    Column(modifier.testTag("mission_info_rows"), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        InfoRow(DetailR.drawable.detail_ic_place, detail.placeLine(), gap = 4)
        detail.subway?.let { SubwayRow(it, detail.mapUrl) }
        InfoRow(DetailR.drawable.detail_ic_shoe, "활동시간 ${detail.durationLabel}", gap = 5)
        InfoRow(DetailR.drawable.detail_ic_shoe, detail.stepsLine(), gap = 5)
    }
}

@Composable
private fun InfoRow(icon: Int, text: String, gap: Int) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
        Image(
            painterResource(icon),
            null,
            Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(KiriColor.Icon.Primary),
        )
        Text(text, color = KiriColor.Text.Primary, style = LabelMedium)
    }
}

// 호선 배지(24 칸 안에 18 높이 알약) + "광화문역 2번 출구에서 143m" (밑줄).
// 누르면 장소 위치를 여는 네이버 지도 링크(mapUrl)를 외부 브라우저로 연다. 링크가 없으면 누를 수 없다
@Composable
private fun SubwayRow(subway: NearestSubway, mapUrl: String?) {
    val uriHandler = LocalUriHandler.current
    Row(
        Modifier
            .then(
                if (mapUrl == null) Modifier
                else Modifier.clickable(onClickLabel = "네이버 지도에서 위치 보기", role = Role.Button) {
                    // 브라우저·지도 앱이 없으면 열 수 없으니 조용히 넘어간다
                    runCatching { uriHandler.openUri(mapUrl) }
                }
            )
            .testTag("mission_subway_row"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (subway.lines.isEmpty()) Spacer(Modifier.size(24.dp))
        subway.lines.forEach { line ->
            Box(Modifier.defaultMinSize(24.dp, 24.dp).padding(3.dp), contentAlignment = Alignment.Center) {
                Text(
                    subwayLineLabel(line),
                    Modifier
                        .defaultMinSize(minWidth = 18.dp)
                        .background(subwayLineColor(line), RoundedCornerShape(9.dp))
                        .padding(horizontal = 5.dp),
                    color = Color.White,
                    style = KiriTypography.BodySmall,
                    maxLines = 1,
                )
            }
        }
        Text(
            subway.text(),
            color = KiriColor.Text.Primary,
            style = LabelMedium.copy(textDecoration = TextDecoration.Underline),
        )
    }
}

// Figma 11889:2605: 추천에 기여한 가족 아바타 + "마마가 "한강 보면서 걷기"라고 답해서 골랐어요" + 펼치기.
// 펼치면 답한 가족의 답변을 한 줄씩(최대 3줄) 보여준다
@Composable
internal fun RecommendationReasonRow(reason: RecommendationReason, modifier: Modifier = Modifier) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val contributors = reason.contributors()
    Column(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(KiriColor.Bg.Base)
            .clickable(onClickLabel = if (expanded) "추천 이유 접기" else "추천 이유 펼치기", role = Role.Button) {
                expanded = !expanded
            }
            .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 12.dp)
            .animateContentSize()
            .testTag("mission_recommendation_reason"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                contributors.forEach { ReasonAvatar(it) }
            }
            Text(
                headlineText(reason.headline),
                Modifier.weight(1f),
                color = KiriColor.Text.Secondary,
                style = KiriTypography.BodyMedium,
            )
            Image(
                painterResource(DetailR.drawable.detail_ic_expand),
                null,
                Modifier.size(18.dp).rotate(if (expanded) 180f else 0f),
                colorFilter = ColorFilter.tint(KiriColor.Icon.Secondary),
            )
        }
        if (expanded) {
            Spacer(Modifier.height(10.dp))
            Column(
                Modifier.testTag("mission_recommendation_answers"),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                contributors.forEach { answer ->
                    Text(
                        buildAnnotatedString {
                            withStyle(SpanStyle(color = KiriColor.Text.Strong, fontWeight = FontWeight.Medium)) {
                                append(answer.nickname)
                            }
                            append("  ${answer.answer.orEmpty()}")
                        },
                        color = KiriColor.Text.Secondary,
                        style = KiriTypography.BodyMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

// 초록 테두리 원(28) 안에 회색 원과 캐릭터 (Figma 11889:2667)
@Composable
private fun ReasonAvatar(answer: RecommendationAnswer) {
    Box(
        Modifier
            .size(28.dp)
            .background(KiriColor.Bg.Base, CircleShape)
            .border(0.64.dp, KiriColor.Primary.Default, CircleShape)
            .padding(1.28.dp)
            .background(KiriColor.Bg.Secondary, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        KiriAsyncImage(
            answer.characterImageUrl,
            answer.nickname,
            Modifier.size(17.28.dp),
            contentScale = ContentScale.Fit,
        )
    }
}

private fun headlineText(headline: RecommendationAnswer) = buildAnnotatedString {
    val strong = SpanStyle(color = KiriColor.Text.Strong, fontWeight = FontWeight.Medium)
    withStyle(strong) { append(headline.nickname) }
    append("${subjectParticle(headline.nickname)} ")
    withStyle(strong) { append("\"${shortenAnswer(headline.answer.orEmpty())}\"") }
    append("라고 답해서 골랐어요")
}

// 추천에 기여한(답한) 가족. 대표 답변자가 맨 앞이고 최대 3명
internal fun RecommendationReason.contributors(): List<RecommendationAnswer> =
    (listOf(headline) + answers.filter { it.answered && it.memberId != headline.memberId }).take(MAX_CONTRIBUTORS)

// 서버가 답변을 원문 그대로 주므로 접힌 줄에서는 줄여 보여준다
internal fun shortenAnswer(answer: String, max: Int = MAX_HEADLINE_ANSWER): String {
    val trimmed = answer.trim()
    return if (trimmed.length <= max) trimmed else trimmed.take(max).trimEnd() + "…"
}

// 받침이 있으면 "이", 없으면 "가" (한글이 아니면 "가")
internal fun subjectParticle(word: String): String {
    val last = word.trim().lastOrNull() ?: return "가"
    if (last !in '가'..'힣') return "가"
    return if ((last - '가') % 28 != 0) "이" else "가"
}

// "5호선" → "5". 숫자 호선이 아니면 끝의 "선"만 뺀다 ("신분당선" → "신분당")
internal fun subwayLineLabel(line: String): String {
    val trimmed = line.trim()
    Regex("""^(\d+)호선$""").find(trimmed)?.let { return it.groupValues[1] }
    return trimmed.removeSuffix("선").ifBlank { trimmed }
}

// 수도권 노선 고유색. 모르는 노선은 회색
internal fun subwayLineColor(line: String): Color = SUBWAY_LINE_COLORS[line.trim()] ?: Color(0xFF8C8C8C)

// "광화문역 2번 출구에서 143m". 출구·거리가 없으면 그 부분만 뺀다
internal fun NearestSubway.text(): String {
    val exit = exitNo?.let { " ${it}번 출구" }.orEmpty()
    val distance = distanceMeters?.let { "에서 ${it}m" }.orEmpty()
    return "$stationName$exit$distance"
}

internal fun MissionDetail.placeLine(): String = address ?: place ?: "장소 미정"

// 예상 걸음수가 있으면 "20000보", 없으면 걷기량("걷기량 보통")
internal fun MissionDetail.stepsLine(): String = when {
    expectedSteps != null -> "${expectedSteps}보"
    walkingLevel != null -> "걷기량 $walkingLevel"
    else -> "걷기량 정보 없음"
}

private const val MAX_CONTRIBUTORS = 3
private const val MAX_HEADLINE_ANSWER = 20

// 서울교통공사·코레일 등 노선 안내 색
private val SUBWAY_LINE_COLORS = mapOf(
    "1호선" to Color(0xFF0052A4),
    "2호선" to Color(0xFF00A84D),
    "3호선" to Color(0xFFEF7C1C),
    "4호선" to Color(0xFF00A5DE),
    // Figma 11886:2486 의 5호선 배지 색
    "5호선" to Color(0xFF9200CC),
    "6호선" to Color(0xFFCD7C2F),
    "7호선" to Color(0xFF747F00),
    "8호선" to Color(0xFFE6186C),
    "9호선" to Color(0xFFBDB092),
    "신분당선" to Color(0xFFD4003B),
    "경의중앙선" to Color(0xFF77C4A3),
    "수인분당선" to Color(0xFFFABE00),
    "공항철도" to Color(0xFF0090D2),
    "경춘선" to Color(0xFF0C8E72),
    "서해선" to Color(0xFF8FC31F),
    "우이신설선" to Color(0xFFB0CE18),
    "신림선" to Color(0xFF6789CA),
    "김포골드라인" to Color(0xFFA17800),
    "인천1호선" to Color(0xFF7CA8D5),
    "인천2호선" to Color(0xFFED8B00),
    "GTX-A" to Color(0xFF9A6292),
)
