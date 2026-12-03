package com.kiri.uikit.color

import androidx.compose.ui.graphics.Color
import com.kiri.uikit.color.KiriPrimitiveColor as P

// Figma: 03 / Semantic Colors (KIRI/Color/Semantic) — Dark / Light 모드
// themed(dark, light): 현재 KiriColorMode에 맞는 색을 돌려준다
object KiriColor {
    object Bg {
        val Base: Color get() = themed(P.Neutral950, P.Neutral0)
        val Primary: Color get() = themed(P.Neutral900, P.Neutral50)
        val Secondary: Color get() = themed(P.Neutral850, P.Neutral100)
        val Tertiary: Color get() = themed(P.Neutral800, P.Neutral200)
        val Elevated: Color get() = themed(P.Neutral700, P.Neutral0)
        val Green: Color get() = themed(P.Green900, P.Green100)
        val GreenSoft: Color get() = themed(P.AlphaGreen10, P.AlphaGreen10)
        val Transparent: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
    }

    object Text {
        val Strong: Color get() = themed(P.Neutral50, P.Neutral1000)
        val Primary: Color get() = themed(P.Neutral200, P.Neutral950)
        val Secondary: Color get() = themed(P.Neutral300, P.Neutral700)
        val Tertiary: Color get() = themed(P.Neutral400, P.Neutral600)
        val Disabled: Color get() = themed(P.Neutral500, P.Neutral500)
        val Accent: Color get() = themed(P.Green500, P.GreenLightText)
        val Inverse: Color get() = themed(P.Neutral950, P.Neutral0)
        val OnGreen: Color get() = themed(P.Neutral950, P.Neutral950)
    }

    object Icon {
        val Strong: Color get() = themed(P.Neutral50, P.Neutral1000)
        val Primary: Color get() = themed(P.Neutral200, P.Neutral950)
        val Secondary: Color get() = themed(P.Neutral400, P.Neutral500)
        val Disabled: Color get() = themed(P.Neutral500, P.Neutral300)
        val Accent: Color get() = themed(P.Green500, P.GreenLightIcon)
        val OnGreen: Color get() = themed(P.Neutral950, P.Neutral950)
    }

    object Border {
        val Default: Color get() = themed(P.Neutral700, P.Neutral200)
        val Strong: Color get() = themed(P.Neutral600, P.Neutral300)
        val Subtle: Color get() = themed(P.Neutral800, P.Neutral100)
        val Transparent: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
    }

    val Divider: Color get() = themed(P.Neutral800, P.Neutral100)
    val FocusRing: Color get() = themed(P.Green300, P.GreenLightIcon)

    object Primary {
        val Default: Color get() = themed(P.Green500, P.GreenLightFill)
        val Pressed: Color get() = themed(P.Green600, P.Green600)
        val Disabled: Color get() = themed(P.Green800, P.Green200)
        val Container: Color get() = themed(P.AlphaGreen16, P.Green100)
    }

    object State {
        val Pressed: Color get() = themed(P.AlphaWhite08, P.AlphaBlack08)
        val Selected: Color get() = themed(P.AlphaWhite12, P.AlphaBlack12)
        val Overlay: Color get() = themed(P.AlphaBlack60, P.AlphaBlack30)
        val GreenPressed: Color get() = themed(P.AlphaGreen16, P.AlphaGreen16)
    }

    object Status {
        val Error: Color get() = themed(P.Red500, P.Red700)
        val ErrorBg: Color get() = themed(P.Red900, P.Red50)
        val Info: Color get() = themed(P.Blue500, P.Blue700)
        val InfoBg: Color get() = themed(P.Blue900, P.Blue50)
        val Success: Color get() = themed(P.Green500, P.GreenLightText)
        val SuccessBg: Color get() = themed(P.AlphaGreen10, P.Green100)
        val Warning: Color get() = themed(P.Yellow500, P.Yellow700)
        val WarningBg: Color get() = themed(P.Yellow900, P.Yellow50)
    }
}
