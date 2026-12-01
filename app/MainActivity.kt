
package com.mika.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MikaCalculator()
            }
        }
    }
}

private val BackgroundTop = Color(0xFF17152F)
private val BackgroundBottom = Color(0xFF090B19)
private val Glass = Color(0x33FFFFFF)
private val Accent = Color(0xFFB99CFF)
private val White = Color(0xFFF8F5FF)

@Composable
fun MikaCalculator() {
    var expression by remember { mutableStateOf("0") }
    var result by remember { mutableStateOf("0") }
    var justCalculated by remember { mutableStateOf(false) }

    fun press(value: String) {
        when (value) {
            "AC" -> {
                expression = "0"
                result = "0"
                justCalculated = false
            }

            "DEL" -> {
                expression = if (expression.length <= 1) {
                    "0"
                } else {
                    expression.dropLast(1)
                }
                justCalculated = false
            }

            "=" -> {
                try {
                    val answer = ExpressionParser(expression).parse()
                    if (!answer.isFinite()) {
                        result = "Error"
                    } else {
                        result = if (answer == answer.toLong().toDouble()) {
                            answer.toLong().toString()
                        } else {
                            BigDecimal.valueOf(answer)
                                .stripTrailingZeros()
                                .toPlainString()
                        }
                        expression = result
                        justCalculated = true
                    }
                } catch (_: Exception) {
                    result = "Error"
                }
            }

            "+", "-", "×", "÷" -> {
                val operator = when (value) {
                    "×" -> "*"
                    "÷" -> "/"
                    else -> value
                }

                if (justCalculated) {
                    justCalculated = false
                }

                if (expression == "0" && operator != "-") return

                if (expression.last() in "+-*/") {
                    expression = expression.dropLast(1) + operator
                } else {
                    expression += operator
                }
            }

            "." -> {
                if (justCalculated) {
                    expression = "0"
                    justCalculated = false
                }

                val currentNumber = expression
                    .split(Regex("[+*/-]"))
                    .lastOrNull() ?: ""

                if (!currentNumber.contains(".")) {
                    expression += if (
                        expression.lastOrNull()?.isDigit() == true
                    ) "." else "0."
                }
            }

            else -> {
                if (justCalculated || expression == "0") {
                    expression = value
                    justCalculated = false
                } else {
                    expression += value
                }
            }
        }

        if (value != "=") {
            result = expression
        }
    }

    val rows = listOf(
        listOf("AC", "DEL", "÷", "×"),
        listOf("7", "8", "9", "-"),
        listOf("4", "5", "6", "+"),
        listOf("1", "2", "3", "="),
        listOf("0", "00", ".", "=")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BackgroundTop, BackgroundBottom)
                )
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Spacer(Modifier.height(28.dp))

                Text(
                    text = "MIKA",
                    color = Accent,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 6.sp
                )

                Text(
                    text = "Calculator",
                    color = White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Light
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Glass)
                    .border(
                        1.dp,
                        Color.White.copy(alpha = 0.18f),
                        RoundedCornerShape(28.dp)
                    )
                    .padding(22.dp),
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = expression,
                    color = White.copy(alpha = 0.65f),
                    fontSize = 23.sp,
                    textAlign = TextAlign.End,
                    maxLines = 2
                )

                Spacer(Modifier.height(18.dp))

                Text(
                    text = result,
                    color = White,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    maxLines = 1
                )
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows.forEachIndexed { rowIndex, row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        row.forEach { label ->
                            val isEqual = label == "="
                            val isOperator = label in listOf(
                                "+", "-", "×", "÷", "AC", "DEL"
                            )

                            CalculatorButton(
                                label = label,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp),
                                special = isOperator,
                                equal = isEqual,
                                onClick = { press(label) }
                            )
                        }
                    }
                }
            }

            Text(
                text = "MADE WITH MIKA  •  VERSION 1.0",
                color = White.copy(alpha = 0.35f),
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun CalculatorButton(
    label: String,
    modifier: Modifier = Modifier,
    special: Boolean = false,
    equal: Boolean = false,
    onClick: () -> Unit
) {
    val background = when {
        equal -> Brush.linearGradient(
            listOf(Color(0xFFB99CFF), Color(0xFF8061D9))
        )
        special -> Brush.linearGradient(
            listOf(
                Color(0xFF594D83),
                Color(0xFF383453)
            )
        )
        else -> Brush.linearGradient(
            listOf(
                Color(0x44FFFFFF),
                Color(0x18FFFFFF)
            )
        )
    }

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(background)
            .border(
                1.dp,
                Color.White.copy(alpha = 0.18f),
                CircleShape
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (equal) Color(0xFF17152F) else White,
            fontSize = if (label.length > 2) 17.sp else 23.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private class ExpressionParser(
    private val input: String
) {
    private var position = 0

    fun parse(): Double {
        val value = parseExpression()
        skipSpaces()

        require(position == input.length) {
            "Invalid expression"
        }

        return value
    }

    private fun parseExpression(): Double {
        var value = parseTerm()

        while (true) {
            skipSpaces()

            value = when {
                eat('+') -> value + parseTerm()
                eat('-') -> value - parseTerm()
                else -> return value
            }
        }
    }

    private fun parseTerm(): Double {
        var value = parseFactor()

        while (true) {
            skipSpaces()

            value = when {
                eat('*') -> value * parseFactor()
                eat('/') -> {
                    val divisor = parseFactor()
                    require(divisor != 0.0) {
                        "Division by zero"
                    }
                    value / divisor
                }
                else -> return value
            }
        }
    }

    private fun parseFactor(): Double {
        skipSpaces()

        if (eat('+')) return parseFactor()
        if (eat('-')) return -parseFactor()

        val start = position

        while (
            position < input.length &&
            (input[position].isDigit() || input[position] == '.')
        ) {
            position++
        }

        require(position > start) {
            "Number expected"
        }

        return input.substring(start, position).toDouble()
    }

    private fun eat(char: Char): Boolean {
        if (position < input.length && input[position] == char) {
            position++
            return true
        }
        return false
    }

    private fun skipSpaces() {
        while (
            position < input.length &&
            input[position].isWhitespace()
        ) {
            position++
        }
    }
}
