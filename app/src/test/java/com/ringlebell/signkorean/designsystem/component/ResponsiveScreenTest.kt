package com.ringlebell.signkorean.designsystem.component

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class ResponsiveScreenTest {
    @Test
    fun contentFrameNeverExceedsThePrototypePhoneWidth() {
        assertEquals(430.dp, responsiveContentWidth(500.dp))
        assertEquals(390.dp, responsiveContentWidth(390.dp))
    }
}
