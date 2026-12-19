package controller;

import javafx.scene.Parent;
import javafx.scene.control.ScrollPane;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

public class Main extends Application
{
    @Override
    public void start(Stage stage) throws Exception
    {
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("/com/template/help.fxml"));
        Scene scene = new Scene(loader.load(),1200,700);
        stage.getIcons().add(new Image("model/logo.jpg"));


        stage.setResizable(false);
        stage.setTitle("Linear Algebra Simulation System");
        stage.setScene(scene);
        stage.show();
    }

    static Parent wrapInScroll(Parent page){
        if(page instanceof Region){
            ((Region) page).setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        }
        ScrollPane scroll = new ScrollPane(page);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.getStyleClass().add("edge-to-edge");
        return scroll;
    }

    public static void main(String[] args)
    {
        launch();
    }
}