package com.alamsajid.calcunix

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alamsajid.calcunix.presentation.CalculatorViewModel
import com.alamsajid.calcunix.ui.screens.CalculatorCallbacks
import com.alamsajid.calcunix.ui.screens.CalculatorScreen
import com.alamsajid.calcunix.ui.theme.CalcunixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalcunixApp()
        }
    }
}

@Composable
fun CalcunixApp(viewModel: CalculatorViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val actions = remember(viewModel) {
        CalculatorCallbacks(
            onDigit = viewModel::onDigit,
            onDecimal = viewModel::onDecimal,
            onOperator = viewModel::onOperator,
            onFunction = viewModel::onFunction,
            onConstant = viewModel::onConstant,
            onOpenParen = viewModel::onOpenParen,
            onCloseParen = viewModel::onCloseParen,
            onPower = viewModel::onPower,
            onSquare = viewModel::onSquare,
            onFactorial = viewModel::onFactorial,
            onPercent = viewModel::onPercent,
            onToggleSign = viewModel::onToggleSign,
            onBackspace = viewModel::onBackspace,
            onEquals = viewModel::onEquals,
            onAns = viewModel::onAns,
            onToggleAngleMode = viewModel::onToggleAngleMode,
            onSetThemeMode = viewModel::onSetThemeMode,
            onSetDynamicColor = viewModel::onSetDynamicColor,
            onSetHaptics = viewModel::onSetHaptics,
            onSetAngleMode = viewModel::onSetAngleMode,
            onClear = viewModel::clear,
            onSelectHistory = viewModel::onSelectHistory,
            onDeleteHistory = viewModel::onDeleteHistory,
            onClearHistory = viewModel::onClearHistory,
        )
    }

    CalcunixTheme(
        themeMode = uiState.themeMode,
        dynamicColor = uiState.dynamicColor,
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
        ) {
            CalculatorScreen(
                uiState = uiState,
                actions = actions,
            )
        }
    }
}
