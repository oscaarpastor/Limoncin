package application;

/*
 * Oscar Pastor Pellicer 
 * 1DAW
 * 12 junio 2024
 */


import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/vista/Limoncin.fxml"));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/vista/css/application.css").toExternalForm());
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
