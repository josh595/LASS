
package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;

public class Sidebar {

    @FXML private VBox sidebar;
    @FXML private VBox menuItems;
    @FXML private Button close;

    private boolean expanded = true;

    @FXML
    private void closeButton() {
        expanded = !expanded;

        menuItems.setVisible(expanded);
        menuItems.setManaged(expanded);

        if (expanded) {
            sidebar.setPrefWidth(187);
            close.setText("☰");
        } else {
            sidebar.setPrefWidth(44);
            close.setText("☰");
        }
    }

    @FXML private void homeMatrix() throws IOException{
        openPage("/com/template/matrix.fxml");
    }

    @FXML private void homeElimination() throws IOException{
        openPage("/com/template/elimination.fxml");
    }

    private void openPage(String path) throws IOException {
        Parent page = FXMLLoader.load(getClass().getResource(path));
        sidebar.getScene().setRoot(page);
    }
}
