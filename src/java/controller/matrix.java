package controller;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import operation.MatrixOperations;
import operation.RREFOperation;

public class matrix {
    @FXML private TextArea inputDisplay;
    private String op = "";

    private boolean fillMissing;
    private String transposeText; // the two-part answer on screen

    private boolean isLocked() {
        return inputDisplay.getText().equals(transposeText);
    }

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

    @FXML private void numberInput(ActionEvent event) {
        if (isLocked()) return;
        Button button = (Button) event.getSource();
        inputDisplay.appendText(button.getText());
        inputDisplay.positionCaret(inputDisplay.getLength());
    }

    @FXML private void symbolInput(ActionEvent event) {
        if (isLocked()) return;
        Button button = (Button) event.getSource();
        inputDisplay.appendText(button.getText());
        inputDisplay.positionCaret(inputDisplay.getLength());
    }

    @FXML private void operatorInput(ActionEvent event) {
        if (isLocked()) return;
        Button button = (Button) event.getSource();
        String operator = button.getText();
        inputDisplay.appendText(" " + operator + " ");
        inputDisplay.positionCaret(inputDisplay.getLength());
    }

    @FXML private void transposeInput(ActionEvent event) {
        if (isLocked()) return;
        inputDisplay.appendText("T");
        inputDisplay.positionCaret(inputDisplay.getLength());
    }

    @FXML private void clearInput(ActionEvent event) {
        inputDisplay.clear();
        op = "";
    }

    @FXML private void deleteInput(ActionEvent event) {
        if (isLocked()) return;
        String current = inputDisplay.getText();
        if (!current.isEmpty()) {
            inputDisplay.deleteText(
                    current.length() - 1,
                    current.length()
            );
        }
    }

    @FXML private void calculate(ActionEvent event) {
        if (isLocked()) return;
        try {
            String expression = inputDisplay.getText().trim();
            if (expression.isEmpty()) {
                throw new IllegalArgumentException(
                        "Please enter a matrix expression."
                );
            }
            if (expression.matches("\\{[^{}]*\\}\\s*T")) {
                showTranspose(expression);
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

    @FXML private void rrefInput(ActionEvent event) {
        if (isLocked()) return;
        try {
            Value value = evaluate(inputDisplay.getText().trim());
            if (!value.isMatrix()) {
                throw new IllegalArgumentException("RREF needs a matrix.");
            }
            showResult(new Value(RREFOperation.reduce(value.matrix)));
        } catch (NumberFormatException e) {
            showError("Invalid number.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

    private void showTranspose(String expression) {
        double[][] original = MatrixOperations.parseMatrix(
                expression.substring(0, expression.length() - 1), true
        );
        double[][] transposed = MatrixOperations.transpose(original);

        inputDisplay.setText(
                "1. " + MatrixOperations.displayMatrix(original)
                        + "\n\n2. "
                        + MatrixOperations.bracketMatrix(transposed)
                        .replace("\n", "\n    ")
        );
        transposeText = inputDisplay.getText();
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
                Value term = evaluateTerm(expression.substring(start, i));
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

                Value factor = parseFactor(term.substring(start, i));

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
                number = Double.parseDouble(text);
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

    private double[][] parseMatrixOperand(String text) {        text = text.trim();
        if (text.endsWith("T")) {
            String matrixText = text.substring(
                    0, text.length() - 1
            ).trim();
            return MatrixOperations.transpose(
                    MatrixOperations.parseMatrix(matrixText, fillMissing)
            );
        }
        return MatrixOperations.parseMatrix(text, fillMissing);
    }

    private String addImplicitMultiplication(String expression) {
        expression = expression.replace('x', '*').replace('X', '*');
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
        if (!a.isMatrix() && !b.isMatrix()) {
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

        if (!a.isMatrix()) {
            return new Value(
                    MatrixOperations.scalarAddition(a.scalar, b.matrix)
            );
        }

        if (!b.isMatrix()) {
            return new Value(
                    MatrixOperations.scalarAddition(b.scalar, a.matrix)
            );
        }
        return new Value(MatrixOperations.addition(a.matrix, b.matrix));
    }

    private Value subtract(Value a, Value b) {
        if (!a.isMatrix() && !b.isMatrix()) {
            return new Value(a.scalar - b.scalar);
        }

        if (!a.isMatrix()) {
            return new Value(
                    MatrixOperations.scalarAddition(
                            a.scalar,
                            MatrixOperations.scalarMultiplication(-1, b.matrix)
                    )
            );
        }
        if (!b.isMatrix()) {
            return new Value(
                    MatrixOperations.scalarAddition(-b.scalar, a.matrix)
            );
        }
        return new Value(MatrixOperations.subtraction(a.matrix, b.matrix));
    }

    private void showResult(Value result) {
        inputDisplay.setText(result.isMatrix()
                ? MatrixOperations.displayMatrix(result.matrix)
                : MatrixOperations.formatNumber(result.scalar));
    }
}