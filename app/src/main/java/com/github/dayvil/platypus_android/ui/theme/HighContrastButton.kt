package com.github.dayvil.platypus_android.ui.theme

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Opaque, outlined controls, including a dashed (rather than faded) disabled state. */
@Composable
fun HighContrastButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    toolbar: Boolean = false,
    content: @Composable RowScope.() -> Unit,
) {
    val interactions = remember { MutableInteractionSource() }
    val pressed by interactions.collectIsPressedAsState()
    val foreground = MaterialTheme.colorScheme.primary
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactions,
        modifier = modifier.defaultMinSize(minWidth = 52.dp, minHeight = 52.dp)
            .drawWithContent {
                drawContent()
                val width = (if (toolbar) 3.dp else 2.dp).toPx()
                drawRoundRect(
                    color = foreground,
                    topLeft = Offset(width / 2, width / 2),
                    size = Size(size.width - width, size.height - width),
                    cornerRadius = CornerRadius(12.dp.toPx() - width / 2),
                    style = Stroke(width, pathEffect = if (enabled) null else
                        PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 3.dp.toPx()))),
                )
            },
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (pressed) Color(0xFF333333) else Color.Black,
            contentColor = foreground,
            disabledContainerColor = Color.Black,
            disabledContentColor = foreground,
        ),
        contentPadding = PaddingValues(horizontal = if (toolbar) 20.dp else 12.dp, vertical = 8.dp),
        content = content,
    )
}
