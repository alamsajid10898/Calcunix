package com.alamsajid.calcunix.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamsajid.calcunix.ui.theme.ExpressionTextStyle
import com.alamsajid.calcunix.ui.theme.SpaceGroteskFamily

@Composable
fun CalculatorDisplay(
    expression: String,
    evaluatedExpression: String?,
    preview: String?,
    isError: Boolean,
    errorMessage: String?,
    errorNonce: Int,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val shake = remember { Animatable(0f) }

    LaunchedEffect(errorNonce) {
        if (errorNonce > 0) {
            shake.snapTo(0f)
            shake.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 380
                    -16f at 40
                    14f at 100
                    -10f at 160
                    7f at 220
                    -3f at 280
                },
            )
        }
    }

    val expressionLine = (if (evaluatedExpression != null) evaluatedExpression else expression)
        .let { if (it.length > 28) "…" + it.takeLast(27) else it }
    val resultText = when {
        isError -> errorMessage ?: "Error"
        evaluatedExpression != null -> expression
        preview != null -> preview
        expression.isEmpty() -> "0"
        else -> ""
    }
    val isFinal = evaluatedExpression != null && !isError

    val resultColor by animateColorAsState(
        targetValue = when {
            isError -> colors.error
            isFinal || preview != null -> colors.onSurface
            else -> colors.onSurfaceVariant
        },
        animationSpec = tween(180),
        label = "resultColor",
    )

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = colors.surfaceContainerLow,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { translationX = shake.value }
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = expressionLine.ifEmpty { " " },
                style = ExpressionTextStyle,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.End,
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                AnimatedContent(
                    targetState = resultText,
                    transitionSpec = {
                        (
                            fadeIn(animationSpec = tween(160)) +
                                slideInVertically(
                                    animationSpec = tween(180),
                                    initialOffsetY = { -it / 5 },
                                ) +
                                scaleIn(
                                    animationSpec = tween(180),
                                    initialScale = 0.92f,
                                )
                            ) togetherWith fadeOut(animationSpec = tween(90))
                    },
                    contentAlignment = Alignment.CenterEnd,
                    label = "resultReveal",
                ) { text ->
                    val sizeSp by animateFloatAsState(
                        targetValue = fontForLength(text.length),
                        animationSpec = tween(160),
                        label = "resultFontSize",
                    )
                    Text(
                        text = text,
                        color = resultColor,
                        fontFamily = SpaceGroteskFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = sizeSp.sp,
                        lineHeight = (sizeSp * 1.08f).sp,
                        letterSpacing = (-1).sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

private fun fontForLength(length: Int): Float = when {
    length <= 9 -> 60f
    length <= 13 -> 48f
    length <= 18 -> 38f
    length <= 26 -> 31f
    else -> 25f
}
