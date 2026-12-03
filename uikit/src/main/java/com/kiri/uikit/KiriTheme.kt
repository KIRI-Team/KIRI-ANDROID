package com.kiri.uikit

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import com.kiri.uikit.color.KiriColor
import com.kiri.uikit.color.KiriColorMode

private fun kiriDarkColors(): ColorScheme = darkColorScheme(
    primary = KiriColor.Primary.Default,
    onPrimary = KiriColor.Text.OnGreen,
    background = KiriColor.Bg.Base,
    onBackground = KiriColor.Text.Strong,
    surface = KiriColor.Bg.Primary,
    onSurface = KiriColor.Text.Strong,
    surfaceVariant = KiriColor.Bg.Secondary,
    onSurfaceVariant = KiriColor.Text.Secondary,
    outline = KiriColor.Border.Default,
)

private fun kiriLightColors(): ColorScheme = lightColorScheme(
    primary = KiriColor.Primary.Default,
    onPrimary = KiriColor.Text.OnGreen,
    background = KiriColor.Bg.Base,
    onBackground = KiriColor.Text.Strong,
    surface = KiriColor.Bg.Primary,
    onSurface = KiriColor.Text.Strong,
    surfaceVariant = KiriColor.Bg.Secondary,
    onSurfaceVariant = KiriColor.Text.Secondary,
    outline = KiriColor.Border.Default,
)

/**
 * @param darkTheme 앱(MainActivity)은 isSystemInDarkTheme()을 넘겨 시스템 설정을 따른다.
 * 기본값 다크는 KiriTheme 으로 감싼 미리보기·테스트가 예전처럼 다크로 그려지도록 둔 것이다.
 */
@Composable
fun KiriTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    // 하위 화면이 토큰을 읽기 전에 모드를 정해야 한다
    KiriColorMode.isLight = !darkTheme
    val colorScheme = if (darkTheme) kiriDarkColors() else kiriLightColors()
    MaterialTheme(colorScheme = colorScheme, typography = KiriTypography.Material, content = content)
}
