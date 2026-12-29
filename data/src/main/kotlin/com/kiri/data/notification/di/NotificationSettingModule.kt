package com.kiri.data.notification.di

import com.kiri.data.notification.remote.NotificationSettingApi
import com.kiri.data.notification.repository.NotificationSettingRepositoryImpl
import com.kiri.domain.notification.repository.NotificationSettingRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import retrofit2.Retrofit

@Module
@InstallIn(SingletonComponent::class)
internal object NotificationSettingApiModule {
    @Provides
    @Singleton
    fun provideNotificationSettingApi(retrofit: Retrofit): NotificationSettingApi =
        retrofit.create(NotificationSettingApi::class.java)
}

// UI 테스트에서 실제 서버 대신 가짜 저장소로 바꿀 수 있도록(@TestInstallIn) 따로 두고 공개한다
@Module
@InstallIn(SingletonComponent::class)
abstract class NotificationSettingRepositoryModule {
    @Binds
    internal abstract fun bindNotificationSettingRepository(
        impl: NotificationSettingRepositoryImpl,
    ): NotificationSettingRepository
}
