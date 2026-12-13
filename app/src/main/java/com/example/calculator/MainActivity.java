
package com.example.calculator;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText editTextN1;

    Button btn_0, btn_1, btn_2, btn_3, btn_4;
    Button btn_5, btn_6, btn_7, btn_8, btn_9;

    Button btn_add, btn_sub, btn_mult, btn_div;
    Button btn_dot, btn_equal, btn_bs, btn_ce, btn_c, btn_pm;

    double numEnter1 = 0;
    double numEnter2 = 0;
    double result = 0;

    String operator = "";

    boolean startNewNumber = false;
    boolean isOperatorClicked = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Relier XML avec Java
        editTextN1 = findViewById(R.id.number1);

        btn_0 = findViewById(R.id.btn0);
        btn_1 = findViewById(R.id.btn1);
        btn_2 = findViewById(R.id.btn2);
        btn_3 = findViewById(R.id.btn3);
        btn_4 = findViewById(R.id.btn4);
        btn_5 = findViewById(R.id.btn5);
        btn_6 = findViewById(R.id.btn6);
        btn_7 = findViewById(R.id.btn7);
        btn_8 = findViewById(R.id.btn8);
        btn_9 = findViewById(R.id.btn9);

        btn_add = findViewById(R.id.btnAdd);
        btn_sub = findViewById(R.id.btnSub);
        btn_mult = findViewById(R.id.btnMult);
        btn_div = findViewById(R.id.btnDiv);

        btn_dot = findViewById(R.id.btnDot);
        btn_equal = findViewById(R.id.btnEqual);
        btn_bs = findViewById(R.id.btnBS);
        btn_ce = findViewById(R.id.btnCE);
        btn_c = findViewById(R.id.btnC);
        btn_pm = findViewById(R.id.btnPM);

        // Listener commun des chiffres
        View.OnClickListener numberListener = v -> {

            Button button = (Button) v;
            String number = button.getText().toString();

            String currentText =
                    editTextN1.getText().toString();

            if (startNewNumber || currentText.equals("Error")) {
                editTextN1.setText("");
                startNewNumber = false;
            }

            editTextN1.append(number);
        };

        btn_0.setOnClickListener(numberListener);
        btn_1.setOnClickListener(numberListener);
        btn_2.setOnClickListener(numberListener);
        btn_3.setOnClickListener(numberListener);
        btn_4.setOnClickListener(numberListener);
        btn_5.setOnClickListener(numberListener);
        btn_6.setOnClickListener(numberListener);
        btn_7.setOnClickListener(numberListener);
        btn_8.setOnClickListener(numberListener);
        btn_9.setOnClickListener(numberListener);

        // Point décimal
        btn_dot.setOnClickListener(v -> {

            String text = editTextN1.getText().toString();

            if (startNewNumber || text.equals("Error")) {
                editTextN1.setText("0");
                startNewNumber = false;
                text = "0";
            }

            if (!text.contains(".")) {
                if (text.isEmpty()) {
                    editTextN1.append("0.");
                } else if (text.equals("-")) {
                    editTextN1.append("0.");
                } else {
                    editTextN1.append(".");
                }
            }
        });

        // Backspace
        btn_bs.setOnClickListener(v -> {

            String text = editTextN1.getText().toString();

            if (startNewNumber || text.equals("Error")) {
                editTextN1.setText("");
                startNewNumber = false;
                return;
            }

            if (!text.isEmpty()) {
                text = text.substring(0, text.length() - 1);
                editTextN1.setText(text);
                editTextN1.setSelection(text.length());
            }
        });

        // CE : effacer l'entrée actuelle
        btn_ce.setOnClickListener(v -> {
            editTextN1.setText("");
            startNewNumber = false;
        });

        // C : remettre toute la calculatrice à zéro
        btn_c.setOnClickListener(v -> {

            editTextN1.setText("");

            numEnter1 = 0;
            numEnter2 = 0;
            result = 0;

            operator = "";
            startNewNumber = false;
            isOperatorClicked = false;
        });

        // Changer le signe
        btn_pm.setOnClickListener(v -> {

            String text = editTextN1.getText().toString();

            if (!isValidNumber(text)) {
                return;
            }

            if (text.startsWith("-")) {
                editTextN1.setText(text.substring(1));
            } else {
                editTextN1.setText("-" + text);
            }
        });

        // Les opérations
        btn_add.setOnClickListener(v -> setOperator("+"));
        btn_sub.setOnClickListener(v -> setOperator("-"));
        btn_mult.setOnClickListener(v -> setOperator("*"));
        btn_div.setOnClickListener(v -> setOperator("/"));

        // Bouton =
        btn_equal.setOnClickListener(v -> {

            String text = editTextN1.getText().toString();

            if (!isOperatorClicked ||
                    startNewNumber ||
                    !isValidNumber(text)) {
                return;
            }

            numEnter2 = Double.parseDouble(text);

            if (calculatePending()) {
                editTextN1.setText(String.valueOf(result));

                numEnter1 = result;
                operator = "";
                isOperatorClicked = false;
                startNewNumber = true;
            }
        });
    }

    // Vérifier si le texte est un nombre valide
    private boolean isValidNumber(String text) {

        if (text.isEmpty() ||
                text.equals("-") ||
                text.equals(".") ||
                text.equals("-.")) {
            return false;
        }

        try {
            double value = Double.parseDouble(text);
            return Double.isFinite(value);
        } catch (NumberFormatException e) {
            return false;
        }
    }

    // Effectuer l'opération en attente
    private boolean calculatePending() {

        switch (operator) {

            case "+":
                result = numEnter1 + numEnter2;
                break;

            case "-":
                result = numEnter1 - numEnter2;
                break;

            case "*":
                result = numEnter1 * numEnter2;
                break;

            case "/":
                if (numEnter2 == 0) {
                    showError();
                    return false;
                }

                result = numEnter1 / numEnter2;
                break;

            default:
                return false;
        }

        if (!Double.isFinite(result)) {
            showError();
            return false;
        }

        return true;
    }

    // Afficher une erreur et réinitialiser le calcul
    private void showError() {

        editTextN1.setText("Error");

        numEnter1 = 0;
        numEnter2 = 0;
        result = 0;

        operator = "";
        isOperatorClicked = false;
        startNewNumber = true;
    }

    // Sauvegarder et enchaîner les opérations
    private void setOperator(String op) {

        String text = editTextN1.getText().toString();

        if (!isValidNumber(text)) {
            return;
        }

        // Si un opérateur a déjà été choisi
        if (isOperatorClicked) {

            // Si on vient de cliquer sur un opérateur,
            // on remplace simplement l'opérateur
            if (startNewNumber) {
                operator = op;
                return;
            }

            numEnter2 = Double.parseDouble(text);
            if (!calculatePending()) {
                return;
            }
            numEnter1 = result;
            editTextN1.setText(String.valueOf(result));
        } else {

            // Première opération
            numEnter1 = Double.parseDouble(text);
        }


        operator = op;

        isOperatorClicked = true;
        startNewNumber = true;

    }
}
