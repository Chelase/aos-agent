package com.aos.agent.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * v11 排版：窑瓷。标题收紧不撑爆，眉题大字距，数值等宽。
 * 车机 792px 高下 display 只到 40sp，headline 到 28sp，保证双语不断尾。
 */
private val uiFont = FontFamily.SansSerif
private val dataFont = FontFamily.Monospace

val AOSTypography = Typography(
    displayLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Bold, fontSize = 40.sp, lineHeight = 48.sp, letterSpacing = (-0.01f).em),
    headlineLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = (-0.01f).em),
    headlineMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Bold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = (-0.005f).em),
    headlineSmall = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp),
    titleLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 30.sp),
    titleMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = 20.sp, lineHeight = 28.sp),
    titleSmall = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = 18.sp, lineHeight = 26.sp),
    bodyLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 32.sp),
    bodyMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 20.sp, lineHeight = 30.sp),
    bodySmall = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 17.sp, lineHeight = 25.sp),
    labelLarge = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.SemiBold, fontSize = 19.sp, lineHeight = 27.sp, letterSpacing = 0.01f.em),
    labelMedium = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = 0.08f.em),
    labelSmall = TextStyle(fontFamily = uiFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp),
)

/** 窑瓷眉题：小字 + 大字距，全部大写使用。 */
val aosLegendStyle = TextStyle(
    fontFamily = uiFont, fontWeight = FontWeight.SemiBold,
    fontSize = 15.sp, lineHeight = 22.sp, letterSpacing = 0.14f.em,
)

/** 数值上方的 overline 标签。 */
val aosOverlineStyle = TextStyle(
    fontFamily = uiFont, fontWeight = FontWeight.Medium,
    fontSize = 13.sp, lineHeight = 19.sp, letterSpacing = 0.16f.em,
)

object AOSDataText {
    val standard = TextStyle(fontFamily = dataFont, fontWeight = FontWeight.Normal, fontSize = 18.sp, lineHeight = 26.sp, letterSpacing = 0.01f.em)
    val large = TextStyle(fontFamily = dataFont, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.01f).em)
    // 等宽格大小参与 PTY 尺寸计算，保留既有终端协议。
    val terminal = TextStyle(fontFamily = dataFont, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 32.sp)
}
