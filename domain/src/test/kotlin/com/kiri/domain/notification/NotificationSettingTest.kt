package com.kiri.domain.notification

import com.kiri.domain.notification.model.NotificationSetting
import java.time.LocalTime
import org.junit.Assert.assertEquals
import org.junit.Test

class NotificationSettingTest {

    @Test
    fun 허용_범위_안의_시각은_초만_버리고_그대로_둔다() {
        assertEquals(LocalTime.of(9, 0), NotificationSetting.clampReminderTime(LocalTime.of(9, 0)))
        assertEquals(LocalTime.of(15, 30), NotificationSetting.clampReminderTime(LocalTime.of(15, 30, 45)))
        assertEquals(LocalTime.of(21, 59), NotificationSetting.clampReminderTime(LocalTime.of(21, 59, 59)))
    }

    @Test
    fun 허용_범위_밖의_시각은_가장_가까운_끝으로_맞춘다() {
        assertEquals(LocalTime.of(9, 0), NotificationSetting.clampReminderTime(LocalTime.of(0, 0)))
        assertEquals(LocalTime.of(9, 0), NotificationSetting.clampReminderTime(LocalTime.of(8, 59)))
        assertEquals(LocalTime.of(21, 59), NotificationSetting.clampReminderTime(LocalTime.of(22, 0)))
        assertEquals(LocalTime.of(21, 59), NotificationSetting.clampReminderTime(LocalTime.of(23, 59)))
    }
}
