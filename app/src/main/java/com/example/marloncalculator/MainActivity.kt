package com.example.marloncalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.marloncalculator.ui.theme.CalcNumberGray
import com.example.marloncalculator.ui.theme.CalcOrange
import com.example.marloncalculator.ui.theme.CalcSpecialGray
import com.example.marloncalculator.ui.theme.CalcEqualsBlue
import com.example.marloncalculator.ui.theme.LightGray
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.marloncalculator.ui.theme.MarlonCalculatorTheme
import java.text.DecimalFormat
import java.math.RoundingMode

const val MAX_INPUT_LENGTH = 15

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarlonCalculatorTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    CalculatorScreen(
                        modifier = Modifier
                            .padding(innerPadding)
                            .fillMaxSize()
                    )
                }
            }
        }
    }
}

fun formatDisplayString(input: String): String {
    // This function can be expanded to format the expression string if needed
    // For now, it just returns the input, but could handle operator spacing, etc.
    return input
}

fun formatCalculationResult(number: Double): String {
    if (number.isNaN() || number.isInfinite()) {
        return "Error"
    }
    val df = if (number % 1.0 == 0.0) {
        DecimalFormat("0")
    } else {
        DecimalFormat("0.########")
    }
    df.roundingMode = RoundingMode.HALF_UP
    var formattedResult = df.format(number)
    if (formattedResult.length > MAX_INPUT_LENGTH && !formattedResult.contains("E")) {
        val scientificDf = DecimalFormat("0.######E0")
        scientificDf.roundingMode = RoundingMode.HALF_UP
        formattedResult = scientificDf.format(number)
    }
    return formattedResult
}

fun performCalculation(num1Str: String?, opStr: String?, num2Str: String): Double {
    val num1 = num1Str?.toDoubleOrNull()
    val num2 = num2Str.toDoubleOrNull()

    if (num1 == null || num2 == null || opStr == null) return Double.NaN

    return when (opStr) {
        "+" -> num1 + num2
        "-" -> num1 - num2
        "*" -> num1 * num2
        "/" -> if (num2 == 0.0) Double.NaN else num1 / num2 // Handle div by zero by returning NaN
        else -> Double.NaN
    }
}

@Composable
fun CalculatorScreen(modifier: Modifier = Modifier) {
    var currentInput by remember { mutableStateOf("0") }
    var expressionDisplay by remember { mutableStateOf("0") }
    var previewResultDisplay by remember { mutableStateOf("" ) }
    var firstOperand by remember { mutableStateOf<String?>(null) }
    var operation by remember { mutableStateOf<String?>(null) }
    var isSecondOperand by remember { mutableStateOf(false) }

    val numberButtonColors = ButtonDefaults.buttonColors(containerColor = CalcNumberGray, contentColor = LightGray)
    val operationButtonColors = ButtonDefaults.buttonColors(containerColor = CalcOrange, contentColor = LightGray)
    val specialButtonColors = ButtonDefaults.buttonColors(containerColor = CalcSpecialGray, contentColor = LightGray)
    val equalsButtonColors = ButtonDefaults.buttonColors(containerColor = CalcEqualsBlue, contentColor = LightGray)

    fun updatePreview() {
        if (firstOperand != null && operation != null && currentInput.isNotEmpty() && currentInput != "-" && isSecondOperand) {
            val result = performCalculation(firstOperand, operation, currentInput)
            previewResultDisplay = if (result.isNaN() && operation == "/" && currentInput.toDoubleOrNull() == 0.0) {
                "Cannot divide by zero"
            } else if (result.isNaN()) {
                ""
            } else {
                formatCalculationResult(result)
            }
        } else {
            previewResultDisplay = ""
        }
    }

    fun onNumberClick(input: String) {
        if (currentInput == "Error" || currentInput == "Div by zero") {
            currentInput = if (input == ".") "0." else input
        } else {
            val tempInput = if ((currentInput == "0" && input != ".") || !isSecondOperand && firstOperand == currentInput) {
                // If currentInput is "0" (and not adding a decimal) OR
                // if we are not in second operand mode and firstOperand was just set from currentInput (e.g. after an equals)
                // then start a new input.
                if (!isSecondOperand && firstOperand == currentInput && operation == null) { // After equals, new number starts new expression
                    firstOperand = null
                }
                input
            } else {
                currentInput + input
            }
            if ((if (tempInput.startsWith("-")) tempInput.length -1 else tempInput.length) <= MAX_INPUT_LENGTH) {
                currentInput = tempInput
            }
        }

        if (isSecondOperand) {
            expressionDisplay = formatDisplayString("${firstOperand ?: ""} ${operation ?: ""} $currentInput")
        } else {
            expressionDisplay = formatDisplayString(currentInput)
            firstOperand = null // Clear first operand if new number is typed before an operator
            operation = null
        }
        updatePreview()
    }

    fun onOperationClick(op: String) {
        if (currentInput == "Error" || currentInput == "Div by zero") return

        if (isSecondOperand && firstOperand != null && operation != null && currentInput.isNotEmpty() && currentInput != "0" && currentInput != "-") {
            // Chain operation: Calculate intermediate result
            val result = performCalculation(firstOperand, operation, currentInput)
            if (result.isNaN() && operation == "/" && currentInput.toDoubleOrNull() == 0.0) {
                expressionDisplay = "Div by zero"
                currentInput = "Div by zero"
                firstOperand = null; operation = null; isSecondOperand = false; previewResultDisplay = ""
                return
            } else if (result.isNaN()) {
                 expressionDisplay = "Error"
                 currentInput = "Error"
                 firstOperand = null; operation = null; isSecondOperand = false; previewResultDisplay = ""
                 return
            }
            firstOperand = formatCalculationResult(result)
            operation = op
            expressionDisplay = formatDisplayString("$firstOperand $operation")
            currentInput = "0"
            // isSecondOperand remains true
            previewResultDisplay = ""
        } else {
            // First operation or changing operation
            if (currentInput == "-") return // Don't set "-" as first operand
            firstOperand = currentInput
            operation = op
            expressionDisplay = formatDisplayString("${firstOperand ?: ""} $operation")
            currentInput = "0" // Prepare for second operand
            isSecondOperand = true
            previewResultDisplay = ""
        }
    }

    fun onEqualsClick() {
        if (firstOperand != null && operation != null && currentInput.isNotEmpty() && currentInput != "-") {
            val result = performCalculation(firstOperand, operation, currentInput)
            if (result.isNaN() && operation == "/" && currentInput.toDoubleOrNull() == 0.0) {
                expressionDisplay = "Div by zero"
                currentInput = "Div by zero"
            } else if (result.isNaN()) {
                expressionDisplay = "Error"
                currentInput = "Error"
            } else {
                val resultString = formatCalculationResult(result)
                expressionDisplay = resultString
                currentInput = resultString
            }
            firstOperand = currentInput // So result can be used as first operand in next calculation
            operation = null
            isSecondOperand = false
            previewResultDisplay = ""
        } else if (operation == null) { // Only a number was entered
            expressionDisplay = currentInput
            // firstOperand remains null or as currentInput
        }
        // if not enough info, do nothing, keep current display
    }

    fun onClearClick() {
        currentInput = "0"
        expressionDisplay = "0"
        previewResultDisplay = ""
        firstOperand = null
        operation = null
        isSecondOperand = false
    }

    fun onBackspaceClick() {
        if (currentInput == "Error" || currentInput == "Div by zero") {
            onClearClick()
            return
        }
        if (currentInput.isNotEmpty()) {
            currentInput = if (currentInput.length > 1) currentInput.dropLast(1) else "0"
            if (currentInput == "-" && firstOperand != null && operation != null) { // was deleting a number after minus sign
                // don't leave expression like "5 * -"
            } else if (currentInput == "0" && !isSecondOperand) {
                 expressionDisplay = "0"
                 firstOperand = null
                 operation = null
            } else {
                 if (isSecondOperand) {
                    expressionDisplay = formatDisplayString("${firstOperand ?: ""} ${operation ?: ""} $currentInput")
                } else {
                    expressionDisplay = formatDisplayString(currentInput)
                }
            }
        } else { // currentInput is empty, this case should ideally not happen with current logic
            if (isSecondOperand && operation != null) { // backspaced second operand completely
                 expressionDisplay = formatDisplayString("${firstOperand ?: ""} $operation")
                 currentInput = "0" // to avoid empty currentInput
            } else { // backspaced first operand completely
                 onClearClick()
            }
        }
       updatePreview()
    }

    fun onToggleSignClick() {
        if (currentInput == "Error" || currentInput == "Div by zero") return
        if (currentInput.isNotEmpty() && currentInput != "0") {
            currentInput = if (currentInput.startsWith("-")) {
                currentInput.substring(1)
            } else {
                if ((currentInput.length) < MAX_INPUT_LENGTH) "-$currentInput" else currentInput
            }
            if (isSecondOperand) {
                expressionDisplay = formatDisplayString("${firstOperand ?: ""} ${operation ?: ""} $currentInput")
            } else {
                expressionDisplay = formatDisplayString(currentInput)
                // If only the sign of the first operand is toggled, it shouldn't clear the operation
            }
            updatePreview()
        }
    }

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column (
            modifier = Modifier.fillMaxWidth().weight(0.3f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ){
            Text(
                text = expressionDisplay,
                modifier = Modifier.wrapContentHeight(Alignment.Bottom).padding(bottom = 4.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                fontSize = 36.sp,
                maxLines = 2 // Allow expression to wrap slightly if very long
            )
            Text(
                text = previewResultDisplay,
                modifier = Modifier.wrapContentHeight(Alignment.Bottom),
                textAlign = androidx.compose.ui.text.style.TextAlign.End,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }

        Column(
            modifier = Modifier.weight(0.7f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick={onClearClick()}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=specialButtonColors) {Text("C")}
                Button(onClick={onToggleSignClick()}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=specialButtonColors) {Text("+/-")}
                Button(onClick={onBackspaceClick()}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=specialButtonColors) {Text("DEL")}
                Button(onClick={onOperationClick("/")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=operationButtonColors) {Text("/")}
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp) // Corrected typo here
            ) {
                Button(onClick={onNumberClick("7")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("7")}
                Button(onClick={onNumberClick("8")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("8")}
                Button(onClick={onNumberClick("9")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("9")}
                Button(onClick={onOperationClick("*")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=operationButtonColors) {Text("*")}
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick={onNumberClick("4")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("4")}
                Button(onClick={onNumberClick("5")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("5")}
                Button(onClick={onNumberClick("6")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("6")}
                Button(onClick={onOperationClick("-")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=operationButtonColors) {Text("-")}
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick={onNumberClick("1")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("1")}
                Button(onClick={onNumberClick("2")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("2")}
                Button(onClick={onNumberClick("3")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text("3")}
                Button(onClick={onOperationClick("+")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=operationButtonColors) {Text("+")}
            }
            Row(
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(onClick={onNumberClick("0")}, modifier=Modifier.weight(2f).fillMaxHeight(), colors=numberButtonColors) {Text("0")}
                Button(onClick={onNumberClick(".")}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=numberButtonColors) {Text(".")}
                Button(onClick={onEqualsClick()}, modifier=Modifier.weight(1f).fillMaxHeight(), colors=equalsButtonColors) {Text("=")}
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CalculatorScreenPreview() {
    MarlonCalculatorTheme {
        CalculatorScreen(modifier = Modifier.fillMaxSize())
    }
}
