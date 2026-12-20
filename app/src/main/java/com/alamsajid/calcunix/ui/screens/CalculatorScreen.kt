package com.alamsajid.calcunix.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alamsajid.calcunix.R
import com.alamsajid.calcunix.data.HistoryEntry
import com.alamsajid.calcunix.data.ThemeMode
import com.alamsajid.calcunix.domain.AngleMode
import com.alamsajid.calcunix.presentation.CalculatorUiState
import com.alamsajid.calcunix.ui.components.CalcKey
import com.alamsajid.calcunix.ui.components.CalculatorDisplay
import com.alamsajid.calcunix.ui.components.KeyStyle
import com.alamsajid.calcunix.ui.theme.ManropeFamily
import com.alamsajid.calcunix.ui.theme.SpaceGroteskFamily

data class CalculatorCallbacks(
    val onDigit: (Char) -> Unit,
    val onDecimal: () -> Unit,
    val onOperator: (String) -> Unit,
    val onFunction: (String) -> Unit,
    val onConstant: (String) -> Unit,
    val onOpenParen: () -> Unit,
    val onCloseParen: () -> Unit,
    val onPower: () -> Unit,
    val onSquare: () -> Unit,
    val onFactorial: () -> Unit,
    val onPercent: () -> Unit,
    val onToggleSign: () -> Unit,
    val onBackspace: () -> Unit,
    val onClear: () -> Unit,
    val onEquals: () -> Unit,
    val onAns: () -> Unit,
    val onToggleAngleMode: () -> Unit,
    val onSetAngleMode: (AngleMode) -> Unit,
    val onSetThemeMode: (ThemeMode) -> Unit,
    val onSetDynamicColor: (Boolean) -> Unit,
    val onSetHaptics: (Boolean) -> Unit,
    val onSelectHistory: (HistoryEntry) -> Unit,
    val onDeleteHistory: (Long) -> Unit,
    val onClearHistory: () -> Unit,
)

@Composable
fun CalculatorScreen(
    uiState: CalculatorUiState,
    actions: CalculatorCallbacks,
    modifier: Modifier = Modifier,
) {
    var scientific by rememberSaveable { mutableStateOf(false) }
    var showHistory by rememberSaveable { mutableStateOf(false) }
    var showSettings by rememberSaveable { mutableStateOf(false) }

    val colors = MaterialTheme.colorScheme

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
    ) {
        val isWide = maxWidth > maxHeight && maxWidth >= 600.dp
        val topBar: @Composable () -> Unit = {
            TopBar(
                uiState = uiState,
                scientific = scientific,
                onToggleScientific = { scientific = !scientific },
                onToggleAngle = actions.onToggleAngleMode,
                onHistoryClick = { showHistory = true },
                onSettingsClick = { showSettings = true },
            )
        }

        if (isWide) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    topBar()
                    CalculatorDisplay(
                        expression = uiState.expression,
                        evaluatedExpression = uiState.evaluatedExpression,
                        preview = uiState.preview,
                        isError = uiState.isError,
                        errorMessage = uiState.errorMessage,
                        errorNonce = uiState.errorNonce,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                }
                Keypad(
                    scientific = scientific,
                    hapticsEnabled = uiState.haptics,
                    actions = actions,
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight(),
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                topBar()
                CalculatorDisplay(
                    expression = uiState.expression,
                    evaluatedExpression = uiState.evaluatedExpression,
                    preview = uiState.preview,
                    isError = uiState.isError,
                    errorMessage = uiState.errorMessage,
                    errorNonce = uiState.errorNonce,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.34f),
                )
                Keypad(
                    scientific = scientific,
                    hapticsEnabled = uiState.haptics,
                    actions = actions,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.66f),
                )
            }
        }
    }

    if (showHistory) {
        HistorySheet(
            history = uiState.history,
            onSelect = actions.onSelectHistory,
            onDelete = actions.onDeleteHistory,
            onClearAll = actions.onClearHistory,
            onDismiss = { showHistory = false },
        )
    }

    if (showSettings) {
        SettingsSheet(
            themeMode = uiState.themeMode,
            dynamicColor = uiState.dynamicColor,
            haptics = uiState.haptics,
            angleMode = uiState.angleMode,
            onThemeModeChange = actions.onSetThemeMode,
            onDynamicColorChange = actions.onSetDynamicColor,
            onHapticsChange = actions.onSetHaptics,
            onAngleModeChange = actions.onSetAngleMode,
            onDismiss = { showSettings = false },
        )
    }
}

@Composable
private fun TopBar(
    uiState: CalculatorUiState,
    scientific: Boolean,
    onToggleScientific: () -> Unit,
    onToggleAngle: () -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val sciDescription = stringResource(R.string.cd_scientific)
    val angleDescription = stringResource(R.string.cd_toggle_angle)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(colors.primary, colors.secondary),
                    )
                ),
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineSmall,
            fontFamily = SpaceGroteskFamily,
            fontWeight = FontWeight.Bold,
            letterSpacing = (-0.6).sp,
            color = colors.onBackground,
        )
        Spacer(Modifier.weight(1f))
        Surface(
            onClick = onToggleScientific,
            modifier = Modifier.semantics { contentDescription = sciDescription },
            shape = CircleShape,
            color = if (scientific) colors.secondaryContainer else colors.surfaceContainerHigh,
            contentColor = if (scientific) colors.onSecondaryContainer else colors.onSurfaceVariant,
        ) {
            Text(
                text = "fx",
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
            )
        }
        Spacer(Modifier.width(6.dp))
        Surface(
            onClick = onToggleAngle,
            modifier = Modifier.semantics { contentDescription = angleDescription },
            shape = CircleShape,
            color = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ) {
            Text(
                text = if (uiState.angleMode == AngleMode.DEG) {
                    stringResource(R.string.angle_deg)
                } else {
                    stringResource(R.string.angle_rad)
                },
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                fontFamily = SpaceGroteskFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
            )
        }
        Spacer(Modifier.width(2.dp))
        IconButton(
            onClick = onHistoryClick,
            modifier = Modifier.size(42.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_history),
                contentDescription = stringResource(R.string.cd_history),
                tint = colors.onSurfaceVariant,
            )
        }
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier.size(42.dp),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_settings),
                contentDescription = stringResource(R.string.cd_settings),
                tint = colors.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun Keypad(
    scientific: Boolean,
    hapticsEnabled: Boolean,
    actions: CalculatorCallbacks,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = scientific,
        transitionSpec = {
            (
                fadeIn(animationSpec = tween(220)) +
                    slideInVertically(animationSpec = tween(240)) { it / 10 }
                ) togetherWith (
                fadeOut(animationSpec = tween(140)) +
                    slideOutVertically(animationSpec = tween(180)) { -it / 10 }
                )
        },
        modifier = modifier,
        label = "keypadMode",
    ) { isScientific ->
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (isScientific) {
                ScientificRow1(hapticsEnabled, actions)
                ScientificRow2(hapticsEnabled, actions)
                ScientificRow3(hapticsEnabled, actions)
            } else {
                BasicRow1(hapticsEnabled, actions)
                BasicRow2(hapticsEnabled, actions)
                BasicRow3(hapticsEnabled, actions)
                BasicRow4(hapticsEnabled, actions)
                BasicRow5(hapticsEnabled, actions)
            }
        }
    }
}

@Composable
private fun RowScope.RowScopeKey(
    label: String,
    onClick: () -> Unit,
    hapticsEnabled: Boolean,
    style: KeyStyle = KeyStyle.Number,
    fontSize: Int = 26,
    cornerRadius: Int = 24,
    fontFamily: androidx.compose.ui.text.font.FontFamily = SpaceGroteskFamily,
    contentDescription: String? = null,
) {
    CalcKey(
        label = label,
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .fillMaxHeight(),
        style = style,
        hapticsEnabled = hapticsEnabled,
        cornerRadius = cornerRadius.dp,
        fontSize = fontSize,
        fontFamily = fontFamily,
        contentDescription = contentDescription,
    )
}

@Composable
private fun ColumnScope.ScientificRow1(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("sin", { actions.onFunction("sin(") }, hapticsEnabled, KeyStyle.Function, fontSize = 15, cornerRadius = 18)
        RowScopeKey("cos", { actions.onFunction("cos(") }, hapticsEnabled, KeyStyle.Function, fontSize = 15, cornerRadius = 18)
        RowScopeKey("tan", { actions.onFunction("tan(") }, hapticsEnabled, KeyStyle.Function, fontSize = 15, cornerRadius = 18)
        RowScopeKey("ln", { actions.onFunction("ln(") }, hapticsEnabled, KeyStyle.Function, fontSize = 15, cornerRadius = 18)
        RowScopeKey("log", { actions.onFunction("log(") }, hapticsEnabled, KeyStyle.Function, fontSize = 15, cornerRadius = 18)
    }
}

@Composable
private fun ColumnScope.ScientificRow2(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("√", { actions.onFunction("√(") }, hapticsEnabled, KeyStyle.Function, fontSize = 20, cornerRadius = 18)
        RowScopeKey("x²", { actions.onSquare() }, hapticsEnabled, KeyStyle.Function, fontSize = 17, cornerRadius = 18)
        RowScopeKey("xʸ", { actions.onPower() }, hapticsEnabled, KeyStyle.Function, fontSize = 17, cornerRadius = 18)
        RowScopeKey("(", { actions.onOpenParen() }, hapticsEnabled, KeyStyle.Function, fontSize = 22, cornerRadius = 18)
        RowScopeKey(")", { actions.onCloseParen() }, hapticsEnabled, KeyStyle.Function, fontSize = 22, cornerRadius = 18)
    }
}

@Composable
private fun ColumnScope.ScientificRow3(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("π", { actions.onConstant("π") }, hapticsEnabled, KeyStyle.Function, fontSize = 22, cornerRadius = 18)
        RowScopeKey("e", { actions.onConstant("e") }, hapticsEnabled, KeyStyle.Function, fontSize = 20, cornerRadius = 18)
        RowScopeKey("1/x", { actions.onFunction("inv(") }, hapticsEnabled, KeyStyle.Function, fontSize = 15, cornerRadius = 18)
        RowScopeKey("n!", { actions.onFactorial() }, hapticsEnabled, KeyStyle.Function, fontSize = 16, cornerRadius = 18)
        RowScopeKey("ANS", { actions.onAns() }, hapticsEnabled, KeyStyle.Function, fontSize = 13, cornerRadius = 18)
    }
}

@Composable
private fun ColumnScope.BasicRow1(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    val backspaceDescription = stringResource(R.string.cd_backspace)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("AC", { actions.onClear() }, hapticsEnabled, KeyStyle.Action, fontSize = 20, fontFamily = ManropeFamily)
        RowScopeKey("⌫", { actions.onBackspace() }, hapticsEnabled, KeyStyle.Action, fontSize = 23, contentDescription = backspaceDescription)
        RowScopeKey("%", { actions.onPercent() }, hapticsEnabled, KeyStyle.Action, fontSize = 22)
        RowScopeKey("÷", { actions.onOperator("÷") }, hapticsEnabled, KeyStyle.Operator, fontSize = 28)
    }
}

@Composable
private fun ColumnScope.BasicRow2(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("7", { actions.onDigit('7') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("8", { actions.onDigit('8') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("9", { actions.onDigit('9') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("×", { actions.onOperator("×") }, hapticsEnabled, KeyStyle.Operator, fontSize = 28)
    }
}

@Composable
private fun ColumnScope.BasicRow3(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("4", { actions.onDigit('4') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("5", { actions.onDigit('5') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("6", { actions.onDigit('6') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("−", { actions.onOperator("−") }, hapticsEnabled, KeyStyle.Operator, fontSize = 28)
    }
}

@Composable
private fun ColumnScope.BasicRow4(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("1", { actions.onDigit('1') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("2", { actions.onDigit('2') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("3", { actions.onDigit('3') }, hapticsEnabled, fontSize = 27)
        RowScopeKey("+", { actions.onOperator("+") }, hapticsEnabled, KeyStyle.Operator, fontSize = 28)
    }
}

@Composable
private fun ColumnScope.BasicRow5(hapticsEnabled: Boolean, actions: CalculatorCallbacks) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RowScopeKey("±", { actions.onToggleSign() }, hapticsEnabled, KeyStyle.Action, fontSize = 24)
        RowScopeKey("0", { actions.onDigit('0') }, hapticsEnabled, fontSize = 27)
        RowScopeKey(".", { actions.onDecimal() }, hapticsEnabled, fontSize = 28)
        RowScopeKey("=", { actions.onEquals() }, hapticsEnabled, KeyStyle.Equals, fontSize = 30, cornerRadius = 26)
    }
}
