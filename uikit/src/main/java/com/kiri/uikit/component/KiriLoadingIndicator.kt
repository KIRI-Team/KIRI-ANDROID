package com.kiri.uikit.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.kiri.uikit.KiriTheme
import com.kiri.uikit.color.KiriColor
import com.kiri.uikit.color.KiriColorMode

// 1초에 한 바퀴 도는 로딩 표시. 연한 회색 원 위로 진한 회색 호(225도)가 돈다
// 다크: 원 #343433, 호 #595959 (기존 이미지와 같은 색)
// 라이트: 원 #EEEEED, 호 #B3B3B3 (Figma 11520:10206)
@Composable
fun KiriLoadingIndicator(
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "loading")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "loading_rotation",
    )
    val isLight = KiriColorMode.isLight
    val trackColor = if (isLight) KiriColor.Bg.Secondary else KiriColor.Border.Subtle
    val arcColor = KiriColor.Border.Strong

    Canvas(
        modifier = modifier
            .size(48.dp)
            .semantics { contentDescription = "로딩 중" }
            .rotate(rotation)
            .testTag("kiri_loading_indicator"),
    ) {
        drawSpinner(trackColor, arcColor)
    }
}

// 이전 스피너 이미지(48 기준, 반지름 22.36, 두께 3.27)와 같은 비율로 그린다
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawSpinner(trackColor: Color, arcColor: Color) {
    val strokeWidth = size.minDimension * STROKE_RATIO
    val diameter = size.minDimension - strokeWidth
    val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
    val arcSize = Size(diameter, diameter)
    val stroke = Stroke(width = strokeWidth)
    drawArc(trackColor, startAngle = 0f, sweepAngle = 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
    drawArc(arcColor, startAngle = 0f, sweepAngle = ARC_SWEEP, useCenter = false, topLeft = topLeft, size = arcSize, style = stroke)
}

private const val STROKE_RATIO = 3.27273f / 48f
private const val ARC_SWEEP = 225f

@Preview(backgroundColor = 0xFF1A1A1A, showBackground = true)
@Composable
private fun KiriLoadingIndicatorPreview() {
    KiriLoadingIndicator()
}

@Preview(backgroundColor = 0xFFFFFFFE, showBackground = true)
@Composable
private fun KiriLoadingIndicatorLightPreview() {
    KiriTheme(darkTheme = false) { KiriLoadingIndicator() }
}
