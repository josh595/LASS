
package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.VBox;

public class Sidebar {

    @FXML private VBox sidebar;
    @FXML private VBox menuItems;
    @FXML private Button close;
    @FXML private Hyperlink helpSetting;

    private boolean expanded = true;

    @FXML
    private void closeButton() {
        expanded = !expanded;
        menuItems.setVisible(expanded);
        menuItems.setManaged(expanded);
        helpSetting.setVisible(expanded);
        sidebar.setPrefWidth(expanded ? 187 : 44);
        showToggleIcon();
    }

    private void showToggleIcon(){
        close.setText("☰");
    }

    @FXML private void homeMatrix() throws IOException{
        openPage("/com/template/matrix.fxml");
    }

    @FXML private void homeElimination() throws IOException{
        openPage("/com/template/elimination.fxml");
    }

    @FXML private void openHelp() throws IOException {
        openPage("/com/template/help.fxml");
    }

    private void openPage(String path) throws IOException {
        Parent page = FXMLLoader.load(getClass().getResource(path));
        sidebar.getScene().setRoot(page);
    }
}
