package com.aos.agent.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * v11「Kiln Porcelain」token 守护。改色值先改 Color.kt，再同步这里。
 */
class DesignTokensTest {

    @Test
    fun lightBackgroundTokens_matchDesignSpec() {
        assertEquals(Color(0xFFF5F7FB), AOSBgPrimaryLight)
        assertEquals(Color(0xFFFFFFFF), AOSBgSecondaryLight)
        assertEquals(Color(0xFFE8EEF9), AOSBgTertiaryLight)
        assertEquals(Color(0xFFF0F4FC), AOSBgElevatedLight)
    }

    @Test
    fun darkBackgroundTokens_matchDesignSpec() {
        assertEquals(Color(0xFF060B16), AOSBgPrimaryDark)
        assertEquals(Color(0xFF0C152B), AOSBgSecondaryDark)
        assertEquals(Color(0xFF13203A), AOSBgTertiaryDark)
        assertEquals(Color(0xFF162544), AOSBgElevatedDark)
    }

    @Test
    fun lightAccentAndStatusTokens_matchDesignSpec() {
        assertEquals(Color(0xFF1638A8), AOSAccentPrimaryLight)
        assertEquals(Color(0xFF0A1C44), AOSAccentSecondaryLight)
        assertEquals(Color(0xFF166534), AOSStatusSuccessLight)
        assertEquals(Color(0xFF92400E), AOSStatusWarningLight)
        assertEquals(Color(0xFFB91C1C), AOSStatusErrorLight)
        assertEquals(Color(0xFF1E40AF), AOSStatusInfoLight)
    }

    @Test
    fun darkAccentAndStatusTokens_matchDesignSpec() {
        assertEquals(Color(0xFF8AB4FF), AOSAccentPrimaryDark)
        assertEquals(Color(0xFFD6E4FF), AOSAccentSecondaryDark)
        assertEquals(Color(0xFF4ADE80), AOSStatusSuccessDark)
        assertEquals(Color(0xFFFFB84D), AOSStatusWarningDark)
        assertEquals(Color(0xFFFF8A80), AOSStatusErrorDark)
        assertEquals(Color(0xFF8AB4FF), AOSStatusInfoDark)
    }

    @Test
    fun lightTextTokens_matchDesignSpec() {
        assertEquals(Color(0xFF0C152B), AOSTextPrimaryLight)
        assertEquals(Color(0xFF3E4F6B), AOSTextSecondaryLight)
        assertEquals(Color(0xFF8A9AB5), AOSTextTertiaryLight)
    }

    @Test
    fun darkTextTokens_matchDesignSpec() {
        assertEquals(Color(0xFFF1F5FD), AOSTextPrimaryDark)
        assertEquals(Color(0xFFA9BCD8), AOSTextSecondaryDark)
        assertEquals(Color(0xFF64748F), AOSTextTertiaryDark)
    }

    @Test
    fun onAccentTexts_matchDesignSpec() {
        assertEquals(Color(0xFFFFFFFF), AOSOnAccentLight)
        assertEquals(Color(0xFF06102A), AOSOnAccentDark)
    }

    @Test
    fun touchTarget_meetsDrivingSafetyMinimum() {
        assertTrue(AOSSizing.touchTarget.value >= 72f)
    }

    @Test
    fun cardCorner_matchesSpec() {
        // v11：16dp 瓷边圆角；控件 10dp；瓷轨 20dp；轨项 14dp
        assertEquals(16f, AOSSizing.cardCorner.value, 0.001f)
        assertEquals(10f, AOSSizing.controlCorner.value, 0.001f)
        assertEquals(20f, AOSSizing.mastCorner.value, 0.001f)
        assertEquals(14f, AOSSizing.mastItemCorner.value, 0.001f)
    }

    @Test
    fun spacing_followsEightPointGrid() {
        listOf(AOSSpacing.sm, AOSSpacing.md, AOSSpacing.lg, AOSSpacing.xl).forEach { spacing ->
            assertEquals(0f, spacing.value % 8f, 0.001f)
        }
        assertEquals(4f, AOSSpacing.xs.value, 0.001f)
    }

    @Test
    fun typography_matchesTypeScale() {
        assertEquals(40f, AOSTypography.displayLarge.fontSize.value, 0.001f)
        assertEquals(28f, AOSTypography.headlineMedium.fontSize.value, 0.001f)
        assertEquals(20f, AOSTypography.titleMedium.fontSize.value, 0.001f)
        assertEquals(20f, AOSTypography.bodyMedium.fontSize.value, 0.001f)
        assertEquals(16f, AOSTypography.labelSmall.fontSize.value, 0.001f)
        assertEquals(18f, AOSDataText.standard.fontSize.value, 0.001f)
        assertEquals(30f, AOSDataText.large.fontSize.value, 0.001f)
    }

    @Test
    fun legendStyle_matchesSignatureTypeScale() {
        assertEquals(15f, aosLegendStyle.fontSize.value, 0.001f)
        assertTrue(aosLegendStyle.letterSpacing.type == androidx.compose.ui.unit.TextUnitType.Em)
        assertEquals(0.14f, aosLegendStyle.letterSpacing.value, 0.001f)
    }
}
