package com.alamsajid.calcunix.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamsajid.calcunix.ui.theme.SpaceGroteskFamily

enum class KeyStyle { Number, Operator, Function, Action, Equals, Utility }

@Composable
fun CalcKey(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: KeyStyle = KeyStyle.Number,
    hapticsEnabled: Boolean = true,
    cornerRadius: Dp = 24.dp,
    fontSize: Int = 26,
    fontFamily: FontFamily = SpaceGroteskFamily,
    contentDescription: String? = null,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.9f else 1f,
        animationSpec = spring(
            dampingRatio = 0.5f,
            stiffness = Spring.StiffnessMediumLow,
        ),
        label = "calcKeyScale",
    )
    val haptic = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme

    val (container: Color, content: Color) = when (style) {
        KeyStyle.Number -> colors.surfaceContainerHigh to colors.onSurface
        KeyStyle.Operator -> colors.primaryContainer to colors.onPrimaryContainer
        KeyStyle.Function -> colors.secondaryContainer to colors.onSecondaryContainer
        KeyStyle.Action -> colors.tertiaryContainer to colors.onTertiaryContainer
        KeyStyle.Equals -> colors.primary to colors.onPrimary
        KeyStyle.Utility -> colors.surfaceContainerHighest to colors.onSurfaceVariant
    }

    val descriptionModifier = contentDescription?.let { desc ->
        Modifier.semantics { this.contentDescription = desc }
    } ?: Modifier

    val fullModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .then(descriptionModifier)

    Surface(
        onClick = {
            if (hapticsEnabled) {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            }
            onClick()
        },
        modifier = fullModifier,
        shape = RoundedCornerShape(cornerRadius),
        color = container,
        contentColor = content,
        tonalElevation = if (style == KeyStyle.Number || style == KeyStyle.Utility) 1.dp else 0.dp,
        shadowElevation = if (style == KeyStyle.Equals) 6.dp else 0.dp,
        interactionSource = interactionSource,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(2.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                fontSize = fontSize.sp,
                fontFamily = fontFamily,
                fontWeight = if (style == KeyStyle.Number || style == KeyStyle.Equals) {
                    FontWeight.SemiBold
                } else {
                    FontWeight.Medium
                },
                maxLines = 1,
                softWrap = false,
                color = content,
            )
        }
    }
}
