package com.example.simplecalculator

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView

    // Variables to store calculation state
    private var operand1: Double = 0.0
    private var operand2: Double = 0.0
    private var operator: String = ""
    private var isNewOperation: Boolean = true

    // For formatting results nicely
    private val decimalFormat = DecimalFormat("#.########")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)

        // Set up all button click listeners
        setupNumberButtons()
        setupOperatorButtons()
        setupSpecialButtons()
    }

    private fun setupNumberButtons() {
        // Array of number button IDs
        val numberButtonIds = listOf(
            R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
            R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
            R.id.btn_dot
        )

        // Set click listener for each number button
        for (buttonId in numberButtonIds) {
            findViewById<Button>(buttonId).setOnClickListener {
                onNumberClick(it as Button)
            }
        }
    }

    private fun setupOperatorButtons() {
        // Array of operator button IDs
        val operatorButtonIds = listOf(
            R.id.btn_plus, R.id.btn_minus, R.id.btn_multiply, R.id.btn_divide
        )

        // Set click listener for each operator button
        for (buttonId in operatorButtonIds) {
            findViewById<Button>(buttonId).setOnClickListener {
                onOperatorClick(it as Button)
            }
        }
    }

    private fun setupSpecialButtons() {
        // Equals button
        findViewById<Button>(R.id.btn_equals).setOnClickListener {
            calculateResult()
        }

        // Clear button
        findViewById<Button>(R.id.btn_clear).setOnClickListener {
            clearCalculator()
        }
    }

    private fun onNumberClick(button: Button) {
        try {
            val number = button.text.toString()
            val currentText = tvResult.text.toString()

            when {
                // Handle decimal point
                number == "." -> {
                    if (isNewOperation) {
                        tvResult.text = "0."
                        isNewOperation = false
                    } else if (!currentText.contains(".")) {
                        tvResult.text = currentText + "."
                    }
                }
                // Handle numbers
                else -> {
                    if (isNewOperation || currentText == "0") {
                        tvResult.text = number
                        isNewOperation = false
                    } else {
                        // Prevent too many digits
                        if (currentText.length < 15) {
                            tvResult.text = currentText + number
                        } else {
                            Toast.makeText(this, "Maximum digits reached", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        } catch (e: Exception) {
            // Handle any unexpected errors
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            clearCalculator()
        }
    }

    private fun onOperatorClick(button: Button) {
        try {
            val currentText = tvResult.text.toString()

            // Don't set operator if we just calculated or if screen is empty
            if (currentText.isEmpty() || currentText == "Error") {
                return
            }

            // Store first operand and operator
            operand1 = currentText.toDouble()
            operator = button.text.toString()
            isNewOperation = true

        } catch (e: NumberFormatException) {
            // Handle case where text can't be converted to number
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show()
            clearCalculator()
        } catch (e: Exception) {
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun calculateResult() {
        try {
            val currentText = tvResult.text.toString()

            // Check if we have both operands and operator
            if (operator.isEmpty() || isNewOperation) {
                return
            }

            // Get second operand
            operand2 = currentText.toDouble()

            // Perform calculation with exception handling
            val result = when (operator) {
                "+" -> operand1 + operand2
                "-" -> operand1 - operand2
                "×" -> operand1 * operand2
                "/" -> {
                    // Handle division by zero
                    if (operand2 == 0.0) {
                        throw ArithmeticException("Cannot divide by zero")
                    }
                    operand1 / operand2
                }
                else -> 0.0
            }

            // Format and display result
            displayResult(result)

            // Setup for next operation
            operand1 = result
            isNewOperation = true
            operator = ""

        } catch (e: ArithmeticException) {
            // Handle division by zero specifically
            tvResult.text = "Error"
            Toast.makeText(this, e.message, Toast.LENGTH_LONG).show()
            clearCalculator()
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Invalid number format", Toast.LENGTH_SHORT).show()
            clearCalculator()
        } catch (e: Exception) {
            Toast.makeText(this, "Calculation error: ${e.message}", Toast.LENGTH_SHORT).show()
            clearCalculator()
        }
    }

    private fun displayResult(result: Double) {
        try {
            // Check for special cases
            when {
                result.isInfinite() || result.isNaN() -> {
                    tvResult.text = "Error"
                    Toast.makeText(this, "Invalid result", Toast.LENGTH_SHORT).show()
                }
                result == result.toLong().toDouble() -> {
                    // Display as integer if it's a whole number
                    tvResult.text = result.toLong().toString()
                }
                else -> {
                    // Format decimal numbers to avoid scientific notation
                    tvResult.text = decimalFormat.format(result)
                }
            }
        } catch (e: Exception) {
            tvResult.text = "Error"
        }
    }

    private fun clearCalculator() {
        tvResult.text = "0"
        operand1 = 0.0
        operand2 = 0.0
        operator = ""
        isNewOperation = true
    }
}
