package com.kiri.feature.home.presentation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kiri.domain.bucket.model.BucketItemPage
import com.kiri.domain.bucket.model.BucketItemStatus
import com.kiri.feature.home.R
import com.kiri.uikit.color.KiriColor
import com.kiri.uikit.color.KiriColorMode

private val AccentGreen = Color(0xFF95DF4C)
private val DeepGreen = Color(0xFF397721)
private val PaleGreen = Color(0xFFE1F7CC)
private val PanelShape = RoundedCornerShape(12.dp)

private val greenText: Color
    @Composable get() = if (KiriColorMode.isLight) DeepGreen else AccentGreen

@Composable
internal fun HomeRebrandOverview(answeredToday: Boolean, completedMeetings: Int?, bucketCount: Int?) {
    Row(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("끼리네 가족", color = greenText, fontSize = 14.sp)
            Text(
                "가족이 함께 키우는\n우리 끼리가\n자라고 있어요",
                fontSize = 23.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.SemiBold,
                color = KiriColor.Text.Strong,
            )
        }
        Box(Modifier.size(116.dp), contentAlignment = Alignment.Center) {
            Image(
                painterResource(R.drawable.home_rebrand_character),
                contentDescription = null,
                modifier = Modifier.size(86.dp),
            )
            Image(
                painterResource(R.drawable.home_rebrand_sparkle),
                contentDescription = null,
                modifier = Modifier.align(Alignment.TopEnd).size(14.dp),
            )
        }
    }
    Column(
        Modifier.fillMaxWidth().background(KiriColor.Bg.Primary, PanelShape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        Text("다음 성장까지", color = KiriColor.Text.Primary, fontSize = 14.sp)
        Box(Modifier.fillMaxWidth().height(6.dp).background(KiriColor.Bg.Tertiary, PanelShape))
        Text("질문에 답하고 가족과 조각을 모아요", color = KiriColor.Text.Secondary, fontSize = 12.sp)
    }
    Text(
        "함께 모은 조각",
        Modifier.padding(top = 24.dp, bottom = 10.dp),
        fontWeight = FontWeight.SemiBold,
        color = KiriColor.Text.Strong,
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        HomePiece("질문카드", if (answeredToday) "오늘 +1" else "오늘", R.drawable.home_rebrand_question_icon, Modifier.weight(1f))
        HomePiece("버킷", bucketCount?.toString() ?: "—", R.drawable.home_rebrand_bucket_icon, Modifier.weight(1f))
        HomePiece("이번 달 만남", completedMeetings?.toString() ?: "—", R.drawable.home_rebrand_collected, Modifier.weight(1f))
    }
}

@Composable
private fun HomePiece(label: String, value: String, icon: Int, modifier: Modifier) {
    Column(
        modifier.background(KiriColor.Bg.Primary, PanelShape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(32.dp))
        Text(value, color = KiriColor.Text.Strong, fontWeight = FontWeight.SemiBold)
        Text(label, color = KiriColor.Text.Secondary, fontSize = 12.sp)
    }
}

@Composable
internal fun HomeQuestionDraw(drawn: Boolean, onDraw: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(top = 24.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("오늘의 질문카드 뽑기", Modifier.weight(1f), color = KiriColor.Text.Strong, fontWeight = FontWeight.SemiBold)
        Text(if (drawn) "오늘의 카드" else "오늘 1번 남았어요", color = greenText, fontSize = 12.sp)
    }
    Column(
        Modifier.fillMaxWidth().background(KiriColor.Bg.Primary, PanelShape).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
            DrawCardBack("오래전 당신", Color(0xFFFFF4DB), Color(0xFF9E771A), Modifier.offset(x = (-39).dp).rotate(-12f))
            DrawCardBack("우리 집에 대해", Color(0xFFE7F0FF), Color(0xFF2668AF), Modifier.offset(x = 39.dp, y = 9.dp).rotate(12f))
            DrawCardBack("가족의 온도", PaleGreen, DeepGreen, Modifier, foreground = true)
        }
        Text("이번 주 테마  가족의 온도", color = KiriColor.Text.Secondary, fontSize = 13.sp)
        DrawButton(if (drawn) "뽑은 카드 보기" else "카드 뽑기", onDraw, Modifier.testTag("home_draw_question"))
        Text(
            "매일 다른 질문으로 가족의 이야기를 들어보세요",
            color = KiriColor.Text.Secondary,
            fontSize = 12.sp,
        )
    }
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp)
            .background(KiriColor.Bg.Primary, PanelShape).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("가족의 온도 도감", color = KiriColor.Text.Strong, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(8) { index ->
                val collected = index == 0 && drawn
                Box(
                    Modifier.weight(1f).aspectRatio(.75f).background(
                        if (collected) PaleGreen else KiriColor.Bg.Base, RoundedCornerShape(6.dp),
                    ),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painterResource(if (collected) R.drawable.home_rebrand_collected else R.drawable.home_rebrand_empty),
                        contentDescription = if (collected) "오늘 모은 카드" else null,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawCardBack(
    label: String,
    background: Color,
    ink: Color,
    modifier: Modifier,
    foreground: Boolean = false,
) {
    Column(
        modifier.size(98.dp, 138.dp).background(background, PanelShape).border(1.dp, ink, PanelShape)
            .padding(vertical = 10.dp, horizontal = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        if (foreground) {
            Image(painterResource(R.drawable.home_rebrand_character), null, Modifier.size(48.dp))
        } else {
            Spacer(Modifier.height(48.dp))
        }
        Text("?", color = ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text(label, color = ink, fontSize = 11.sp)
    }
}

@Composable
internal fun HomeQuestionDrawResult(
    familyName: String,
    question: String,
    hasAnswer: Boolean,
    onNotifications: () -> Unit,
    onAnswer: () -> Unit,
) {
    val light = KiriColorMode.isLight
    val cardBackground = if (light) PaleGreen else KiriColor.Bg.Elevated
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState())
            .testTag("home_question_draw_result"),
    ) {
        TopBar(familyName, onNotifications)
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                "오늘의 질문카드를 뽑았어요!",
                Modifier.align(Alignment.CenterHorizontally),
                color = greenText,
                fontWeight = FontWeight.SemiBold,
            )
            Column(
                Modifier.fillMaxWidth().background(cardBackground, PanelShape)
                    .border(1.dp, greenText, PanelShape).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("가족의 온도 · 오늘의 카드", Modifier.weight(1f), color = greenText, fontSize = 14.sp)
                    Image(painterResource(R.drawable.home_rebrand_character), null, Modifier.size(60.dp))
                }
                Text(question, color = KiriColor.Text.Strong, fontSize = 24.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (hasAnswer) "오늘의 질문에 답했어요" else "내가 답하면 가족의 답을 볼 수 있어요",
                    Modifier.fillMaxWidth().background(KiriColor.Bg.Base, RoundedCornerShape(8.dp)).padding(14.dp),
                    color = KiriColor.Text.Primary,
                    fontSize = 14.sp,
                )
            }
            DrawButton(
                if (hasAnswer) "홈으로 돌아가기" else "답하고 가족 답 열기",
                onAnswer,
                Modifier.testTag("home_draw_answer"),
            )
            Text(
                "가족의 온도 도감에 추가됐어요",
                Modifier.fillMaxWidth().background(KiriColor.Bg.Primary, PanelShape).padding(14.dp),
                color = KiriColor.Text.Primary,
                fontSize = 14.sp,
            )
            Spacer(Modifier.navigationBarsPadding())
        }
    }
}

@Composable
internal fun HomeBucketPreview(
    page: BucketItemPage?,
    loadFailed: Boolean,
    onMissionClick: (String) -> Unit,
) {
    Text(
        "가족 버킷리스트",
        Modifier.padding(top = 26.dp, bottom = 12.dp),
        color = KiriColor.Text.Strong,
        fontWeight = FontWeight.SemiBold,
    )
    if (page == null || page.items.isEmpty()) {
        Text(
            when {
                loadFailed -> "버킷리스트를 불러오지 못했어요."
                page == null -> "버킷리스트를 불러오는 중이에요."
                else -> "가족이 담은 미션이 아직 없어요."
            },
            Modifier.fillMaxWidth().background(KiriColor.Bg.Primary, PanelShape).padding(14.dp),
            color = KiriColor.Text.Secondary,
            fontSize = 13.sp,
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        page?.items?.take(3)?.forEach { item ->
            val label = when (item.status) {
                BucketItemStatus.SCHEDULED -> "일정 확정"
                BucketItemStatus.COMPLETED -> "완료"
                else -> null
            }
            androidx.compose.material3.Card(
                onClick = { onMissionClick(item.missionId.toString()) },
                modifier = Modifier.fillMaxWidth(),
                shape = PanelShape,
                colors = androidx.compose.material3.CardDefaults.cardColors(KiriColor.Bg.Primary),
            ) {
                Row(
                    Modifier.fillMaxWidth().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(item.title, color = KiriColor.Text.Strong, fontWeight = FontWeight.SemiBold)
                        Text("${item.saverNickname}님이 담았어요", color = KiriColor.Text.Secondary, fontSize = 12.sp)
                    }
                    label?.let { Text(it, color = greenText, fontSize = 12.sp) }
                }
            }
        }
    }
}

@Composable
internal fun HomeRecommendationReason(reason: String) {
    Column(
        Modifier.fillMaxWidth().padding(top = 12.dp).background(KiriColor.Bg.Primary, PanelShape).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text("이렇게 추천했어요", color = greenText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(reason, color = KiriColor.Text.Primary, fontSize = 13.sp)
    }
}

@Composable
private fun DrawButton(label: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(containerColor = AccentGreen, contentColor = Color(0xFF18220E)),
    ) {
        Text(label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}
