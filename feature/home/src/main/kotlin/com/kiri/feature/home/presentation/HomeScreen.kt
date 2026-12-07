package com.kiri.feature.home.presentation

import com.kiri.uikit.color.KiriColorMode
import com.kiri.uikit.component.LocalKiriBottomBarInset
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.*
import com.kiri.domain.home.repository.*
import com.kiri.feature.home.model.*
import com.kiri.uikit.color.KiriColor
import java.time.ZoneId

@Composable
fun HomeScreen(
    state: HomeUiState,
    onEvent: (HomeUiEvent) -> Unit,
    modifier: Modifier = Modifier,
    onRecommendationVisible: (String) -> Unit = {},
) {
    val home = state.home
    val question = home?.question
    var revealedQuestion by rememberSaveable(home?.familyId, home?.question?.id) { mutableStateOf(false) }
    var showingDrawResult by rememberSaveable(home?.familyId, home?.question?.id) { mutableStateOf(false) }
    val onDestination: (HomeUiDestination) -> Unit = { onEvent(HomeUiEvent.DestinationClicked(it)) }
    val onMissionClick: (String) -> Unit = { onEvent(HomeUiEvent.MissionClicked(it)) }
    val onScheduleClick: (String) -> Unit = { onEvent(HomeUiEvent.ScheduleClicked(it)) }
    val memberBounds = remember { mutableStateMapOf<String, Rect>() }
    val tutorialAnchors = remember { mutableStateMapOf<HomeTutorialTarget, Rect>() }
    var homeOrigin by remember { mutableStateOf(Offset.Zero) }
    val scrollState = rememberScrollState()
    val initialTarget = remember { BringIntoViewRequester() }
    val cardTarget = remember { BringIntoViewRequester() }
    val recommendationsTarget = remember { BringIntoViewRequester() }
    val density = androidx.compose.ui.platform.LocalDensity.current
    fun anchor(target: HomeTutorialTarget) =
        Modifier.testTag("home_anchor_${target.name}").onGloballyPositioned {
            tutorialAnchors[target] = it.boundsInWindow()
        }
    LaunchedEffect(
        state.tutorialStep,
        home != null,
        tutorialAnchors.containsKey(HomeTutorialTarget.CARD),
        tutorialAnchors.containsKey(HomeTutorialTarget.RECOMMENDATIONS),
    ) {
        if (state.tutorialStep != null && home != null) {
            withFrameNanos {}
            val extra = with(density) { 160.dp.toPx() }
            val above = with(density) { 80.dp.toPx() }
            val card = tutorialAnchors[HomeTutorialTarget.CARD]
            val title = tutorialAnchors[HomeTutorialTarget.RECOMMENDATIONS]
            when (state.tutorialStep) {
                HomeTutorialStep.INITIAL -> {
                    val start = tutorialAnchors[HomeTutorialTarget.ANSWERS]?.top ?: 0f
                    initialTarget.bringIntoView(
                        card?.let { Rect(0f, 0f, it.width, it.bottom - start + extra) }
                    )
                }
                HomeTutorialStep.MISSION ->
                    cardTarget.bringIntoView(
                        card?.let { Rect(0f, -above, it.width, it.height + extra) }
                    )
                HomeTutorialStep.RECOMMENDATIONS ->
                    recommendationsTarget.bringIntoView(
                        title?.let { Rect(0f, 0f, it.width, it.height + extra) }
                    )
                null -> return@LaunchedEffect
            }
        }
    }
    androidx.activity.compose.BackHandler(enabled = state.tutorialStep != null) {
        onEvent(HomeUiEvent.TutorialDismissed)
    }
    androidx.activity.compose.BackHandler(enabled = showingDrawResult && !state.editing) {
        showingDrawResult = false
    }
    var pullDistance by remember { mutableFloatStateOf(0f) }
    val refreshConnection =
        remember(state.loading, state.busy) {
            object : NestedScrollConnection {
                override fun onPostScroll(
                    consumed: Offset,
                    available: Offset,
                    source: NestedScrollSource,
                ): Offset {
                    if (available.y > 0f) pullDistance += available.y
                    return Offset.Zero
                }

                override suspend fun onPostFling(
                    consumed: androidx.compose.ui.unit.Velocity,
                    available: androidx.compose.ui.unit.Velocity,
                ): androidx.compose.ui.unit.Velocity {
                    if (pullDistance > 110f && !state.loading && !state.busy)
                        onEvent(HomeUiEvent.RetryClicked)
                    pullDistance = 0f
                    return androidx.compose.ui.unit.Velocity.Zero
                }
            }
        }
    Box(
        modifier
            .fillMaxSize()
            .testTag("home_screen")
            .onGloballyPositioned { homeOrigin = it.boundsInWindow().topLeft }
            .background(HomeBackground)
            .nestedScroll(refreshConnection)
    ) {
        if (state.editing) {
            home?.question?.let { q ->
                AnswerEditor(
                    q.text,
                    state.draft,
                    state.busy,
                    state.error,
                    { onEvent(HomeUiEvent.AnswerChanged(it)) },
                    { onEvent(HomeUiEvent.AnswerSaveClicked) },
                    { onEvent(HomeUiEvent.BackClicked) },
                )
            }
        } else if (showingDrawResult && home != null && question != null) {
            HomeQuestionDrawResult(
                familyName = home.familyName.orEmpty(),
                question = question.text,
                hasAnswer = !home.answers[home.currentUserId].isNullOrBlank(),
                onNotifications = { onDestination(HomeUiDestination.Notifications) },
                onAnswer = {
                    showingDrawResult = false
                    if (home.answers[home.currentUserId].isNullOrBlank()) {
                        onEvent(HomeUiEvent.AnswerEditClicked)
                    }
                },
            )
        } else {
            Column(Modifier.fillMaxSize().statusBarsPadding().verticalScroll(scrollState)) {
                TopBar(home?.familyName ?: "둘러보기") {
                    onDestination(HomeUiDestination.Notifications)
                }
                Spacer(Modifier.height(11.dp))
                Column(Modifier.padding(horizontal = 18.dp)) {
                    if (home != null && !home.browsing && state.showTasteBanner && !state.loading && !state.loadError) {
                        HomeTasteBanner(
                            state.tasteNickname.ifBlank {
                                home.members.firstOrNull { it.id == home.currentUserId }?.nickname ?: "우리 가족"
                            },
                            onClick = { onDestination(HomeUiDestination.TasteSettings) },
                        )
                        Spacer(Modifier.height(48.dp))
                    }
                    when {
                        state.loading -> LoadingHome()
                        state.loadError || home == null ->
                            ErrorHome((state.loadFailure ?: HomeLoadFailure.UNKNOWN).message) { onEvent(HomeUiEvent.RetryClicked) }
                        home.browsing -> {
                            BrowseCard(onDestination)
                            RecommendationSection(
                                state.recommendationFeed?.recommendations ?: home.recommendations,
                                onMissionClick = onMissionClick,
                                loadFailed = state.recommendationFeed?.loadFailed ?: home.recommendationsLoadFailed,
                                loading = state.recommendationsLoading,
                                details = state.recommendationDetails,
                                onCardVisible = onRecommendationVisible,
                                onRetry = { onEvent(HomeUiEvent.RetryClicked) },
                            )
                        }
                        else -> {
                            HomeRebrandOverview(
                                answeredToday = !home.answers[home.currentUserId].isNullOrBlank(),
                                completedMeetings = state.completedMeetingsThisMonth,
                                bucketCount = state.bucketPreview?.savers?.sumOf { it.bucketCount },
                            )
                            if (home.question != null) {
                                HomeQuestionDraw(
                                    drawn = revealedQuestion || !home.answers[home.currentUserId].isNullOrBlank(),
                                    onDraw = {
                                        revealedQuestion = true
                                        showingDrawResult = true
                                    },
                                )
                            }
                            val responseSchedules =
                                home.schedules.filter {
                                    it.status == ScheduleStatus.PENDING_RESPONSE ||
                                        it.status == ScheduleStatus.RECONFIRM_REQUIRED
                                }
                            selectHomeSchedule(
                                    responseSchedules,
                                    com.kiri.uikit.LocalKiriClock.current.instant(),
                                    ZoneId.of("Asia/Seoul"),
                                )
                                ?.let {
                                    // 응답이 필요한 일정은 상세 대신 응답 화면으로 연다
                                    ScheduleCard(it) { onEvent(HomeUiEvent.ScheduleClicked(it.schedule.id, respond = true)) }
                                    Spacer(Modifier.height(18.dp))
                                }
                            selectHomeSchedule(
                                    home.schedules - responseSchedules.toSet(),
                                    com.kiri.uikit.LocalKiriClock.current.instant(),
                                    ZoneId.of("Asia/Seoul"),
                                )
                                ?.let {
                                    ScheduleCard(it) { onScheduleClick(it.schedule.id) }
                                    Spacer(Modifier.height(18.dp))
                                }
                            Column(Modifier.bringIntoViewRequester(initialTarget)) {
                                AnswersHeader(
                                    anchor(HomeTutorialTarget.ANSWERS),
                                    anchor(HomeTutorialTarget.INVITE),
                                ) {
                                    onEvent(HomeUiEvent.InviteFamilyClicked)
                                }
                                StoryRow(
                                    home,
                                    { onEvent(HomeUiEvent.MemberSelected(it)) },
                                    memberBounds,
                                )
                                Spacer(Modifier.height(32.dp))
                                val mission = home.mission
                                val missionPlace = mission?.let { state.recommendationDetails[it.missionId]?.place }
                                QuestionMissionSection(
                                    if (mission != null && missionPlace != null) {
                                        home.copy(mission = mission.copy(place = missionPlace))
                                    } else home,
                                    state.showingMission,
                                    onDestination,
                                    { onEvent(HomeUiEvent.CardFlipped) },
                                    { onEvent(HomeUiEvent.AnswerEditClicked) },
                                    onMissionClick,
                                    Modifier.bringIntoViewRequester(cardTarget)
                                        .then(anchor(HomeTutorialTarget.CARD)),
                                    anchor(HomeTutorialTarget.FLIP),
                                )
                            }
                            RecommendationSection(
                                state.recommendationFeed?.recommendations ?: home.recommendations,
                                Modifier.bringIntoViewRequester(recommendationsTarget)
                                    .then(anchor(HomeTutorialTarget.RECOMMENDATIONS)),
                                onMissionClick = onMissionClick,
                                loadFailed = state.recommendationFeed?.loadFailed ?: home.recommendationsLoadFailed,
                                loading = state.recommendationsLoading,
                                details = state.recommendationDetails,
                                onCardVisible = onRecommendationVisible,
                                onRetry = { onEvent(HomeUiEvent.RetryClicked) },
                            )
                            (state.recommendationFeed?.recommendations ?: home.recommendations)
                                .firstNotNullOfOrNull { it.description.takeIf(String::isNotBlank) }
                                ?.let { HomeRecommendationReason(it) }
                            HomeBucketPreview(state.bucketPreview, state.bucketPreviewFailed, onMissionClick)
                        }
                    }
                    RecommendationSection(
                        state.recommendationFeed?.outdoorRecommendations ?: home?.outdoorRecommendations.orEmpty(),
                        onMissionClick = onMissionClick,
                        loading = state.loading || state.recommendationsLoading,
                        loadFailed = state.loadError || (state.recommendationFeed?.loadFailed ?: home?.recommendationsLoadFailed) == true,
                        details = state.recommendationDetails,
                        onCardVisible = onRecommendationVisible,
                        onRetry = { onEvent(HomeUiEvent.RetryClicked) },
                        title = "오늘 가을분위기를 느끼고 싶다면",
                        cardTagPrefix = "home_outdoor_recommendation",
                    )
                    Spacer(Modifier.height(28.dp))
                }
                Spacer(Modifier.height(LocalKiriBottomBarInset.current))
            }
        }
        if (state.answerSaved) AnswerSavedDialog { onEvent(HomeUiEvent.NoticeDismissed) }
        home?.let { h ->
            state.selectedMemberId?.let { id ->
                val bounds = memberBounds[id] ?: return@let
                Box(
                    Modifier.fillMaxSize()
                        .zIndex(3f)
                        // 라이트는 Figma 콕 찌르기 화면처럼 흰색 70% 로 덮는다
                        .background(if (KiriColorMode.isLight) KiriColor.Bg.Base.copy(alpha = .7f) else KiriColor.State.Overlay)
                        .clickable { onEvent(HomeUiEvent.MemberDismissed) }
                )
                MemberAnswerToast(
                    h,
                    id,
                    state.busy,
                    bounds,
                    { onEvent(HomeUiEvent.PokeClicked) },
                    { onEvent(HomeUiEvent.MemberDismissed) },
                )
            }
        }
        state.notice?.let { message ->
            Box(
                Modifier.fillMaxSize().zIndex(4f).clickable { onEvent(HomeUiEvent.NoticeDismissed) }
            ) {
                NoticeBar(message)
            }
        }
        state.tutorialStep?.let { step ->
            HomeTutorialOverlay(
                step,
                tutorialAnchors.mapValues { (_, rect) ->
                    rect.translate(-homeOrigin.x, -homeOrigin.y)
                },
                { onEvent(HomeUiEvent.TutorialNext) },
                { onEvent(HomeUiEvent.TutorialDismissed) },
            )
        }
    }
}
