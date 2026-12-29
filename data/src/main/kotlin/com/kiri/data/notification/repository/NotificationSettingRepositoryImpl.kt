package com.kiri.data.notification.repository

import com.kiri.data.common.network.apiResult
import com.kiri.data.notification.remote.NotificationSettingApi
import com.kiri.data.notification.remote.NotificationSettingRequest
import com.kiri.data.notification.remote.toNotificationSetting
import com.kiri.data.notification.remote.toReminderTimeText
import com.kiri.domain.notification.model.NotificationSetting
import com.kiri.domain.notification.repository.NotificationSettingRepository
import java.time.LocalTime
import javax.inject.Inject
import kotlinx.serialization.json.Json

internal class NotificationSettingRepositoryImpl @Inject constructor(
    private val api: NotificationSettingApi,
    private val json: Json,
) : NotificationSettingRepository {

    override suspend fun get(): Result<NotificationSetting> =
        apiResult(json) { api.get() }.map { it.toNotificationSetting() }

    override suspend fun setAllEnabled(enabled: Boolean): Result<NotificationSetting> =
        update(NotificationSettingRequest(allNotificationEnabled = enabled))

    // 서버는 분 단위만 받으므로 초는 버리고 보낸다
    override suspend fun setQuestionReminderTime(time: LocalTime): Result<NotificationSetting> =
        update(NotificationSettingRequest(questionReminderTime = time.withSecond(0).withNano(0).toReminderTimeText()))

    private suspend fun update(request: NotificationSettingRequest): Result<NotificationSetting> =
        apiResult(json) { api.update(request) }.map { it.toNotificationSetting() }
}
