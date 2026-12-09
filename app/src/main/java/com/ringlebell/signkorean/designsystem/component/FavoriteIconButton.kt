package com.ringlebell.signkorean.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.Canvas
import com.ringlebell.signkorean.R
import com.ringlebell.signkorean.designsystem.SignKoreanColors
import com.ringlebell.signkorean.designsystem.SignKoreanDimensions

@Composable
fun FavoriteIconButton(
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accessibilityLabel: String? = null,
) {
    val defaultLabel = stringResource(if (isFavorite) R.string.remove_favorite else R.string.add_favorite)
    val label = accessibilityLabel ?: defaultLabel
    Box(
        modifier = modifier
            .size(SignKoreanDimensions.TouchTarget)
            .shadow(3.dp, CircleShape)
            .border(2.dp, SignKoreanColors.Line, CircleShape)
            .clip(CircleShape)
            .background(if (isFavorite) SignKoreanColors.SoftYellow else SignKoreanColors.Surface)
            .clickable(role = Role.Button, onClickLabel = label, onClick = onClick)
            .semantics {
                contentDescription = label
                selected = isFavorite
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(24.dp)) {
            val points = listOf(
                0.5f to 0.02f, 0.62f to 0.38f, 0.98f to 0.38f, 0.69f to 0.60f,
                0.80f to 0.96f, 0.5f to 0.74f, 0.20f to 0.96f, 0.31f to 0.60f,
                0.02f to 0.38f, 0.38f to 0.38f,
            )
            val path = Path().apply {
                points.forEachIndexed { index, (x, y) ->
                    val px = x * size.width
                    val py = y * size.height
                    if (index == 0) moveTo(px, py) else lineTo(px, py)
                }
                close()
            }
            if (isFavorite) {
                drawPath(path, Color(0xFFFFCF40))
                drawPath(path, Color(0xFFFFC83D), style = Stroke(width = 1.5.dp.toPx()))
            } else drawPath(path, Color(0xFFFFC83D), style = Stroke(width = 2.dp.toPx()))
        }
    }
}
