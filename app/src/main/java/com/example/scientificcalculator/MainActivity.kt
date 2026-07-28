package com.example.scientificcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

/**
 * Scientific Calculator
 *
 * Supports basic arithmetic (+, -, x, /), scientific functions
 * (sin, cos, tan, log, ln, sqrt, power, factorial) and shows
 * user-friendly error messages for invalid operations such as
 * division by zero, square root of a negative number, log of a
 * non-positive number, and factorial of a negative/non-integer value.
 */
class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView

    // Current number being typed / shown on the display
    private var displayText: String = "0"

    // First operand stored when an operator is pressed
    private var operand1: Double? = null

    // Pending binary operator ('+', '-', '×', '÷', '^')
    private var pendingOperator: Char? = null

    // True when the next digit press should start a new number
    private var newInputExpected: Boolean = true

    // Small text shown above the result (running expression)
    private var expressionText: String = ""

    // True after an error occurred, until the user clears or types a new digit
    private var errorState: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        setupNumberButtons()
        setupOperatorButtons()
        setupScientificButtons()
        setupControlButtons()

        updateDisplay()
    }

    // ---------------------------------------------------------------
    // Button wiring
    // ---------------------------------------------------------------

    private fun setupNumberButtons() {
        val numberIds = mapOf(
            R.id.btn0 to "0", R.id.btn1 to "1", R.id.btn2 to "2", R.id.btn3 to "3",
            R.id.btn4 to "4", R.id.btn5 to "5", R.id.btn6 to "6", R.id.btn7 to "7",
            R.id.btn8 to "8", R.id.btn9 to "9"
        )
        for ((id, digit) in numberIds) {
            findViewById<Button>(id).setOnClickListener { onDigit(digit) }
        }
        findViewById<Button>(R.id.btnDot).setOnClickListener { onDot() }
    }

    private fun setupOperatorButtons() {
        findViewById<Button>(R.id.btnAdd).setOnClickListener { onOperator('+') }
        findViewById<Button>(R.id.btnSubtract).setOnClickListener { onOperator('-') }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperator('×') }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperator('÷') }
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEquals() }
    }

    private fun setupScientificButtons() {
        findViewById<Button>(R.id.btnSin).setOnClickListener { onUnary("sin") }
        findViewById<Button>(R.id.btnCos).setOnClickListener { onUnary("cos") }
        findViewById<Button>(R.id.btnTan).setOnClickListener { onUnary("tan") }
        findViewById<Button>(R.id.btnLog).setOnClickListener { onUnary("log") }
        findViewById<Button>(R.id.btnLn).setOnClickListener { onUnary("ln") }
        findViewById<Button>(R.id.btnSqrt).setOnClickListener { onUnary("sqrt") }
        findViewById<Button>(R.id.btnFactorial).setOnClickListener { onUnary("fact") }
        findViewById<Button>(R.id.btnPow).setOnClickListener { onOperator('^') }
    }

    private fun setupControlButtons() {
        findViewById<Button>(R.id.btnAC).setOnClickListener { onClear() }
        findViewById<Button>(R.id.btnPlusMinus).setOnClickListener { onToggleSign() }
        findViewById<Button>(R.id.btnPercent).setOnClickListener { onPercent() }
    }

    // ---------------------------------------------------------------
    // Digit / decimal entry
    // ---------------------------------------------------------------

    private fun onDigit(digit: String) {
        if (errorState) onClear()

        if (newInputExpected || displayText == "0") {
            displayText = digit
            newInputExpected = false
        } else if (displayText.replace("-", "").length < 15) {
            displayText += digit
        }
        updateDisplay()
    }

    private fun onDot() {
        if (errorState) onClear()

        if (newInputExpected) {
            displayText = "0."
            newInputExpected = false
        } else if (!displayText.contains(".")) {
            displayText += "."
        }
        updateDisplay()
    }

    // ---------------------------------------------------------------
    // Binary operators (+, -, x, /, ^)
    // ---------------------------------------------------------------

    private fun onOperator(op: Char) {
        if (errorState) return

        if (operand1 != null && pendingOperator != null && !newInputExpected) {
            // Chain calculations, e.g. 5 + 3 + -> compute 5+3 first
            if (!calculate()) return
        } else {
            operand1 = currentDisplayValue()
        }

        pendingOperator = op
        expressionText = "${formatNumber(operand1 ?: 0.0)} $op"
        newInputExpected = true
        updateDisplay()
    }

    private fun onEquals() {
        if (errorState) return

        if (pendingOperator != null && operand1 != null) {
            val op2 = currentDisplayValue()
            val opSymbol = pendingOperator
            val op1Snapshot = operand1!!
            if (calculate()) {
                expressionText = "${formatNumber(op1Snapshot)} $opSymbol ${formatNumber(op2)} ="
            }
            pendingOperator = null
            newInputExpected = true
        }
        updateDisplay()
    }

    /** Performs the pending binary operation. Returns false and shows an error if it fails. */
    private fun calculate(): Boolean {
        val op2 = currentDisplayValue()
        val op1 = operand1 ?: 0.0

        val result: Double = try {
            when (pendingOperator) {
                '+' -> op1 + op2
                '-' -> op1 - op2
                '×' -> op1 * op2
                '÷' -> {
                    if (op2 == 0.0) throw ArithmeticException("Cannot divide by zero")
                    op1 / op2
                }
                '^' -> op1.pow(op2)
                else -> op2
            }
        } catch (e: ArithmeticException) {
            showError(e.message ?: "Error")
            return false
        }

        if (result.isNaN() || result.isInfinite()) {
            showError("Math error")
            return false
        }

        displayText = formatNumber(result)
        operand1 = result
        return true
    }

    // ---------------------------------------------------------------
    // Scientific (unary) functions
    // ---------------------------------------------------------------

    private fun onUnary(function: String) {
        if (errorState) onClear()

        val value = currentDisplayValue()

        val result: Double = try {
            when (function) {
                "sin" -> sin(Math.toRadians(value))
                "cos" -> cos(Math.toRadians(value))
                "tan" -> {
                    val cosVal = cos(Math.toRadians(value))
                    if (abs(cosVal) < 1e-10) throw ArithmeticException("Undefined for this angle")
                    tan(Math.toRadians(value))
                }
                "log" -> {
                    if (value <= 0) throw ArithmeticException("Log undefined for values \u2264 0")
                    log10(value)
                }
                "ln" -> {
                    if (value <= 0) throw ArithmeticException("Ln undefined for values \u2264 0")
                    ln(value)
                }
                "sqrt" -> {
                    if (value < 0) throw ArithmeticException("Cannot take sqrt of a negative number")
                    sqrt(value)
                }
                "fact" -> factorial(value)
                else -> value
            }
        } catch (e: ArithmeticException) {
            showError(e.message ?: "Error")
            return
        }

        if (result.isNaN() || result.isInfinite()) {
            showError("Math error")
            return
        }

        expressionText = "$function(${formatNumber(value)})"
        displayText = formatNumber(result)
        operand1 = result
        newInputExpected = true
        updateDisplay()
    }

    private fun factorial(value: Double): Double {
        if (value < 0 || value != floor(value)) {
            throw ArithmeticException("Factorial needs a non-negative integer")
        }
        if (value > 170) {
            throw ArithmeticException("Number too large")
        }
        var result = 1.0
        var i = 2
        val n = value.toInt()
        while (i <= n) {
            result *= i
            i++
        }
        return result
    }

    // ---------------------------------------------------------------
    // Control buttons: AC, +/-, %
    // ---------------------------------------------------------------

    private fun onClear() {
        displayText = "0"
        expressionText = ""
        operand1 = null
        pendingOperator = null
        newInputExpected = true
        errorState = false
        updateDisplay()
    }

    private fun onToggleSign() {
        if (errorState) return
        val value = currentDisplayValue()
        displayText = formatNumber(-value)
        updateDisplay()
    }

    private fun onPercent() {
        if (errorState) return
        val value = currentDisplayValue()
        displayText = formatNumber(value / 100.0)
        updateDisplay()
    }

    // ---------------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------------

    private fun currentDisplayValue(): Double = displayText.toDoubleOrNull() ?: 0.0

    /** Formats a double for display, trimming trailing zeros and avoiding scientific notation for common cases. */
    private fun formatNumber(value: Double): String {
        return if (value == value.toLong().toDouble() && abs(value) < 1e15) {
            value.toLong().toString()
        } else {
            var formatted = String.format("%.8f", value)
            formatted = formatted.trimEnd('0').trimEnd('.')
            formatted
        }
    }

    /** Shows a clear, user-friendly error message and resets the calculator's operation state. */
    private fun showError(message: String) {
        displayText = "Error"
        expressionText = message
        errorState = true
        operand1 = null
        pendingOperator = null
        newInputExpected = true
        updateDisplay()
    }

    private fun updateDisplay() {
        tvResult.text = displayText
        tvResult.setTextColor(
            if (errorState) getColor(R.color.error_text) else getColor(R.color.display_primary_text)
        )
        tvExpression.text = expressionText
    }
}
