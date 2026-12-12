package controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import operation.MatrixOperations;
import operation.RREFOperation;

public class RREF{
    @FXML private TextArea inputDisplay;
    @FXML private TextArea output;

    @FXML private void keyInput(ActionEvent event) {
        Button button = (Button) event.getSource();
        inputDisplay.appendText(button.getText());
    }

    @FXML private void deleteInput() {
        int length = inputDisplay.getLength();
        if (length > 0) {
            inputDisplay.deleteText(length - 1, length);
        }
    }

    @FXML private void clearInput() {
        inputDisplay.clear();
        output.clear();
    }

    @FXML private void calculate() {
        try {
            double[][] matrix = MatrixOperations.parseMatrix(inputDisplay.getText());
            StringBuilder steps = new StringBuilder();
            double[][] result = RREFOperation.reduce(matrix, steps);
            output.setText("RREF:\n" + RREFOperation.format(result) + "\nSteps:\n\n" + steps);
        } catch (NumberFormatException e) {
            output.setText("Invalid number.");
        } catch (IllegalArgumentException e) {
            output.setText("Error: " + e.getMessage());
        }
    }
}
