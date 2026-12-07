package com.kiri.feature.home.presentation

import com.kiri.feature.home.HomeViewModel
import com.kiri.feature.home.model.*

import com.kiri.domain.home.repository.*
import com.kiri.domain.schedule.model.CalendarSchedule
import com.kiri.domain.schedule.model.CalendarScheduleStatus
import com.kiri.domain.schedule.model.ScheduleDetail
import com.kiri.domain.schedule.model.ScheduleUpdate
import com.kiri.domain.schedule.repository.CalendarScheduleRepository
import java.time.LocalDate
import java.time.YearMonth
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    @Before fun setup() { Dispatchers.setMain(dispatcher) }
    @After fun tearDown() { Dispatchers.resetMain() }

    @Test fun serverInviteOpensApiBackedFlowWithoutCachedCode() = runTest(dispatcher) {
        val repo = TestRepository().apply { home = home.copy(serverBacked = true) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.InviteFamilyClicked)
        assertEquals(HomeUiEffect.Navigate(HomeUiDestination.InviteFamily), vm.effect.first())
    }

    @Test fun tasteBannerRefreshesAfterSaveAndIsHiddenOnReadFailure() = runTest(dispatcher) {
        val tastes = TestTastes()
        val vm = HomeViewModel(TestRepository(), tasteRepository = tastes)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.showTasteBanner)
        vm.onEvent(HomeUiEvent.DestinationClicked(HomeUiDestination.TasteSettings))
        assertEquals(HomeUiEffect.Navigate(HomeUiDestination.TasteSettings), vm.effect.first())
        tastes.result = Result.success(com.kiri.domain.taste.model.MyTaste("나",
            com.kiri.domain.taste.model.Taste(setOf(com.kiri.domain.taste.model.TasteCategory.OUTDOOR), com.kiri.domain.taste.model.TasteActivity.LIGHT)))
        vm.refreshOnResume(); advanceUntilIdle()
        assertFalse(vm.uiState.value.showTasteBanner)
        tastes.result = Result.failure(IllegalStateException("network"))
        vm.refreshOnResume(); advanceUntilIdle()
        assertFalse(vm.uiState.value.showTasteBanner)
        assertFalse(vm.uiState.value.loadError)
    }

    @Test fun serverCompletionFlagWinsEvenWithUnknownTasteFields() = runTest(dispatcher) {
        val tastes = TestTastes().apply {
            result = Result.success(com.kiri.domain.taste.model.MyTaste("나", null, isSet = true))
        }
        val vm = HomeViewModel(TestRepository(), tasteRepository = tastes)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.showTasteBanner)
    }

    @Test fun browsingSkipsTasteQuery() = runTest(dispatcher) {
        val tastes = TestTastes()
        val repo = TestRepository().apply { home = home.copy(familyName = null) }
        val vm = HomeViewModel(repo, tasteRepository = tastes)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.showTasteBanner)
        assertEquals(0, tastes.calls)
    }

    private class TestTastes : com.kiri.domain.taste.repository.TasteRepository {
        var calls = 0
        var result: Result<com.kiri.domain.taste.model.MyTaste> = Result.success(com.kiri.domain.taste.model.MyTaste("나", null))
        override suspend fun getMyTaste(): Result<com.kiri.domain.taste.model.MyTaste> { calls++; return result }
        override suspend fun saveMyTaste(taste: com.kiri.domain.taste.model.Taste): Result<com.kiri.domain.taste.model.MyTaste> = error("unused")
    }

    @Test fun invitationUsesRepositoryCodeAndIsBufferedBeforeCollection() = runTest(dispatcher) {
        val repo = TestRepository().apply { home = home.copy(inviteCode = "TESTCODE") }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.InviteFamilyClicked)
        assertEquals(HomeUiEffect.InviteFamily("TESTCODE"), vm.effect.first())
        assertEquals("TESTCODE", vm.uiState.value.home?.inviteCode)
    }

    @Test fun duplicateSubmissionIsIgnoredAndFailurePreservesDraftAndSavedAnswer() = runTest(dispatcher) {
        val repo = TestRepository()
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.AnswerEditClicked)
        vm.onEvent(HomeUiEvent.AnswerChanged("새 답변"))
        repo.failSave = true
        vm.onEvent(HomeUiEvent.AnswerSaveClicked)
        vm.onEvent(HomeUiEvent.AnswerSaveClicked)
        advanceUntilIdle()
        assertEquals(1, repo.saves)
        assertEquals("새 답변", vm.uiState.value.draft)
        assertEquals("기존 답변", vm.uiState.value.home!!.answers["me"])
        assertTrue(vm.uiState.value.canSave)
        assertNotNull(vm.uiState.value.error)
        repo.failSave = false
        vm.onEvent(HomeUiEvent.AnswerSaveClicked)
        advanceUntilIdle()
        assertEquals("새 답변", vm.uiState.value.home!!.answers["me"])
        assertEquals("가족 답변", vm.uiState.value.home!!.answers["other"])
        assertTrue(vm.uiState.value.answerSaved)
        assertTrue(vm.uiState.value.editing)
    }

    @Test fun missingInviteCodeIsNotReplacedWithTemporaryCode() = runTest(dispatcher) {
        val vm = HomeViewModel(TestRepository())
        advanceUntilIdle()
        assertNull(vm.uiState.value.home?.inviteCode)
    }

    @Test fun oversizedDraftNeverReachesRepository() = runTest(dispatcher) {
        val repo = TestRepository()
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.AnswerEditClicked)
        vm.onEvent(HomeUiEvent.AnswerChanged("가".repeat(501)))
        vm.onEvent(HomeUiEvent.AnswerSaveClicked)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.canSave)
        assertEquals(0, repo.saves)
    }

    @Test fun blankDraftNeverReachesRepository() = runTest(dispatcher) {
        val repo = TestRepository()
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.AnswerEditClicked)
        vm.onEvent(HomeUiEvent.AnswerChanged(" \n "))
        vm.onEvent(HomeUiEvent.AnswerSaveClicked)
        advanceUntilIdle()
        assertEquals(0, repo.saves)
    }

    @Test fun flipAndBackPreserveDataAndUnsubmittedDraft() = runTest(dispatcher) {
        val vm = HomeViewModel(TestRepository())
        advanceUntilIdle()
        val before = vm.uiState.value.home
        assertTrue(vm.uiState.value.showingMission)
        vm.onEvent(HomeUiEvent.CardFlipped)
        assertFalse(vm.uiState.value.showingMission)
        assertEquals(before, vm.uiState.value.home)
        vm.onEvent(HomeUiEvent.AnswerEditClicked)
        vm.onEvent(HomeUiEvent.AnswerChanged("아직 작성 중"))
        vm.onEvent(HomeUiEvent.BackClicked)
        vm.onEvent(HomeUiEvent.AnswerEditClicked)
        assertEquals("아직 작성 중", vm.uiState.value.draft)
    }

    @Test fun browsingBlocksFamilyInteractions() = runTest(dispatcher) {
        val repo = TestRepository()
        repo.home = repo.home.copy(familyName = null, question = null, members = emptyList(), answers = emptyMap())
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.AnswerEditClicked)
        vm.onEvent(HomeUiEvent.MemberSelected("other"))
        vm.onEvent(HomeUiEvent.CardFlipped)
        assertFalse(vm.uiState.value.editing)
        assertTrue(vm.uiState.value.showingMission)
        assertNull(vm.uiState.value.selectedMemberId)
    }

    @Test fun ownAvatarCanShowEmptyAnswerWithoutAnAssignedQuestion() = runTest(dispatcher) {
        val repo = TestRepository().apply { home = home.copy(question = null, answers = emptyMap()) }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.MemberSelected(repo.home.currentUserId))
        assertEquals(repo.home.currentUserId, vm.uiState.value.selectedMemberId)
        vm.onEvent(HomeUiEvent.MemberDismissed)
        vm.onEvent(HomeUiEvent.MemberSelected("other"))
        assertNull(vm.uiState.value.selectedMemberId)
    }

    @Test fun successfulPokeShowsMemberNotificationNotice() = runTest(dispatcher) {
        val repo = TestRepository().also {
            it.home = it.home.copy(
                members = it.home.members + FamilyMember("pending", "엄마", "엄마"),
                answers = mapOf("me" to "기존 답변"),
            )
        }
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.MemberSelected("pending"))
        vm.onEvent(HomeUiEvent.PokeClicked)
        advanceUntilIdle()
        assertEquals("엄마를 콕 찔렀습니다!", vm.uiState.value.notice)
    }

    @Test fun resumingHomeKeepsTheLoadedCardVisibleWhileRefreshing() = runTest(dispatcher) {
        val vm = HomeViewModel(TestRepository())
        advanceUntilIdle()
        val previous = vm.uiState.value.home
        vm.onEvent(HomeUiEvent.CardFlipped)
        vm.refreshOnResume()
        assertFalse(vm.uiState.value.loading)
        assertEquals(previous, vm.uiState.value.home)
        assertFalse(vm.uiState.value.showingMission)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.loading)
        assertFalse(vm.uiState.value.showingMission)
    }

    @Test fun responseRequiredCardOpensTheResponseScreen() = runTest(dispatcher) {
        val vm = HomeViewModel(TestRepository())
        advanceUntilIdle()
        vm.onEvent(HomeUiEvent.ScheduleClicked("120", respond = true))
        assertEquals(HomeUiEffect.OpenSchedule("120", respond = true), vm.effect.first())
        vm.onEvent(HomeUiEvent.ScheduleClicked("118"))
        assertEquals(HomeUiEffect.OpenSchedule("118"), vm.effect.first())
    }

    @Test fun recommendationDetailsRetryAfterRefreshAndCacheSuccess() = runTest(dispatcher) {
        val repo = TestRepository()
        val vm = HomeViewModel(repo)
        advanceUntilIdle()
        vm.loadRecommendationDetails("90")
        advanceUntilIdle()
        assertFalse(vm.uiState.value.recommendationDetails.containsKey("90"))
        vm.loadRecommendationDetails("90")
        advanceUntilIdle()
        assertEquals(1, repo.detailCalls)

        repo.detail = HomeRecommendationDetails("경복궁 · 종로구", "4.5")
        vm.refreshOnResume()
        advanceUntilIdle()
        assertEquals(2, repo.detailCalls)
        assertEquals(repo.detail, vm.uiState.value.recommendationDetails["90"])
        vm.loadRecommendationDetails("90")
        advanceUntilIdle()
        assertEquals(2, repo.detailCalls)
    }

    @Test fun homeAppearsWhileWeeklyDetailsAndMonthlyCountAreLoading() = runTest(dispatcher) {
        val pendingDetail = CompletableDeferred<HomeRecommendationDetails>()
        val monthlySchedules = CompletableDeferred<List<CalendarSchedule>>()
        val repo = TestRepository().apply {
            home = home.copy(serverBacked = true, mission = WeeklyMission("90", "산책", "", emptyList(), false))
            detailResponse = { pendingDetail.await() }
        }
        var requestedMonth: YearMonth? = null
        val calendar = object : CalendarScheduleRepository {
            override suspend fun getMonthlySchedules(month: YearMonth): Result<List<CalendarSchedule>> {
                requestedMonth = month
                return Result.success(monthlySchedules.await())
            }

            override suspend fun getScheduleDetail(scheduleId: Long): Result<ScheduleDetail> = error("unused")
            override suspend fun updateSchedule(scheduleId: Long, update: ScheduleUpdate): Result<Unit> = error("unused")
            override suspend fun createSchedule(bucketItemId: Long, form: ScheduleUpdate): Result<Long> = error("unused")
        }
        val vm = HomeViewModel(repo, calendarRepository = calendar)
        runCurrent()
        assertFalse(vm.uiState.value.loading)
        assertEquals("q", vm.uiState.value.home?.question?.id)
        assertNull(vm.uiState.value.completedMeetingsThisMonth)
        assertEquals(YearMonth.of(2026, 10), requestedMonth)

        val detail = HomeRecommendationDetails("공원", null)
        pendingDetail.complete(detail)
        val completed = CalendarSchedule(1, repo.home.date, null, CalendarScheduleStatus.COMPLETED, null)
        monthlySchedules.complete(listOf(completed, completed, completed.copy(id = 2, status = CalendarScheduleStatus.CONFIRMED)))
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.completedMeetingsThisMonth)
        assertEquals(detail, vm.uiState.value.recommendationDetails["90"])
    }

    private class TestRepository : HomeRepository {
        var detailCalls = 0
        var detail: HomeRecommendationDetails? = null
        var detailResponse: suspend () -> HomeRecommendationDetails? = { detail }

        override suspend fun loadRecommendationDetails(id: String): HomeRecommendationDetails? {
            detailCalls++
            return detailResponse()
        }

        var saves = 0
        var failSave = false
        var home = FamilyHome(LocalDate.of(2026, 10, 1), "me", "가족",
            listOf(FamilyMember("me", "나", "자녀"), FamilyMember("other", "가족", "기타")),
            DailyQuestion("q", LocalDate.of(2026, 10, 1), "질문"),
            mapOf("me" to "기존 답변", "other" to "가족 답변"), emptySet(), null)
        override suspend fun load() = home
        override suspend fun saveAnswer(question: DailyQuestion, answer: String): FamilyHome {
            saves++
            delay(100)
            if (failSave) throw HomeException(HomeFailure.NETWORK)
            home = home.copy(answers = home.answers + ("me" to answer))
            return home
        }
        override suspend fun poke(question: DailyQuestion, memberId: String): FamilyHome {
            home = home.copy(pokedMemberIds = home.pokedMemberIds + memberId)
            return home
        }
    }
}
