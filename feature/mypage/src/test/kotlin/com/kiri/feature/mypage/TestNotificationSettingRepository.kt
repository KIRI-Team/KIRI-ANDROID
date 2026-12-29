package com.kiri.feature.mypage

import com.kiri.domain.notification.model.NotificationSetting
import com.kiri.domain.notification.repository.NotificationSettingRepository
import java.time.LocalTime
import kotlinx.coroutines.CompletableDeferred

// 불러오기 결과를 정해두고, 저장 요청을 모은다. 서버처럼 바꾼 항목만 반영한 전체 설정을 돌려준다
class TestNotificationSettingRepository(
    var loadResult: Result<NotificationSetting> = Result.success(NotificationSetting.DEFAULT),
    // 정하면 저장 대신 이 실패를 돌려준다
    var saveError: Throwable? = null,
) : NotificationSettingRepository {
    private var current = NotificationSetting.DEFAULT
    val allEnabledRequests = mutableListOf<Boolean>()
    val timeRequests = mutableListOf<LocalTime>()

    // 정하면 저장 응답을 이 신호가 올 때까지 미룬다 (저장 중 상태를 확인할 때 쓴다)
    var saveGate: CompletableDeferred<Unit>? = null

    override suspend fun get(): Result<NotificationSetting> = loadResult.onSuccess { current = it }

    override suspend fun setAllEnabled(enabled: Boolean): Result<NotificationSetting> {
        allEnabledRequests += enabled
        return respond { current.copy(allEnabled = enabled) }
    }

    override suspend fun setQuestionReminderTime(time: LocalTime): Result<NotificationSetting> {
        timeRequests += time
        return respond { current.copy(questionReminderTime = time) }
    }

    private suspend fun respond(change: () -> NotificationSetting): Result<NotificationSetting> {
        saveGate?.await()
        saveError?.let { return Result.failure(it) }
        current = change()
        return Result.success(current)
    }
}
