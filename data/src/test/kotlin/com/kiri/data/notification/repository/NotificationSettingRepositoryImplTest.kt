package com.kiri.data.notification.repository

import com.kiri.data.common.network.KiriApiException
import com.kiri.data.common.network.apiBaseUrl
import com.kiri.data.common.network.kiriJson
import com.kiri.data.notification.remote.NotificationSettingApi
import com.kiri.domain.notification.model.NotificationSetting
import java.io.IOException
import java.time.LocalTime
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.SocketEffect
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

class NotificationSettingRepositoryImplTest {

    private val server = MockWebServer()

    @Before
    fun setUp() = server.start()

    @After
    fun tearDown() = server.close()

    private fun repository(): NotificationSettingRepositoryImpl {
        val api = Retrofit.Builder()
            .baseUrl(apiBaseUrl(server.url("/").toString()))
            .client(OkHttpClient())
            .addConverterFactory(kiriJson.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(NotificationSettingApi::class.java)
        return NotificationSettingRepositoryImpl(api, kiriJson)
    }

    private fun enqueue(code: Int, body: String) {
        server.enqueue(MockResponse.Builder().code(code).body(body).build())
    }

    private fun body(enabled: Boolean, time: String) =
        """{"isSuccess":true,"code":"SETTING200_1","message":"알림 설정 조회에 성공했습니다.",""" +
            """"result":{"allNotificationEnabled":$enabled,"questionReminderTime":"$time"}}"""

    private fun requestBody() = server.takeRequest().let { request ->
        assertEquals("PATCH", request.method)
        assertEquals("/api/v1/members/notification-settings", request.url.encodedPath)
        kiriJson.parseToJsonElement(request.body!!.utf8()).jsonObject
    }

    @Test
    fun 알림_설정을_GET으로_불러온다() = runTest {
        enqueue(200, body(enabled = true, time = "20:00"))

        val setting = repository().get().getOrThrow()

        val request = server.takeRequest()
        assertEquals("GET", request.method)
        assertEquals("/api/v1/members/notification-settings", request.url.encodedPath)
        assertEquals(NotificationSetting(allEnabled = true, questionReminderTime = LocalTime.of(20, 0)), setting)
    }

    @Test
    fun 전체_알림만_바꾸면_시각은_보내지_않고_바뀐_설정을_돌려준다() = runTest {
        enqueue(200, body(enabled = false, time = "21:30"))

        val setting = repository().setAllEnabled(false).getOrThrow()

        val body = requestBody()
        assertEquals("false", body["allNotificationEnabled"]!!.jsonPrimitive.content)
        assertFalse("questionReminderTime" in body)
        assertEquals(NotificationSetting(allEnabled = false, questionReminderTime = LocalTime.of(21, 30)), setting)
    }

    @Test
    fun 시각만_바꾸면_HH_mm으로_보내고_초는_버린다() = runTest {
        enqueue(200, body(enabled = true, time = "09:05"))

        repository().setQuestionReminderTime(LocalTime.of(9, 5, 30))

        val body = requestBody()
        assertEquals("09:05", body["questionReminderTime"]!!.jsonPrimitive.content)
        assertFalse("allNotificationEnabled" in body)
    }

    @Test
    fun 시각을_읽지_못하면_기본_시각으로_보여준다() = runTest {
        enqueue(200, body(enabled = true, time = "8시"))

        assertEquals(NotificationSetting.DEFAULT.questionReminderTime, repository().get().getOrThrow().questionReminderTime)
    }

    @Test
    fun 허용_범위_밖_시각이면_서버의_code를_담아_실패한다() = runTest {
        enqueue(400, """{"isSuccess":false,"code":"SETTING400_1",""" +
            """"message":"질문 알림 시간은 09:00부터 21:59 사이로 설정해 주세요.","result":null}""")

        val error = repository().setQuestionReminderTime(LocalTime.of(8, 30)).exceptionOrNull()

        assertEquals("SETTING400_1", (error as KiriApiException).code)
    }

    @Test
    fun 연결이_끊기면_네트워크_오류로_실패한다() = runTest {
        server.enqueue(MockResponse.Builder().onRequestStart(SocketEffect.CloseSocket()).build())

        assertTrue(repository().get().exceptionOrNull() is IOException)
    }
}
