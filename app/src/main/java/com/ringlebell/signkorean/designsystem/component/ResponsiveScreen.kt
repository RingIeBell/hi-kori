package com.ringlebell.signkorean.designsystem.component

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ringlebell.signkorean.designsystem.SignKoreanDimensions

internal fun responsiveContentWidth(maxWidth: Dp): Dp = maxWidth.coerceAtMost(430.dp)

@Composable
fun ResponsiveScreen(
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
    topPadding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val contentWidth = responsiveContentWidth(maxWidth)
        val columnModifier = Modifier
            .width(contentWidth)
            .fillMaxHeight()
            .padding(horizontal = SignKoreanDimensions.ScreenPadding)
            .padding(top = topPadding, bottom = 16.dp)
        Column(
            modifier = if (scrollable) columnModifier.verticalScroll(rememberScrollState()) else columnModifier,
            content = content,
        )
    }
}
