package com.kiri.uikit.color

import androidx.compose.ui.graphics.ColorFilter
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// 색상 토큰은 KiriColorMode에 따라 다크(기존 앱 값) / 라이트(Figma Light 모드) 값을 돌려준다
class KiriColorModeTest {

    @After
    fun resetMode() {
        KiriColorMode.isLight = false
    }

    @Test
    fun `기본은 다크 모드이고 기존 다크 값을 그대로 쓴다`() {
        assertEquals(KiriPrimitiveColor.Neutral950, KiriColor.Bg.Base)
        assertEquals(KiriPrimitiveColor.Neutral50, KiriColor.Text.Strong)
        assertEquals(KiriPrimitiveColor.Neutral900, KiriComponentColor.Input.BgDefault)
        assertEquals(KiriPrimitiveColor.Green500, KiriComponentColor.Button.FilledAccent.BgDefault)
    }

    @Test
    fun `라이트 모드에서는 Figma 약관동의 화면의 라이트 값을 쓴다`() {
        KiriColorMode.isLight = true

        assertEquals(KiriPrimitiveColor.Neutral0, KiriColor.Bg.Base)
        assertEquals(KiriPrimitiveColor.Neutral1000, KiriColor.Text.Strong)
        assertEquals(KiriPrimitiveColor.Neutral600, KiriColor.Text.Tertiary)
        assertEquals(KiriPrimitiveColor.Neutral100, KiriComponentColor.Input.BgDefault)
        assertEquals(KiriPrimitiveColor.Neutral100, KiriComponentColor.Input.BgFilled)
        assertEquals(KiriPrimitiveColor.Neutral100, KiriComponentColor.Input.BorderDisabled)
        assertEquals(KiriPrimitiveColor.Neutral950, KiriComponentColor.Input.ContentFilled)
        assertEquals(KiriPrimitiveColor.GreenLightFill, KiriComponentColor.Button.FilledAccent.BgDefault)
        assertEquals(KiriPrimitiveColor.Neutral950, KiriComponentColor.Button.FilledAccent.ContentDefault)
    }

    @Test
    fun `모드를 다시 다크로 바꾸면 다크 값으로 돌아온다`() {
        KiriColorMode.isLight = true
        KiriColorMode.isLight = false

        assertEquals(KiriPrimitiveColor.Neutral950, KiriColor.Bg.Base)
    }

    @Test
    fun `라이트 전용 색은 다크에서 이미지 원래 색을 두고 라이트에서만 입힌다`() {
        assertNull(lightOnlyTint(KiriColor.Icon.Secondary))

        KiriColorMode.isLight = true

        assertEquals(ColorFilter.tint(KiriPrimitiveColor.Neutral500), lightOnlyTint(KiriColor.Icon.Secondary))
    }
}
