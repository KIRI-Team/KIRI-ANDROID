package com.kiri.domain.notification.repository

import com.kiri.domain.notification.model.NotificationSetting
import java.time.LocalTime

interface NotificationSettingRepository {
    // 내 알림 설정을 불러온다. 설정이 없던 회원은 서버가 기본값(켜짐, 20:00)으로 만들어 돌려준다
    suspend fun get(): Result<NotificationSetting>

    // 전체 푸시 알림을 켜거나 끄고, 바뀐 뒤의 전체 설정을 돌려준다
    suspend fun setAllEnabled(enabled: Boolean): Result<NotificationSetting>

    // 질문 알림 시각(09:00~21:59)을 바꾸고, 바뀐 뒤의 전체 설정을 돌려준다
    suspend fun setQuestionReminderTime(time: LocalTime): Result<NotificationSetting>
}
