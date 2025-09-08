package modelo;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import controlador.JuegoEsquivaController;

import javafx.application.Platform;
import javafx.event.ActionEvent;

import java.io.IOException;

public class Limoncin {

    public void cambiarPantalla(String fxmlFile, ActionEvent event, boolean addKeyHandler) {
        try {
            
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            Scene scene = new Scene(root);

            if (addKeyHandler) {
                Object controller = loader.getController();
                if (controller instanceof JuegoEsquivaController) {
                    JuegoEsquivaController juegoController = (JuegoEsquivaController) controller;
                    scene.setOnKeyPressed(juegoController::onKeyPressed);
                    scene.setOnKeyReleased(juegoController::onKeyReleased);
                }
            }

            stage.setScene(scene);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error al cargar el archivo FXML: " + fxmlFile);
        }
    }
    
    public void salirAplicacion() {
        Platform.exit();
    }
}
