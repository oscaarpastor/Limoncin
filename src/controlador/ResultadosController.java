package controlador;

import javafx.fxml.FXML;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class ResultadosController {

    @FXML
    private Text tiempoTotalText;

    @FXML
    private Text enemigosMatadosText;

    public void setResultados(long tiempoTotal, int enemigosMatados) {
        tiempoTotalText.setText("Tiempo total: " + tiempoTotal + " s");
        enemigosMatadosText.setText("Enemigos matados: " + enemigosMatados);
    }

    @FXML
    private void volverInicio() {
        Stage stage = (Stage) tiempoTotalText.getScene().getWindow();
        stage.close();
    }
}
