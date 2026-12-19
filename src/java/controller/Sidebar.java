package controller;

import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.VBox;

public class Sidebar {

    private static final String MATRIX_PAGE = "/com/template/matrix.fxml";
    private static final String ELIMINATION_PAGE = "/com/template/elimination.fxml";
    private static final String HELP_PAGE = "/com/template/help.fxml";

    private static final String ACTIVE_BUTTON =
            "-fx-background-color: #C5C6C7; -fx-text-fill: white; "
                    + "-fx-font-size: 14px; -fx-font-weight: bold;";
    private static final String ACTIVE_LINK =
            "-fx-background-color: transparent; -fx-font-size: 18px; "
                    + "-fx-font-weight: bold; -fx-underline: true;";

    private static final String SIDEBAR_OPEN = "-fx-border-color: #d1d5db; -fx-border-width: 2;";
    private static final String SIDEBAR_CLOSED = "-fx-border-color: transparent; -fx-border-width: 2;";

    private static String currentPage = HELP_PAGE;

    @FXML private VBox sidebar;
    @FXML private VBox menuItems;
    @FXML private Button close;
    @FXML private Button matrix;
    @FXML private Button ellimination;
    @FXML private Hyperlink helpSetting;

    private boolean expanded = true;

    @FXML
    private void initialize() {
        if (MATRIX_PAGE.equals(currentPage)) {
            matrix.setStyle(ACTIVE_BUTTON);
        } else if (ELIMINATION_PAGE.equals(currentPage)) {
            ellimination.setStyle(ACTIVE_BUTTON);
        } else {
            helpSetting.setStyle(ACTIVE_LINK);
        }
    }

    @FXML
    private void closeButton() {
        expanded = !expanded;
        menuItems.setVisible(expanded);
        menuItems.setManaged(expanded);
        helpSetting.setVisible(expanded);
        sidebar.setPrefWidth(expanded ? 187 : 44);
        sidebar.setStyle(expanded ? SIDEBAR_OPEN : SIDEBAR_CLOSED);
        showToggleIcon();
    }

    private void showToggleIcon(){
        close.setText("☰");
    }

    @FXML private void homeMatrix() throws IOException{
        openPage(MATRIX_PAGE);
    }

    @FXML private void homeElimination() throws IOException{
        openPage(ELIMINATION_PAGE);
    }

    @FXML private void openHelp() throws IOException {
        openPage(HELP_PAGE);
    }

    private void openPage(String path) throws IOException {
        // Set before loading: the new page's Sidebar reads it in initialize().
        String previous = currentPage;
        currentPage = path;
        try {
            Parent page = FXMLLoader.load(getClass().getResource(path));
            sidebar.getScene().setRoot(page);
        } catch (IOException | RuntimeException e) {
            currentPage = previous;
            throw e;
        }
    }
}