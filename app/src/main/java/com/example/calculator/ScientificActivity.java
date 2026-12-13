
package com.example.calculator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

import java.math.BigDecimal;
import java.math.MathContext;

public class ScientificActivity extends AppCompatActivity {

    EditText display;
    TextView tvResult;
    GridLayout keypad;

    boolean justCalculated = false;
    double lastAnswer = 0;

    String[][] keys = {
            {"sin", "cos", "tan", "√"},
            {"x²", "log", "ln", "π"},
            {"(", ")", "^", "⌫"},
            {"7", "8", "9", "÷"},
            {"4", "5", "6", "×"},
            {"1", "2", "3", "−"},
            {"0", ".", "C", "+"},
            {"±", "e", "Ans", "="}
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_scientific);

        display = findViewById(R.id.scientificDisplay);
        tvResult = findViewById(R.id.tvResult);
        keypad = findViewById(R.id.scientificKeypad);

        // Créer tous les boutons
        for (String[] row : keys) {
            for (String key : row) {

                Button button = new Button(this);
                button.setText(key);
                button.setTextSize(18);
                button.setAllCaps(false);

                GridLayout.LayoutParams params =
                        new GridLayout.LayoutParams();

                params.width = 0;
                params.height = dp(58);

                params.columnSpec = GridLayout.spec(
                        GridLayout.UNDEFINED, 1f
                );

                params.setMargins(
                        dp(2), dp(2), dp(2), dp(2)
                );

                button.setLayoutParams(params);

                button.setOnClickListener(v -> onKeyPressed(key));

                keypad.addView(button);
            }
        }

        // Recalcul automatique pendant la saisie
        display.addTextChangedListener(new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start,
                    int count, int after) {
            }

            @Override
            public void onTextChanged(
                    CharSequence s, int start,
                    int before, int count) {

                updatePreview();
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    // Transformer dp en pixels
    private int dp(int value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    // Gérer les boutons
    private void onKeyPressed(String key) {

        switch (key) {

            case "C":
                display.setText("");
                tvResult.setText("");
                justCalculated = false;
                return;

            case "⌫":
                deleteLastCharacter();
                justCalculated = false;
                return;

            case "=":
                calculateFinal();
                return;

            case "±":
                changeSign();
                return;

            case "sin":
            case "cos":
            case "tan":
            case "log":
            case "ln":
                insertText(key + "(");
                return;

            case "√":
                insertText("sqrt(");
                return;

            case "x²":
                insertText("^2");
                return;

            case "−":
                insertText("-");
                return;

            default:
                insertText(key);
        }
    }

    // Ajouter du texte à la position du curseur
    private void insertText(String value) {

        String current = display.getText().toString();

        boolean isOperator = value.equals("+")
                || value.equals("-")
                || value.equals("×")
                || value.equals("÷")
                || value.equals("^");

        if (justCalculated && !isOperator) {
            display.setText("");
            justCalculated = false;
        }

        int position = Math.max(
                0, display.getSelectionStart()
        );

        Editable editable = display.getText();

        position = Math.min(position, editable.length());

        editable.insert(position, value);

        display.setSelection(position + value.length());
    }

    // Supprimer un caractère
    private void deleteLastCharacter() {

        Editable editable = display.getText();

        int position = display.getSelectionStart();

        if (position > 0 && position <= editable.length()) {
            editable.delete(position - 1, position);
        }
    }

    // Changer le signe de l'expression
    private void changeSign() {

        String text = display.getText().toString();

        if (text.isEmpty()) {
            insertText("-");
            return;
        }

        display.setText("-(" + text + ")");
        display.setSelection(display.length());
        justCalculated = false;
    }

    // Préparer l'expression pour exp4j
    private String prepareExpression(String input) {

        String expression = input.trim()
                .replace("×", "*")
                .replace("÷", "/")
                .replace("−", "-")
                .replace("²", "^2")
                .replace(",", ".");

        // Accepter aussi "sin 30"
        expression = expression.replaceAll(
                "(?i)\\b(sin|cos|tan|sqrt|log|ln)\\s+(-?\\d+(?:\\.\\d+)?)",
                "$1($2)"
        );

        // Fonctions trigonométriques en degrés
        expression = expression.replaceAll(
                "(?i)\\bsin\\s*\\(", "sind("
        );

        expression = expression.replaceAll(
                "(?i)\\bcos\\s*\\(", "cosd("
        );

        expression = expression.replaceAll(
                "(?i)\\btan\\s*\\(", "tand("
        );

        // log en base 10, ln en base e
        expression = expression.replaceAll(
                "(?i)\\blog\\s*\\(", "log10("
        );

        expression = expression.replaceAll(
                "(?i)\\bln\\s*\\(", "log("
        );

        // Réutiliser le dernier résultat
        expression = expression.replaceAll(
                "(?i)\\bAns\\b",
                "(" + Double.toString(lastAnswer) + ")"
        );

        // Fermer les parenthèses manquantes à la fin
        int balance = 0;

        for (char c : expression.toCharArray()) {
            if (c == '(') balance++;
            if (c == ')') balance--;

            if (balance < 0) {
                throw new IllegalArgumentException(
                        "Parenthèses incorrectes"
                );
            }
        }

        while (balance > 0) {
            expression += ")";
            balance--;
        }

        return expression;
    }

    // Calculer n'importe quelle expression supportée
    private double evaluate(String input) {

        String expressionText = prepareExpression(input);

        Function sinDegrees = new Function("sind", 1) {
            @Override
            public double apply(double... args) {
                return Math.sin(Math.toRadians(args[0]));
            }
        };

        Function cosDegrees = new Function("cosd", 1) {
            @Override
            public double apply(double... args) {
                return Math.cos(Math.toRadians(args[0]));
            }
        };

        Function tanDegrees = new Function("tand", 1) {
            @Override
            public double apply(double... args) {

                double angle = Math.toRadians(args[0]);

                if (Math.abs(Math.cos(angle)) < 1e-12) {
                    return Double.NaN;
                }

                return Math.tan(angle);
            }
        };

        Expression expression =
                new ExpressionBuilder(expressionText)
                        .functions(
                                sinDegrees,
                                cosDegrees,
                                tanDegrees
                        )
                        .build();

        double answer = expression.evaluate();

        if (!Double.isFinite(answer)) {
            throw new ArithmeticException(
                    "Résultat non défini"
            );
        }

        return answer;
    }

    // Éviter les résultats comme 0.50000000000001
    private String formatResult(double value) {

        if (Math.abs(value) < 1e-12) {
            return "0";
        }

        return BigDecimal.valueOf(value)
                .round(new MathContext(12))
                .stripTrailingZeros()
                .toPlainString();
    }

    // Aperçu du résultat pendant la saisie
    private void updatePreview() {

        String text = display.getText().toString();

        if (text.trim().isEmpty()) {
            tvResult.setText("");
            return;
        }

        try {
            double result = evaluate(text);
            tvResult.setText(formatResult(result));

        } catch (RuntimeException e) {
            // Expression encore incomplète
            tvResult.setText("");
        }
    }

    // Bouton égal
    private void calculateFinal() {

        String text = display.getText().toString();

        if (text.trim().isEmpty()) return;

        try {
            double answer = evaluate(text);

            lastAnswer = answer;

            String formatted = formatResult(answer);

            display.setText(formatted);
            display.setSelection(display.length());

            tvResult.setText(formatted);
            justCalculated = true;

        } catch (RuntimeException e) {

            Toast.makeText(
                    this,
                    "Expression invalide",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }
}

