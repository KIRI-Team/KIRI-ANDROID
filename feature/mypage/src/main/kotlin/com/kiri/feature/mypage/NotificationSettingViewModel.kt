package com.kiri.feature.mypage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kiri.domain.notification.model.NotificationSetting
import com.kiri.domain.notification.repository.NotificationSettingRepository
import com.kiri.feature.mypage.model.notification.NotificationSettingUiEffect
import com.kiri.feature.mypage.model.notification.NotificationSettingUiEvent
import com.kiri.feature.mypage.model.notification.NotificationSettingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// 알림 설정. 저장된 설정을 불러오고, 전체 알림·발송 시각을 바꿀 때마다 바로 저장한다
// 바꾼 값을 먼저 보여주고, 저장에 실패하면 이전 값으로 되돌린 뒤 알린다
@HiltViewModel
class NotificationSettingViewModel @Inject constructor(
    private val repository: NotificationSettingRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(NotificationSettingUiState(isLoading = true))
    val uiState: StateFlow<NotificationSettingUiState> = _uiState.asStateFlow()

    // 화면 이동처럼 한 번만 처리해야 하는 동작은 구독 전에 보내도 사라지지 않도록 Channel 로 전달한다
    private val _effect = Channel<NotificationSettingUiEffect>(Channel.BUFFERED)
    val effect: Flow<NotificationSettingUiEffect> = _effect.receiveAsFlow()

    init {
        // 불러오지 못하면 기본값(켜짐, 오후 8시)을 보여주고 알린다. 바꾼 항목만 보내므로 그대로 바꿀 수 있다
        viewModelScope.launch {
            repository.get()
                .onSuccess { setting -> _uiState.update { it.withSetting(setting).copy(isLoading = false) } }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                    _effect.trySend(NotificationSettingUiEffect.ShowLoadError)
                }
        }
    }

    fun onEvent(event: NotificationSettingUiEvent) {
        when (event) {
            NotificationSettingUiEvent.AllToggled -> toggleAll()
            NotificationSettingUiEvent.RegularTimeClicked -> {
                if (!_uiState.value.canChangeRegularTime) return
                _uiState.update { it.copy(timeDialogVisible = true) }
            }
            is NotificationSettingUiEvent.RegularTimeSaved -> saveTime(event)
            NotificationSettingUiEvent.TimeDialogDismissed -> _uiState.update { it.copy(timeDialogVisible = false) }
            NotificationSettingUiEvent.BackClicked -> _effect.trySend(NotificationSettingUiEffect.NavigateBack)
        }
    }

    private fun toggleAll() {
        val before = _uiState.value
        if (!before.canToggleAll) return
        val enabled = !before.allEnabled
        save(before, before.copy(allEnabled = enabled)) { repository.setAllEnabled(enabled) }
    }

    private fun saveTime(event: NotificationSettingUiEvent.RegularTimeSaved) {
        val before = _uiState.value.copy(timeDialogVisible = false)
        _uiState.value = before
        if (!before.canChangeRegularTime) return
        // 서버가 받는 범위(09:00~21:59)로 맞추고 초는 버린다
        val time = NotificationSetting.clampReminderTime(event.time)
        if (time == before.regularTime) return
        save(before, before.copy(regularTime = time)) { repository.setQuestionReminderTime(time) }
    }

    private fun save(
        before: NotificationSettingUiState,
        changed: NotificationSettingUiState,
        request: suspend () -> Result<NotificationSetting>,
    ) {
        _uiState.value = changed.copy(isSaving = true)
        viewModelScope.launch {
            request()
                .onSuccess { setting -> _uiState.update { it.withSetting(setting).copy(isSaving = false) } }
                .onFailure {
                    // 저장 중에는 다른 값을 바꿀 수 없으니 바꾸기 전 상태로 그대로 돌린다
                    _uiState.value = before.copy(isSaving = false)
                    _effect.trySend(NotificationSettingUiEffect.ShowSaveError)
                }
        }
    }

    private fun NotificationSettingUiState.withSetting(setting: NotificationSetting) =
        copy(allEnabled = setting.allEnabled, regularTime = setting.questionReminderTime)
}
