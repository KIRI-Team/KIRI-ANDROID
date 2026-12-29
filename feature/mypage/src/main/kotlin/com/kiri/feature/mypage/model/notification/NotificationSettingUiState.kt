package com.kiri.feature.mypage.model.notification

import com.kiri.domain.notification.model.NotificationSetting
import java.time.LocalTime

data class NotificationSettingUiState(
    val allEnabled: Boolean = NotificationSetting.DEFAULT.allEnabled,
    // 오늘의 질문에 답하지 않았을 때 알림을 보내는 시각 (09:00~21:59)
    val regularTime: LocalTime = NotificationSetting.DEFAULT.questionReminderTime,
    // 저장된 설정을 불러오는 중인지
    val isLoading: Boolean = false,
    // 바꾼 설정을 서버에 저장하는 중인지
    val isSaving: Boolean = false,
    // 발송 시각을 고르는 팝업이 떠 있는지
    val timeDialogVisible: Boolean = false,
) {
    // 불러오거나 저장하는 중에는 값이 엇갈리지 않도록 바꿀 수 없다
    val canToggleAll: Boolean
        get() = !isLoading && !isSaving

    // 전체 알림이 꺼져 있으면 발송 시각을 바꿀 수 없다
    val canChangeRegularTime: Boolean
        get() = allEnabled && canToggleAll

    // 예: 오전 9시, 오후 3시 30분
    val regularTimeText: String
        get() {
            val period = if (regularTime.hour < 12) "오전" else "오후"
            val hour = (regularTime.hour % 12).let { if (it == 0) 12 else it }
            val minute = if (regularTime.minute == 0) "" else " ${regularTime.minute}분"
            return "$period ${hour}시$minute"
        }
}
