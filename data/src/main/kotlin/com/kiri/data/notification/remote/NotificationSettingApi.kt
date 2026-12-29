package com.kiri.data.notification.remote

import com.kiri.data.common.network.ApiResponse
import com.kiri.domain.notification.model.NotificationSetting
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH

internal interface NotificationSettingApi {
    // 로그인 토큰이 필요하다 (SETTING200_1). 회원이 없거나 탈퇴했으면 MEMBER404_1 로 거절된다
    @GET("api/v1/members/notification-settings")
    suspend fun get(): ApiResponse<NotificationSettingResponse>

    // 보낸 항목만 바꾸고 바뀐 뒤 전체 설정을 돌려준다 (SETTING200_2)
    // 시각이 09:00~21:59 밖이면 SETTING400_1, HH:mm 형식이 아니면 COMMON400_1 로 거절된다
    @PATCH("api/v1/members/notification-settings")
    suspend fun update(@Body request: NotificationSettingRequest): ApiResponse<NotificationSettingResponse>
}

// 바꾸지 않을 항목은 null 로 두면 보내지 않는다 (kiriJson 의 explicitNulls = false)
@Serializable
internal data class NotificationSettingRequest(
    val allNotificationEnabled: Boolean? = null,
    // "20:00" 처럼 보낸다
    val questionReminderTime: String? = null,
)

@Serializable
internal data class NotificationSettingResponse(
    val allNotificationEnabled: Boolean = true,
    // "20:00" 처럼 온다
    val questionReminderTime: String? = null,
)

private val ReminderTimeFormat = DateTimeFormatter.ofPattern("HH:mm")

internal fun LocalTime.toReminderTimeText(): String = format(ReminderTimeFormat)

// 시각을 읽지 못하면 서버 기본 시각으로 보여준다
internal fun NotificationSettingResponse.toNotificationSetting() = NotificationSetting(
    allEnabled = allNotificationEnabled,
    questionReminderTime = questionReminderTime
        ?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
        ?.let(NotificationSetting::clampReminderTime)
        ?: NotificationSetting.DEFAULT.questionReminderTime,
)
