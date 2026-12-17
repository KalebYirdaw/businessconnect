package com.example.businessconnect.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

/**
 * One palette for the whole app. Every screen reads its colours from here,
 * so switching Dark / Light in Settings restyles everything at once.
 */
object AppColors {

    private var darkState by mutableStateOf(true)

    fun setDark(dark: Boolean) {
        if (darkState != dark) darkState = dark
    }

    val isDark: Boolean get() = darkState

    val background: Color
        get() = if (darkState) MidnightBg else LightBg

    val cardBlack: Color
        get() = if (darkState) MidnightCard else LightCard

    val elevatedBlack: Color
        get() = if (darkState) MidnightElevated else LightElevated

    val primaryBlue: Color
        get() = SkyBluePrimary

    val brightBlue: Color
        get() = if (darkState) SkyBlueLight else SkyBluePrimary

    val darkBlue: Color
        get() = SkyBlueDeep

    val text: Color
        get() = if (darkState) TextPrimaryDark else TextPrimaryLight

    val onAccent: Color
        get() = Color(0xFFFFFFFF)

    val secondaryText: Color
        get() = if (darkState) TextSecondaryDark else TextSecondaryLight

    val border: Color
        get() = if (darkState) MidnightBorder else LightBorder

    val green: Color
        get() = MintGreen

    val amber: Color
        get() = WarmAmber

    val error: Color
        get() = if (darkState) ErrorDark else ErrorLight

    val saveButton: Color
        get() = MintGreen

    val onSaveButton: Color
        get() = Color(0xFF002114)
}
