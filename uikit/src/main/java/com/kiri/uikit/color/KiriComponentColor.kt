package com.kiri.uikit.color

import androidx.compose.ui.graphics.Color
import com.kiri.uikit.color.KiriPrimitiveColor as P

// Figma: KIRI/Color/Component — 컴포넌트별 상태 색상 (Dark / Light)
// 라이트 값은 각 컴포넌트 변수가 가리키는 Semantic 변수의 Light 값을 따른다
object KiriComponentColor {
    object Button {
        object FilledAccent {
            val BgDefault: Color get() = themed(P.Green500, P.GreenLightFill)
            val BgPressed: Color get() = themed(P.Green600, P.Green600)
            val BgDisabled: Color get() = themed(P.Neutral800, P.Neutral200)
            val ContentDefault: Color get() = themed(P.Neutral950, P.Neutral950)
            val ContentPressed: Color get() = themed(P.Neutral950, P.Neutral950)
            val ContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
        }

        object FilledNeutral {
            val BgDefault: Color get() = themed(P.Neutral700, P.Neutral0)
            val BgPressed: Color get() = themed(P.Neutral800, P.Neutral200)
            val BgDisabled: Color get() = themed(P.Neutral850, P.Neutral100)
            val ContentDefault: Color get() = themed(P.Neutral200, P.Neutral950)
            val ContentPressed: Color get() = themed(P.Neutral200, P.Neutral950)
            val ContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
        }

        object Ghost {
            val BgDefault: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
            val BgPressed: Color get() = themed(P.AlphaGreen16, P.AlphaGreen16)
            val BgDisabled: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
            val ContentDefault: Color get() = themed(P.Green500, P.GreenLightText)
            val ContentPressed: Color get() = themed(P.Green600, P.Green600)
            val ContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
        }
    }

    object Card {
        val BgDefault: Color get() = themed(P.Neutral900, P.Neutral50)
        val BgPressed: Color get() = themed(P.Neutral800, P.Neutral100)
        val BgSelected: Color get() = themed(P.AlphaGreen16, P.Green100)
        val BgDisabled: Color get() = themed(P.Neutral900, P.Neutral50)
        val BorderDefault: Color get() = themed(P.Neutral800, P.Neutral100)
        val BorderPressed: Color get() = themed(P.Neutral700, P.Neutral200)
        val BorderSelected: Color get() = themed(P.Green500, P.GreenLightFill)
        val BorderDisabled: Color get() = themed(P.Neutral800, P.Neutral100)
    }

    object Chip {
        val BgDefault: Color get() = themed(P.Neutral800, P.Neutral200)
        val BgPressed: Color get() = themed(P.Neutral700, P.Neutral0)
        val BgSelected: Color get() = themed(P.AlphaGreen16, P.Green100)
        val BgDisabled: Color get() = themed(P.Neutral900, P.Neutral50)
        val BorderDefault: Color get() = themed(P.Neutral700, P.Neutral200)
        val BorderPressed: Color get() = themed(P.Neutral600, P.Neutral300)
        val BorderSelected: Color get() = themed(P.Green500, P.GreenLightFill)
        val BorderDisabled: Color get() = themed(P.Neutral800, P.Neutral100)
        val ContentDefault: Color get() = themed(P.Neutral300, P.Neutral700)
        val ContentPressed: Color get() = themed(P.Neutral200, P.Neutral950)
        val ContentSelected: Color get() = themed(P.Green500, P.GreenLightText)
        val ContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
    }

    object Input {
        val BgDefault: Color get() = themed(P.Neutral900, P.Neutral100)
        val BgFocus: Color get() = themed(P.Neutral900, P.Neutral100)
        val BgFilled: Color get() = themed(P.Neutral850, P.Neutral100)
        val BgError: Color get() = themed(P.Neutral900, P.Neutral100)
        val BgDisabled: Color get() = themed(P.Neutral850, P.Neutral50)
        val BorderDefault: Color get() = themed(P.Neutral700, P.Neutral400)
        val BorderFocus: Color get() = themed(P.Green500, P.GreenLightIcon)
        val BorderFilled: Color get() = themed(P.Neutral700, P.Neutral200)
        val BorderError: Color get() = themed(P.Red500, P.Red700)
        val BorderDisabled: Color get() = themed(P.Neutral800, P.Neutral100)
        val ContentDefault: Color get() = themed(P.Neutral200, P.Neutral950)
        val ContentFocus: Color get() = themed(P.Neutral200, P.Neutral950)
        val ContentFilled: Color get() = themed(P.Neutral200, P.Neutral950)
        val ContentError: Color get() = themed(P.Neutral200, P.Neutral950)
        val ContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
        val PlaceholderDefault: Color get() = themed(P.Neutral300, P.Neutral700)
        val PlaceholderFocus: Color get() = themed(P.Neutral300, P.Neutral700)
        val PlaceholderError: Color get() = themed(P.Neutral300, P.Neutral700)
        val PlaceholderDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
        val HelperDefault: Color get() = themed(P.Neutral400, P.Neutral600)
        val HelperFocus: Color get() = themed(P.Neutral400, P.Neutral600)
        val HelperFilled: Color get() = themed(P.Neutral400, P.Neutral600)
        val HelperError: Color get() = themed(P.Red500, P.Red700)
        val HelperDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
    }

    object Navigation {
        val BarBg: Color get() = themed(P.Neutral700, P.Neutral0)
        val BarBorder: Color get() = themed(P.Neutral600, P.Neutral300)
        val ItemBgDefault: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
        val ItemBgPressed: Color get() = themed(P.AlphaWhite08, P.AlphaBlack08)
        val ItemBgActive: Color get() = themed(P.Neutral950, P.Neutral0)
        val ItemBgDisabled: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
        val ItemContentDefault: Color get() = themed(P.Neutral400, P.Neutral600)
        val ItemContentPressed: Color get() = themed(P.Neutral200, P.Neutral950)
        val ItemContentActive: Color get() = themed(P.Neutral50, P.Neutral1000)
        val ItemContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
    }

    object Tab {
        val ContentDefault: Color get() = themed(P.Neutral400, P.Neutral600)
        val ContentPressed: Color get() = themed(P.Neutral200, P.Neutral950)
        val ContentActive: Color get() = themed(P.Neutral50, P.Neutral1000)
        val ContentDisabled: Color get() = themed(P.Neutral500, P.Neutral500)
        val IndicatorDefault: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
        val IndicatorPressed: Color get() = themed(P.Neutral600, P.Neutral300)
        val IndicatorActive: Color get() = themed(P.Neutral50, P.Neutral1000)
        val IndicatorDisabled: Color get() = themed(P.AlphaTransparent, P.AlphaTransparent)
    }
}
