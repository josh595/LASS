package controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.application.Platform;
import operation.MatrixOperations;

public class matrix {
    @FXML private TextArea inputDisplay;
    private static boolean showingResult;
    private static boolean showingError;
    private static String savedText = "";
    private static class Value {
        final double scalar;
        final double[][] matrix;
        Value(double scalar) {
            this.scalar = scalar;
            this.matrix = null;
        }
        Value(double[][] matrix) {
            this.scalar = 0;
            this.matrix = matrix;
        }

        boolean isMatrix() {
            return matrix != null;
        }
    }

    @FXML private void initialize() {
        inputDisplay.setEditable(!showingError);
        inputDisplay.setText(savedText);
        inputDisplay.positionCaret(inputDisplay.getLength());
        inputDisplay.textProperty().addListener(
                (observable, oldText, newText) -> savedText = newText
        );
        inputDisplay.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        inputDisplay.addEventFilter(KeyEvent.KEY_TYPED, this::keyTyped);

        Platform.runLater(() -> {
            inputDisplay.requestFocus();
            inputDisplay.positionCaret(inputDisplay.getLength());
            inputDisplay.getScene().getRoot().lookupAll(".button").forEach(node -> node.setFocusTraversable(false));
            inputDisplay.getScene().addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if(!inputDisplay.isFocused()){
                    inputDisplay.requestFocus();
                    inputDisplay.positionCaret(inputDisplay.getLength());
                }
            });
        });
    }

    private void keyPressed(KeyEvent event) {
        if (showingError) {
            KeyCode code = event.getCode();
            if (code == KeyCode.BACK_SPACE || code == KeyCode.DELETE) {
                clearInput(null);
            }
            // allow copying the message, block everything else
            if (!(event.isShortcutDown() && code == KeyCode.C)) {
                event.consume();
            }
            return;
        }
        if (event.getCode() == KeyCode.ENTER) {
            event.consume();
            calculate(null);
        } else if (showingResult && event.isShortcutDown()
                && event.getCode() == KeyCode.V) {
            startNewProblemIfNeeded();
        }
    }

    private void keyTyped(KeyEvent event) {
        if (showingError) {
            event.consume();
            return;
        }
        String typed = event.getCharacter();
        if (typed.isEmpty() || Character.isISOControl(typed.charAt(0))) {
            if (typed.equals("\r") || typed.equals("\n")) {
                event.consume();
            }
            return;
        }

        char c = typed.charAt(0);
        if(Character.isLetter(c) && "xXT".indexOf(c) < 0){
            event.consume();
            return;
        }

        if (showingResult) {
            if ("+-xX*/×T".indexOf(typed.charAt(0)) < 0) {
                inputDisplay.clear();
            }
            showingResult = false;
        }
    }

    private void startNewProblemIfNeeded() {
        if (showingResult) {
            inputDisplay.clear();
            showingResult = false;
        }
    }

    private void append(String text) {
        inputDisplay.appendText(text);
        inputDisplay.positionCaret(inputDisplay.getLength());
    }

    @FXML private void numberInput(ActionEvent event) {
        if (showingError) return;
        startNewProblemIfNeeded();
        append(((Button) event.getSource()).getText());
    }

    @FXML private void symbolInput(ActionEvent event) {
        if (showingError) return;
        startNewProblemIfNeeded();
        append(((Button) event.getSource()).getText());
    }

    @FXML private void operatorInput(ActionEvent event) {
        if (showingError) return;
        showingResult = false;
        String operator = ((Button) event.getSource()).getText();
        boolean isSign = operator.equals("-") || operator.equals("+");
        if (isSign && !endsWithOperand(inputDisplay.getText())) {
            append(operator);
        } else {
            append(" " + operator + " ");
        }
    }

    private boolean endsWithOperand(String text) {
        text = text.trim();
        if (text.isEmpty()) {
            return false;
        }
        char last = text.charAt(text.length() - 1);
        return Character.isDigit(last) || last == '.' || last == '}' || last == 'T';
    }

    @FXML private void transposeInput(ActionEvent event) {
        if (showingError) return;
        showingResult = false;
        append("T");
    }

    @FXML private void clearInput(ActionEvent event) {
        inputDisplay.setEditable(true);
        inputDisplay.clear();
        showingResult = false;
        showingError = false;
    }

    @FXML private void deleteInput(ActionEvent event) {
        if(showingError){
            clearInput(null);
            return;
        }
        showingResult = false;
        String current = inputDisplay.getText();
        if (current.isEmpty()) {
            return;
        }
        int remove = current.matches("(?s).* [-+x×*/] $") ? 3 : 1;
        inputDisplay.deleteText(current.length() - remove, current.length());
    }

    @FXML private void calculate(ActionEvent event) {
        if (showingError) return;
        try {
            String expression = inputDisplay.getText().trim();
            if (expression.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter a matrix expression."
                );
            }
            if (expression.matches("(?s)\\{[^{}]*\\}\\s*T+")) {
                showTransposeResult(expression);
            } else {
                showResult(evaluate(expression));
            }
        } catch (NumberFormatException e) {
            showError("Invalid number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (Exception e) {
            showError("Something went wrong: " + e.getMessage());
        }
    }

    private void showError(String message) {
        inputDisplay.setText(message);
        inputDisplay.positionCaret(inputDisplay.getLength());
        inputDisplay.setEditable(true);
        showingResult = false;
        showingError=true;
    }

    private void showTransposeResult(String expression) {
        double[][] result = parseMatrixOperand(expression); // strips the T's and transposes
        inputDisplay.setText(MatrixOperations.bracketMatrix(result));
        showingResult = true;
    }

    private Value evaluate(String expression) {
        expression = addImplicitMultiplication(expression);
        Value total = null;
        char sign = '+';
        int depth = 0;
        int start = 0;

        for (int i = 0; i <= expression.length(); i++) {
            boolean end = (i == expression.length());
            char character = end ? ' ' : expression.charAt(i);

            if (character == '{') {
                depth++;
            }
            if (character == '}') {
                depth--;
            }

            boolean splitHere = end ||
                    (depth == 0 &&
                            (character == '+' || character == '-') &&
                            isBinarySign(expression, i));
            if (splitHere) {
                String termText = expression.substring(start, i);
                if (total != null) {
                    rejectDoubledPlus(termText);
                }
                Value term = evaluateTerm(termText);
                if (total == null) {
                    total = term;
                } else if (sign == '+') {
                    total = add(total, term);
                } else {
                    total = subtract(total, term);
                }
                sign = character;
                start = i + 1;
            }
        }
        return total;
    }

    private Value evaluateTerm(String term) {
        Value result = null;
        char operator = '*';
        int depth = 0;
        int start = 0;
        for (int i = 0; i <= term.length(); i++) {
            boolean end = (i == term.length());
            char character = end ? ' ' : term.charAt(i);

            if (character == '{') {
                depth++;
            }
            if (character == '}') {
                depth--;
            }
            if (end ||
                    (depth == 0 &&
                            (character == '×' || character == '*' || character == '/'))) {

                String factorText = term.substring(start, i);
                if (result != null) {
                    rejectDoubledPlus(factorText);
                }
                Value factor = parseFactor(factorText);

                if (result == null) {
                    result = factor;
                } else if (operator == '/') {
                    result = divide(result, factor);
                } else {
                    result = multiply(result, factor);
                }

                operator = character;
                start = i + 1;
            }
        }
        return result;
    }

    private void rejectDoubledPlus(String textAfterOperator) {
        if (textAfterOperator.trim().startsWith("+")) {
            throw new IllegalArgumentException(
                    "Two operators in a row. Remove the extra \"+\"."
            );
        }
    }

    private Value parseFactor(String text) {
        text = text.trim();
        boolean negative = false;

        if (text.startsWith("-") || text.startsWith("+")) {
            negative = text.startsWith("-");
            text = text.substring(1).trim();
        }

        if (text.isEmpty()) {
            throw new IllegalArgumentException(
                    "A number or matrix is missing."
            );
        }

        Value value;
        if (text.startsWith("{")) {

            value = new Value(parseMatrixOperand(text));
        } else {
            double number;
            try {
                number = MatrixOperations.parseNumber(text);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Can't read \"" + text + "\". "
                                + "Matrices look like {1,2;3,4}."
                );
            }

            if (!Double.isFinite(number)) {
                throw new IllegalArgumentException(
                        "Numbers must be finite."
                );
            }

            value = new Value(number);
        }

        return negative ? multiply(new Value(-1), value) : value;
    }


    private double[][] parseMatrixOperand(String text) {
        text = text.trim();
        int transposes = 0;
        while (text.endsWith("T")) {
            text = text.substring(0, text.length() - 1).trim();
            transposes++;
        }
        double[][] parsed = MatrixOperations.parseMatrix(text);
        return transposes % 2 == 1 ? MatrixOperations.transpose(parsed) : parsed;
    }

    private String addImplicitMultiplication(String expression) {
        expression = expression.replace('x', '*').replace('X', '*').replace('×', '*');
        expression = expression.replaceAll("([0-9.])\\s*\\{", "$1 * {");
        expression = expression.replaceAll("([}T])\\s*([0-9.{])", "$1 * $2");
        return expression;
    }
    private boolean isBinarySign(String expression, int index) {
        for (int i = index - 1; i >= 0; i--) {
            char previous = expression.charAt(i);
            if (previous == ' ') {
                continue;
            }
            return previous != '+' &&
                    previous != '-' &&
                    previous != '×' &&
                    previous != '*' &&
                    previous != '/';
        }
        return false;
    }

    private Value multiply(Value a, Value b) {
        if(!a.isMatrix() && !b.isMatrix()) {
            return new Value(a.scalar * b.scalar);
        }
        if (!a.isMatrix()) {
            return new Value(
                    MatrixOperations.scalarMultiplication(a.scalar, b.matrix)
            );
        }

        if (!b.isMatrix()) {
            return new Value(
                    MatrixOperations.scalarMultiplication(b.scalar, a.matrix)
            );
        }
        return new Value(MatrixOperations.multiplication(a.matrix, b.matrix));
    }

    private Value divide(Value a, Value b) {
        if (b.isMatrix()) {
            if (!a.isMatrix()) {
                throw new IllegalArgumentException(
                        "Cannot divide a number by a matrix."
                );
            }
            return new Value(MatrixOperations.division(a.matrix, b.matrix));
        }

        if (b.scalar == 0) {
            throw new IllegalArgumentException("Cannot divide by zero.");
        }
        if (!a.isMatrix()) {
            return new Value(a.scalar / b.scalar);
        }
        return new Value(MatrixOperations.scalarDivision(a.matrix, b.scalar));
    }

    private Value add(Value a, Value b) {
        if (!a.isMatrix() && !b.isMatrix()) {
            return new Value(a.scalar + b.scalar);
        }
        if (!a.isMatrix() || !b.isMatrix()) {
            throw new IllegalArgumentException(
                    "Cannot add a number and a matrix. Both must be matrices of the same size."
            );
        }
        return new Value(MatrixOperations.addition(a.matrix, b.matrix));
    }

    private Value subtract(Value a, Value b) {
        if (!a.isMatrix() && !b.isMatrix()) {
            return new Value(a.scalar - b.scalar);
        }
        if (!a.isMatrix() || !b.isMatrix()) {
            throw new IllegalArgumentException(
                    "Cannot subtract a number and a matrix. Both must be matrices of the same size."
            );
        }
        return new Value(MatrixOperations.subtraction(a.matrix, b.matrix));
    }

    private void showResult(Value result) {
        inputDisplay.setText(result.isMatrix()
                ? MatrixOperations.displayMatrix(result.matrix)
                : MatrixOperations.formatNumber(result.scalar));
        showingResult = true;
    }
}