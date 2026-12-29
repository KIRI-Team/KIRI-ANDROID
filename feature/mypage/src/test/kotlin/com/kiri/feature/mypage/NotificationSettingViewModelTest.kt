package com.kiri.feature.mypage

import com.kiri.domain.notification.model.NotificationSetting
import com.kiri.feature.mypage.model.notification.NotificationSettingUiEffect
import com.kiri.feature.mypage.model.notification.NotificationSettingUiEvent
import com.kiri.feature.mypage.model.notification.NotificationSettingUiState
import java.io.IOException
import java.time.LocalTime
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NotificationSettingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = TestNotificationSettingRepository()

    // 저장된 설정을 다 불러온 뒤의 ViewModel
    private fun TestScope.loadedViewModel() = NotificationSettingViewModel(repository).also { advanceUntilIdle() }

    private val NotificationSettingViewModel.state get() = uiState.value

    @Test
    fun 저장된_설정을_불러와_보여준다() = runTest(mainDispatcherRule.testDispatcher) {
        repository.loadResult = Result.success(NotificationSetting(allEnabled = false, questionReminderTime = LocalTime.of(21, 30)))

        val state = loadedViewModel().state

        assertFalse(state.isLoading)
        assertFalse(state.allEnabled)
        assertEquals(LocalTime.of(21, 30), state.regularTime)
        assertFalse(state.canChangeRegularTime)
    }

    @Test
    fun 불러오는_중에는_설정을_바꿀_수_없다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = NotificationSettingViewModel(repository)

        assertTrue(viewModel.state.isLoading)
        viewModel.onEvent(NotificationSettingUiEvent.AllToggled)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        advanceUntilIdle()

        assertTrue(repository.allEnabledRequests.isEmpty())
        assertFalse(viewModel.state.timeDialogVisible)
    }

    @Test
    fun 불러오지_못하면_기본값을_보여주고_알린다() = runTest(mainDispatcherRule.testDispatcher) {
        repository.loadResult = Result.failure(IOException())

        val viewModel = loadedViewModel()

        assertEquals(NotificationSettingUiEffect.ShowLoadError, viewModel.effect.first())
        assertTrue(viewModel.state.allEnabled)
        assertEquals("오후 8시", viewModel.state.regularTimeText)
        assertTrue(viewModel.state.canChangeRegularTime)
    }

    @Test
    fun 전체_알림을_끄면_바로_저장하고_발송_시각을_바꿀_수_없다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onEvent(NotificationSettingUiEvent.AllToggled)
        advanceUntilIdle()

        assertEquals(listOf(false), repository.allEnabledRequests)
        assertFalse(viewModel.state.allEnabled)
        assertFalse(viewModel.state.isSaving)
        assertFalse(viewModel.state.canChangeRegularTime)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        assertFalse(viewModel.state.timeDialogVisible)
    }

    @Test
    fun 저장하는_동안에는_바뀐_값을_먼저_보여주고_다른_설정을_바꿀_수_없다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()
        val gate = CompletableDeferred<Unit>().also { repository.saveGate = it }

        viewModel.onEvent(NotificationSettingUiEvent.AllToggled)
        advanceUntilIdle()

        assertFalse(viewModel.state.allEnabled)
        assertTrue(viewModel.state.isSaving)
        viewModel.onEvent(NotificationSettingUiEvent.AllToggled)
        assertEquals(listOf(false), repository.allEnabledRequests)

        gate.complete(Unit)
        advanceUntilIdle()
        assertFalse(viewModel.state.isSaving)
    }

    @Test
    fun 전체_알림_저장에_실패하면_이전_값으로_되돌리고_알린다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()
        repository.saveError = IOException()

        viewModel.onEvent(NotificationSettingUiEvent.AllToggled)
        advanceUntilIdle()

        assertEquals(NotificationSettingUiEffect.ShowSaveError, viewModel.effect.first())
        assertTrue(viewModel.state.allEnabled)
        assertFalse(viewModel.state.isSaving)
    }

    @Test
    fun 발송_시각을_고르면_팝업을_닫고_분_단위로_저장한다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        assertTrue(viewModel.state.timeDialogVisible)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeSaved(LocalTime.of(21, 30, 15)))
        advanceUntilIdle()

        assertFalse(viewModel.state.timeDialogVisible)
        assertEquals(listOf(LocalTime.of(21, 30)), repository.timeRequests)
        assertEquals("오후 9시 30분", viewModel.state.regularTimeText)
    }

    @Test
    fun 허용_범위_밖_시각은_가장_가까운_허용_시각으로_저장한다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeSaved(LocalTime.of(8, 30)))
        advanceUntilIdle()
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeSaved(LocalTime.of(22, 0)))
        advanceUntilIdle()

        assertEquals(listOf(LocalTime.of(9, 0), LocalTime.of(21, 59)), repository.timeRequests)
    }

    @Test
    fun 같은_시각을_저장하면_요청하지_않고_팝업만_닫는다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeSaved(LocalTime.of(20, 0)))
        advanceUntilIdle()

        assertFalse(viewModel.state.timeDialogVisible)
        assertTrue(repository.timeRequests.isEmpty())
    }

    @Test
    fun 발송_시각_저장에_실패하면_이전_시각으로_되돌리고_알린다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()
        repository.saveError = IOException()

        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeSaved(LocalTime.of(10, 0)))
        advanceUntilIdle()

        assertEquals(NotificationSettingUiEffect.ShowSaveError, viewModel.effect.first())
        assertEquals(LocalTime.of(20, 0), viewModel.state.regularTime)
        assertFalse(viewModel.state.timeDialogVisible)
    }

    @Test
    fun 팝업을_닫으면_발송_시각은_그대로다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onEvent(NotificationSettingUiEvent.RegularTimeClicked)
        viewModel.onEvent(NotificationSettingUiEvent.TimeDialogDismissed)

        assertFalse(viewModel.state.timeDialogVisible)
        assertEquals(LocalTime.of(20, 0), viewModel.state.regularTime)
    }

    @Test
    fun 뒤로가기를_누르면_마이페이지로_돌아간다() = runTest(mainDispatcherRule.testDispatcher) {
        val viewModel = loadedViewModel()

        viewModel.onEvent(NotificationSettingUiEvent.BackClicked)

        assertEquals(NotificationSettingUiEffect.NavigateBack, viewModel.effect.first())
    }

    @Test
    fun 발송_시각은_오전_오후와_12시를_한국식으로_보여준다() {
        fun text(hour: Int, minute: Int = 0) = NotificationSettingUiState(regularTime = LocalTime.of(hour, minute)).regularTimeText

        assertEquals("오전 12시", text(0))
        assertEquals("오전 11시", text(11))
        assertEquals("오후 12시", text(12))
        assertEquals("오후 3시 30분", text(15, 30))
    }
}
