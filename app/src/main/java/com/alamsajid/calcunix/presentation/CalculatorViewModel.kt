package com.alamsajid.calcunix.presentation

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.alamsajid.calcunix.data.HistoryEntry
import com.alamsajid.calcunix.data.HistoryRepository
import com.alamsajid.calcunix.data.SettingsRepository
import com.alamsajid.calcunix.data.ThemeMode
import com.alamsajid.calcunix.domain.AngleMode
import com.alamsajid.calcunix.domain.CalculatorEngine
import com.alamsajid.calcunix.domain.CalculatorException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CalculatorUiState(
    val expression: String = "",
    val evaluatedExpression: String? = null,
    val preview: String? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val errorNonce: Int = 0,
    val justEvaluated: Boolean = false,
    val angleMode: AngleMode = AngleMode.DEG,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val haptics: Boolean = true,
    val history: List<HistoryEntry> = emptyList(),
    val lastResult: String? = null,
)

class CalculatorViewModel(application: Application) : AndroidViewModel(application) {

    private val settingsRepository = SettingsRepository(application)
    private val historyRepository = HistoryRepository(application)

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            settingsRepository.settings.collect { settings ->
                _uiState.update { state ->
                    val shouldRecomputePreview = state.expression.isNotEmpty() && !state.justEvaluated && !state.isError
                    state.copy(
                        themeMode = settings.themeMode,
                        dynamicColor = settings.dynamicColor,
                        haptics = settings.haptics,
                        angleMode = settings.angleMode,
                        preview = if (shouldRecomputePreview) {
                            CalculatorEngine.preview(state.expression, settings.angleMode)
                        } else {
                            state.preview
                        },
                    )
                }
            }
        }
        viewModelScope.launch {
            historyRepository.history.collect { entries ->
                _uiState.update { it.copy(history = entries) }
            }
        }
    }

    // region Input handling

    fun onDigit(digit: Char) {
        val state = _uiState.value
        val base = when {
            state.isError -> ""
            state.justEvaluated -> ""
            else -> state.expression
        }
        val candidate = if (isStandaloneTrailingZero(base)) base.dropLast(1) + digit else base + digit
        setExpression(candidate)
    }

    fun onDecimal() {
        val state = _uiState.value
        val base = when {
            state.isError -> ""
            state.justEvaluated -> ""
            else -> state.expression
        }
        val trailing = Regex("[0-9.]*$").find(base)?.value.orEmpty()
        if (trailing.contains('.')) return
        val candidate = if (trailing.isEmpty()) base + "0." else base + "."
        setExpression(candidate)
    }

    fun onOperator(operator: String) {
        val state = _uiState.value
        if (state.isError) return
        val e = if (state.justEvaluated) state.expression.replace(",", "") else state.expression
        if (e.isEmpty()) {
            if (operator == "\u2212") setExpression("\u2212") // unary minus
            return
        }
        val last = e.last()
        val isOperator = last in "+-\u2212*\u00D7/\u00F7^"
        if (isOperator) {
            if (last == '(') {
                if (operator == "\u2212") setExpression(e + operator)
                return
            }
            if (operator == "\u2212" && last in "\u00D7\u00F7^") {
                setExpression(e + operator)
            } else {
                setExpression(e.dropLast(1) + operator)
            }
            return
        }
        if (last == '(') {
            if (operator == "\u2212") setExpression(e + operator)
            return
        }
        setExpression(e + operator)
    }

    fun onFunction(token: String) {
        val state = _uiState.value
        val base = if (state.isError || state.justEvaluated) "" else state.expression
        setExpression(base + token)
    }

    fun onConstant(symbol: String) {
        val state = _uiState.value
        val base = if (state.isError || state.justEvaluated) "" else state.expression
        setExpression(base + symbol)
    }

    fun onOpenParen() {
        val state = _uiState.value
        val base = if (state.isError || state.justEvaluated) "" else state.expression
        setExpression(base + "(")
    }

    fun onCloseParen() {
        val state = _uiState.value
        if (state.isError || state.justEvaluated) return
        val e = state.expression
        if (e.isEmpty()) return
        val opens = e.count { it == '(' }
        val closes = e.count { it == ')' }
        if (opens <= closes) return
        if (e.last() in "+-\u2212*\u00D7/\u00F7^(") return
        setExpression(e + ")")
    }

    fun onPower() {
        val state = _uiState.value
        if (state.isError) return
        val e = state.expression
        if (e.isEmpty() || e.last() in "+-\u2212*\u00D7/\u00F7^(") return
        setExpression(e + "^")
    }

    fun onSquare() {
        val state = _uiState.value
        if (state.isError) return
        val e = state.expression
        if (e.isEmpty() || e.last() in "+-\u2212*\u00D7/\u00F7^(") return
        setExpression(e + "\u00B2")
    }

    fun onFactorial() {
        val state = _uiState.value
        if (state.isError) return
        val e = state.expression
        if (e.isEmpty() || e.last() in "+-\u2212*\u00D7/\u00F7^(") return
        setExpression(e + "!")
    }

    fun onPercent() {
        val state = _uiState.value
        if (state.isError) return
        val e = state.expression
        if (e.isEmpty() || e.last() in "+-\u2212*\u00D7/\u00F7^(") return
        setExpression(e + "%")
    }

    fun onToggleSign() {
        val state = _uiState.value
        if (state.isError) {
            clear()
            return
        }
        if (state.justEvaluated) {
            val e = state.expression
            val toggled = when {
                e.startsWith("\u2212") -> e.substring(1)
                e.startsWith("-") -> e.substring(1)
                else -> "\u2212$e"
            }
            setExpression(toggled)
            return
        }
        val e = state.expression
        if (e.isEmpty()) {
            setExpression("\u2212")
            return
        }
        val match = Regex("(\\d+\\.?\\d*)$").find(e)
        if (match != null) {
            val start = match.range.first
            val negativeBefore = start > 0 && e[start - 1] == '\u2212' &&
                (start - 1 == 0 || e[start - 2] in "+-\u2212*\u00D7/\u00F7^(")
            val updated = if (negativeBefore) {
                e.removeRange(start - 1, start)
            } else {
                e.substring(0, start) + "\u2212" + e.substring(start)
            }
            setExpression(updated)
        }
    }

    fun onAns() {
        val state = _uiState.value
        val ans = state.lastResult ?: return
        val base = when {
            state.isError -> ""
            state.justEvaluated -> ""
            else -> state.expression
        }
        setExpression(base + ans)
    }

    fun onBackspace() {
        val state = _uiState.value
        if (state.isError) {
            clear()
            return
        }
        var e = state.expression
        if (e.isEmpty()) return
        val functionTokens = listOf(
            "asin(", "acos(", "atan(", "sqrt(", "sin(", "cos(", "tan(",
            "ln(", "log(", "inv(", "abs(", "\u221A(",
        )
        val matched = functionTokens.firstOrNull { e.endsWith(it) }
        e = if (matched != null) e.dropLast(matched.length) else e.dropLast(1)
        setExpression(e)
    }

    fun clear() {
        setExpression("")
    }

    fun onEquals() {
        val state = _uiState.value
        if (state.isError || state.expression.isBlank()) return
        val expression = state.expression.replace(",", "")
        try {
            val value = CalculatorEngine.evaluate(expression, state.angleMode)
            val formatted = CalculatorEngine.formatGrouped(value)
            val plain = CalculatorEngine.format(value)
            val entry = HistoryEntry(
                id = System.currentTimeMillis(),
                expression = expression,
                result = formatted,
                timestamp = System.currentTimeMillis(),
            )
            viewModelScope.launch { historyRepository.add(entry) }
            _uiState.update {
                it.copy(
                    expression = formatted,
                    evaluatedExpression = expression,
                    preview = formatted,
                    isError = false,
                    errorMessage = null,
                    justEvaluated = true,
                    lastResult = plain,
                )
            }
        } catch (e: CalculatorException) {
            _uiState.update {
                it.copy(
                    evaluatedExpression = expression,
                    isError = true,
                    errorMessage = e.message ?: "Invalid expression",
                    justEvaluated = false,
                    errorNonce = it.errorNonce + 1,
                )
            }
        }
    }

    // endregion

    // region Settings & History

    fun onToggleAngleMode() {
        val newMode = if (_uiState.value.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG
        viewModelScope.launch { settingsRepository.setAngleMode(newMode) }
    }

    fun onSetAngleMode(mode: AngleMode) {
        viewModelScope.launch { settingsRepository.setAngleMode(mode) }
    }

    fun onSetThemeMode(mode: ThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun onSetDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDynamicColor(enabled) }
    }

    fun onSetHaptics(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setHaptics(enabled) }
    }

    fun onSelectHistory(entry: HistoryEntry) {
        _uiState.update {
            it.copy(
                expression = entry.result,
                evaluatedExpression = entry.expression,
                preview = entry.result,
                isError = false,
                errorMessage = null,
                justEvaluated = true,
                lastResult = entry.result.replace(",", ""),
            )
        }
    }

    fun onDeleteHistory(id: Long) {
        viewModelScope.launch { historyRepository.remove(id) }
    }

    fun onClearHistory() {
        viewModelScope.launch { historyRepository.clear() }
    }

    // endregion

    private fun isStandaloneTrailingZero(expression: String): Boolean {
        if (!expression.endsWith("0")) return false
        if (expression.length == 1) return true
        val before = expression[expression.length - 2]
        return before in "+-\u2212*\u00D7/\u00F7^("
    }

    private fun setExpression(
        newExpression: String,
        evaluatedExpression: String? = null,
        justEvaluated: Boolean = false,
    ) {
        val angleMode = _uiState.value.angleMode
        val preview = if (newExpression.isEmpty()) {
            null
        } else {
            CalculatorEngine.preview(newExpression, angleMode)
        }
        _uiState.update {
            it.copy(
                expression = newExpression,
                evaluatedExpression = evaluatedExpression,
                preview = preview,
                isError = false,
                errorMessage = null,
                justEvaluated = justEvaluated,
            )
        }
    }
}
