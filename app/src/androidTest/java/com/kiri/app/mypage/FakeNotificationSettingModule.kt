package com.kiri.app.mypage

import com.kiri.data.notification.di.NotificationSettingRepositoryModule
import com.kiri.domain.notification.model.NotificationSetting
import com.kiri.domain.notification.repository.NotificationSettingRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.components.SingletonComponent
import dagger.hilt.testing.TestInstallIn
import java.time.LocalTime

// UI 테스트에서는 실제 서버 대신 기본 설정을 돌려주고, 바꾼 값을 그대로 저장된 것으로 본다
class FakeNotificationSettingRepository : NotificationSettingRepository {
    private var current = NotificationSetting.DEFAULT

    override suspend fun get(): Result<NotificationSetting> = Result.success(current)

    override suspend fun setAllEnabled(enabled: Boolean): Result<NotificationSetting> =
        Result.success(current.copy(allEnabled = enabled).also { current = it })

    override suspend fun setQuestionReminderTime(time: LocalTime): Result<NotificationSetting> =
        Result.success(current.copy(questionReminderTime = time).also { current = it })
}

@Module
@TestInstallIn(components = [SingletonComponent::class], replaces = [NotificationSettingRepositoryModule::class])
object FakeNotificationSettingRepositoryModule {
    @Provides
    fun provideNotificationSettingRepository(): NotificationSettingRepository = FakeNotificationSettingRepository()
}
