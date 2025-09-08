package controlador;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;

public class LimoncinController {

    @FXML
    private Button ajustesButton;

    @FXML
    private Button comoJugarButton;

    @FXML
    private Button infoButton;

    @FXML
    private Button jugarButton;

    @FXML
    private Button salirButton;

    @FXML
    private Text tiempoTotalText;

    @FXML
    private Text enemigosMatadosText;

    public void setResultados(long tiempoTotal, int enemigosMatados) {
        tiempoTotalText.setText("Tiempo total: " + tiempoTotal + " s");
        enemigosMatadosText.setText("Enemigos matados: " + enemigosMatados);
    }
    
    @FXML
    void BtAjustes(ActionEvent event) {
        cambiarPantalla("/vista/SettingsScreen.fxml", event);
    }

    @FXML
    void BtCJ(ActionEvent event) {
        cambiarPantalla("/vista/ComoJugar.fxml", event);
    }

    @FXML
    void BtInfo(ActionEvent event) {
        cambiarPantalla("/vista/InfoScreen.fxml", event);
    }

    @FXML
    void BtJugar(ActionEvent event) {
        cambiarPantalla("/vista/SeleccionJuego.fxml", event);
    }

    @FXML
    void BtSalir(ActionEvent event) {
        Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
        stage.close();
    }

    @FXML
    void BtEsquiva(ActionEvent event) {
        cambiarPantalla("/vista/JuegoEsquiva.fxml", event);
    }

    @FXML
    void BtMata(ActionEvent event) {
        cambiarPantalla("/vista/JuegoMata.fxml", event);
    }

    @FXML
    void btVolver(ActionEvent event) {
        cambiarPantalla("/vista/Limoncin.fxml", event);
    }

    private void cambiarPantalla(String fxmlFile, ActionEvent event) {
        try {
            Stage stage = (Stage) ((Button) event.getSource()).getScene().getWindow();
            Parent root = FXMLLoader.load(getClass().getResource(fxmlFile));
            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/vista/css/application.css").toExternalForm());
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Error al cargar el archivo FXML: " + fxmlFile);
        }
    }
}
