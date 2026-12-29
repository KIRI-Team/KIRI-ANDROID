package com.kiri.domain.notification.model

import java.time.LocalTime

// 내 알림 설정. 전체 알림을 꺼도 알림함(앱 안) 알림은 계속 쌓이고 푸시만 오지 않는다
// questionReminderTime 은 오늘의 질문에 아직 답하지 않았을 때 알림을 보내는 시각이다
data class NotificationSetting(
    val allEnabled: Boolean,
    val questionReminderTime: LocalTime,
) {
    companion object {
        // 서버가 받는 질문 알림 시각 범위 (09:00 ~ 21:59, 분 단위)
        val REMINDER_EARLIEST: LocalTime = LocalTime.of(9, 0)
        val REMINDER_LATEST: LocalTime = LocalTime.of(21, 59)

        // 설정을 불러오기 전이나 불러오지 못했을 때 보여줄 값. 서버 기본값과 같다
        val DEFAULT = NotificationSetting(allEnabled = true, questionReminderTime = LocalTime.of(20, 0))

        // 범위 밖 시각은 가장 가까운 허용 시각으로 맞추고, 초는 버린다
        fun clampReminderTime(time: LocalTime): LocalTime {
            val minute = time.withSecond(0).withNano(0)
            return when {
                minute.isBefore(REMINDER_EARLIEST) -> REMINDER_EARLIEST
                minute.isAfter(REMINDER_LATEST) -> REMINDER_LATEST
                else -> minute
            }
        }
    }
}
