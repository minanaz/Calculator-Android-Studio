/*
 * Course: Introduction to Mobile Systems L1
 * Lab: 3
 * Student name: Amina Nazarova
 * Student ID: 54831
 */
package com.example.calculatorandroidstudio;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private TextView tvDisplay;
    private double previousResult = 0;
    private String currentInput   = "";
    private String currentOperator = "";
    private boolean justPressedEquals = false;
    private boolean isError = false;

    private final ArrayList<String> history = new ArrayList<>();
    private String displayMode = "DEC";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvDisplay = findViewById(R.id.tvDisplay);

        // digit buttons
        int[] digitIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3,
                R.id.btn4, R.id.btn5, R.id.btn6, R.id.btn7,
                R.id.btn8, R.id.btn9
        };
        for (int id : digitIds) {
            findViewById(id).setOnClickListener(
                    v -> onDigit(((Button) v).getText().toString()));
        }

        findViewById(R.id.btnDot).setOnClickListener(v -> onDot());

        findViewById(R.id.btnAdd).setOnClickListener(v      -> onOperator("+"));
        findViewById(R.id.btnSubtract).setOnClickListener(v -> onOperator("-"));
        findViewById(R.id.btnMultiply).setOnClickListener(v -> onOperator("*"));
        findViewById(R.id.btnDivide).setOnClickListener(v   -> onOperator("/"));
        findViewById(R.id.btnPower).setOnClickListener(v    -> onOperator("^"));

        findViewById(R.id.btnEquals).setOnClickListener(v -> onEquals());
        findViewById(R.id.btnClear).setOnClickListener(v  -> onClear());

        findViewById(R.id.btnBin).setOnClickListener(v     -> onBaseConvert("BIN"));
        findViewById(R.id.btnOct).setOnClickListener(v     -> onBaseConvert("OCT"));
        findViewById(R.id.btnHex).setOnClickListener(v     -> onBaseConvert("HEX"));
        findViewById(R.id.btnHistory).setOnClickListener(v -> openHistory());
    }

    private void onDigit(String digit) {
        if (isError) return;
        if (justPressedEquals) {
            previousResult    = 0;
            currentOperator   = "";
            justPressedEquals = false;
        }
        displayMode   = "DEC";
        currentInput += digit;
        tvDisplay.setText(currentInput);
    }
    private void onDot() {
        if (isError) return;
        if (currentInput.contains(".")) return;
        if (currentInput.isEmpty()) currentInput = "0";
        displayMode   = "DEC";
        currentInput += ".";
        tvDisplay.setText(currentInput);
    }
    private void onOperator(String op) {
        if (isError) return;
        if (justPressedEquals) {
            justPressedEquals = false;
            displayMode       = "DEC";
            currentOperator   = op;
            return;
        }
        if (currentInput.isEmpty() && currentOperator.isEmpty()) return;
        if (!currentInput.isEmpty() && !currentOperator.isEmpty()) {
            double result = calculate(previousResult, currentOperator,
                    Double.parseDouble(currentInput));
            if (Double.isNaN(result)) { showError(); return; }
            previousResult = result;
            displayMode    = "DEC";
            tvDisplay.setText(formatResult(previousResult));
            currentInput   = "";
        } else if (!currentInput.isEmpty()) {
            previousResult = Double.parseDouble(currentInput);
            currentInput   = "";
        }
        currentOperator = op;
    }

    private void onEquals() {
        if (isError) return;
        if (currentInput.isEmpty()) return;

        double operand = Double.parseDouble(currentInput);
        double result  = calculate(previousResult, currentOperator, operand);
        if (Double.isNaN(result)) { showError(); return; }

        String entry = formatResult(previousResult)
                + " " + currentOperator
                + " " + formatResult(operand)
                + " = " + formatResult(result);
        history.add(entry);

        previousResult    = result;
        currentInput      = "";
        currentOperator   = "";
        justPressedEquals = true;
        displayMode       = "DEC";
        tvDisplay.setText(formatResult(previousResult));
    }

    private void onClear() {
        previousResult    = 0;
        currentInput      = "";
        currentOperator   = "";
        justPressedEquals = false;
        isError           = false;
        displayMode       = "DEC";
        tvDisplay.setText("0");
    }

    private void onBaseConvert(String mode) {
        if (isError) return;

        double value = currentInput.isEmpty()
                ? previousResult
                : Double.parseDouble(currentInput);

        if (value != Math.floor(value) || Double.isInfinite(value)) {
            Toast.makeText(this,
                    "Decimal truncated to integer for base conversion.",
                    Toast.LENGTH_SHORT).show();
            value = (long) value;
        }

        long intValue = (long) value;

        // pressing same button again goes back to decimal
        if (displayMode.equals(mode)) {
            displayMode = "DEC";
            tvDisplay.setText(formatResult(value));
            return;
        }

        displayMode = mode;
        switch (mode) {
            case "BIN":
                tvDisplay.setText("BIN: " + Long.toBinaryString(intValue));
                break;
            case "OCT":
                tvDisplay.setText("OCT: " + Long.toOctalString(intValue));
                break;
            case "HEX":
                tvDisplay.setText("HEX: " + Long.toHexString(intValue).toUpperCase());
                break;
        }
    }

    private void openHistory() {
        Intent intent = new Intent(this, HistoryActivity.class);
        intent.putStringArrayListExtra("HISTORY", history);
        startActivity(intent);
    }

    private double calculate(double a, String op, double b) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/": return b == 0 ? Double.NaN : a / b;
            case "^": return Math.pow(a, b);
            default:  return b;
        }
    }

    private String formatResult(double value) {
        if (value == Math.floor(value) && !Double.isInfinite(value)) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }

    private void showError() {
        isError = true;
        tvDisplay.setText("Error");
    }
}