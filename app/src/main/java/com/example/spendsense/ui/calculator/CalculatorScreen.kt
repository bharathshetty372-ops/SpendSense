package com.example.spendsense.ui.calculator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// -----------------------------
// Styles & Colors
// -----------------------------
private val BackgroundColor = Color(0xFF0F0F10)
private val SecondaryTextColor = Color(0xFF9CA3AF)
private val MainTextColor = Color.White

private val ButtonBgDark = Color(0xFF1E1E1E)
private val ButtonBgDarkAlt = Color(0xFF2A2A2A)
private val Orange = Color(0xFFFF9800)
private val Green = Color(0xFF4CAF50)
private val Red = Color(0xFFD32F2F)

// -----------------------------
// UI State
// -----------------------------
data class CalculatorState(
    val mainDisplay: String = "0",
    val secondaryDisplay: String = "",
    val firstOperand: Double? = null,
    val operation: String? = null,
    val clearOnNextDigit: Boolean = true
)

// -----------------------------
// Actions
// -----------------------------
sealed class CalculatorAction {
    data class Digit(val digit: String) : CalculatorAction()
    object Decimal : CalculatorAction()
    data class Operation(val op: String) : CalculatorAction()
    object Equals : CalculatorAction()
    object Clear : CalculatorAction()
    data class Parentheses(val p: String) : CalculatorAction()
    data class Scientific(val func: String) : CalculatorAction()
}

// -----------------------------
// Reducer Logic
// -----------------------------
private fun reduce(state: CalculatorState, action: CalculatorAction): CalculatorState {
    return when (action) {

        is CalculatorAction.Digit -> {
            val current = if (state.clearOnNextDigit) "" else state.mainDisplay
            val newDisplay = when {
                current == "0" && action.digit == "0" -> "0"
                current == "0" && action.digit != "0" -> action.digit
                current.length >= 12 -> current
                else -> current + action.digit
            }

            state.copy(
                mainDisplay = if (newDisplay.isEmpty()) "0" else newDisplay,
                clearOnNextDigit = false
            )
        }

        CalculatorAction.Decimal -> {
            if (state.mainDisplay.contains(".")) state
            else state.copy(mainDisplay = state.mainDisplay + ".", clearOnNextDigit = false)
        }

        is CalculatorAction.Operation -> {
            val operand = state.mainDisplay.toDoubleOrNull() ?: 0.0
            state.copy(
                firstOperand = operand,
                operation = action.op,
                secondaryDisplay = "${formatNumber(operand)} ${action.op}",
                clearOnNextDigit = true
            )
        }

        CalculatorAction.Equals -> {
            val a = state.firstOperand ?: return state
            val b = state.mainDisplay.toDoubleOrNull() ?: 0.0
            val op = state.operation ?: return state

            val result = when (op) {
                "+" -> a + b
                "-" -> a - b
                "×", "x", "*" -> a * b
                "÷", "/" -> if (b != 0.0) a / b else Double.NaN
                else -> Double.NaN
            }

            state.copy(
                mainDisplay = if (result.isNaN()) "Error" else formatNumber(result),
                secondaryDisplay = "${formatNumber(a)} $op ${formatNumber(b)}",
                firstOperand = result,
                clearOnNextDigit = true
            )
        }

        CalculatorAction.Clear -> CalculatorState()

        else -> state // scientific & parentheses not implemented (UI only)
    }
}

private fun formatNumber(value: Double): String {
    val long = value.toLong()
    return if (value == long.toDouble()) long.toString()
    else String.format("%.6f", value).trimEnd('0').trimEnd('.')
}

// -----------------------------
// Main Composable
// -----------------------------
@Composable
fun CalculatorScreen() {
    var state by remember { mutableStateOf(CalculatorState()) }

    fun dispatch(action: CalculatorAction) {
        state = reduce(state, action)
    }

    Surface(modifier = Modifier.fillMaxSize(), color = BackgroundColor) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 18.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // DISPLAY
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1.6f),
                contentAlignment = Alignment.BottomEnd
            ) {
                Column(horizontalAlignment = Alignment.End, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = state.secondaryDisplay,
                        fontSize = 16.sp,
                        color = SecondaryTextColor,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = state.mainDisplay,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        color = MainTextColor,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.End,
                        maxLines = 1
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BUTTON GRID
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(3.4f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SmallButton("e", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Scientific("e")) }
                    SmallButton("π", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Scientific("π")) }
                    SmallButton("sin", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Scientific("sin")) }
                    SmallButton("deg", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Scientific("deg")) }
                    OpButton("÷", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Operation("÷")) }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ClearButton("C", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Clear) }
                    SmallButton("(", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Parentheses("(")) }
                    SmallButton(")", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Parentheses(")")) }
                    OpButton("×", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Operation("×")) }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumButton("7", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("7")) }
                    NumButton("8", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("8")) }
                    NumButton("9", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("9")) }
                    OpButton("-", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Operation("-")) }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumButton("4", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("4")) }
                    NumButton("5", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("5")) }
                    NumButton("6", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("6")) }
                    OpButton("+", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Operation("+")) }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NumButton("1", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("1")) }
                    NumButton("2", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("2")) }
                    NumButton("3", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Digit("3")) }
                    EqualButton("=", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Equals) }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    // Zero spans two weights (wide)
                    NumButton("0", modifier = Modifier.weight(2f)) { dispatch(CalculatorAction.Digit("0")) }
                    NumButton(".", modifier = Modifier.weight(1f)) { dispatch(CalculatorAction.Decimal) }
                }
            }
        }
    }
}

// -----------------------------
// Button Components (accept external modifier so weight() can be supplied by caller)
// -----------------------------
@Composable
private fun NumButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(78.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ButtonBgDark)
    ) {
        Text(text, fontSize = 28.sp, color = Color.White)
    }
}

@Composable
private fun SmallButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(56.dp),
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = ButtonBgDarkAlt)
    ) {
        Text(text, fontSize = 16.sp, color = Color.White)
    }
}

@Composable
private fun OpButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(78.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Orange, contentColor = Color.White)
    ) {
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun EqualButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(78.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Green, contentColor = Color.White)
    ) {
        Text(text, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun ClearButton(text: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(78.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Red, contentColor = Color.White)
    ) {
        Text(text, fontSize = 22.sp, fontWeight = FontWeight.Medium)
    }
}
