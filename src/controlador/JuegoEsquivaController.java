package controlador;

import javafx.animation.AnimationTimer;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import javafx.scene.text.Text;
import modelo.Enemigo;
import modelo.JuegoEsquiva;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class JuegoEsquivaController {

    @FXML
    private AnchorPane root;
    @FXML
    private ImageView personaje;
    @FXML
    private Text tiempoText;
    
    @FXML
    private String enemigosMatadosText;

    private List<Enemigo> enemigos = new ArrayList<>();
    private JuegoEsquiva juegoEsquiva;
    private Timer timer;
    private double tiempo; 
    private Random random = new Random();
    private Set<String> pressedKeys = new HashSet<>();

    @FXML
    public void initialize() {
        tiempo = 0;
        enemigosMatadosText = "0";
        enemigos.clear();
        root.setOnKeyPressed(this::onKeyPressed);
        root.setOnKeyReleased(this::onKeyReleased);
        root.setFocusTraversable(true);
        personaje.setFocusTraversable(true);
        personaje.requestFocus();
        juegoEsquiva = new JuegoEsquiva(personaje);
        startGameLoop();
        startAnimationTimer();
    }

    private void startGameLoop() {
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    tiempo += 1.0 / 60.0;
                    tiempoText.setText(String.format("Tiempo: %d,%03d", (int) tiempo, (int) ((tiempo - (int) tiempo) * 1000)));
                    moveEnemies();
                    if (checkCollisions(personaje)) {
                        endGame();
                    }
                });
            }
        }, 0, 1000 / 60); // 60 FPS
    }

    private void startAnimationTimer() {
        AnimationTimer animationTimer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                handleMovement();
            }
        };
        animationTimer.start();

        // Generador De enemigos
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    for (int i = 0; i < 10; i++) { // 10 enemigos
                        generarEnemigo();
                    }
                });
            }
        }, 0, 1000); // Por segundo
    }

    private void handleMovement() {
        double deltaX = 0;
        double deltaY = 0;

        if (pressedKeys.contains("A")) {
            deltaX -= 3;
        }
        if (pressedKeys.contains("D")) {
            deltaX += 3;
        }
        if (pressedKeys.contains("W")) {
            deltaY -= 3;
        }
        if (pressedKeys.contains("S")) {
            deltaY += 3;
        }

        juegoEsquiva.movePersonaje(deltaX, deltaY, root.getWidth(), root.getHeight());
    }

    private void endGame() {
        timer.cancel();
        System.out.println("Game Over!");
        mostrarStatusJuego();
    }

    private void mostrarStatusJuego() {
        try {
            Stage stage = (Stage) root.getScene().getWindow();
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/StatusJuego.fxml"));
            Parent root = loader.load();
            ResultadosController controller = loader.getController();
            controller.setResultados((int) tiempo, enemigos.size());

            Scene scene = new Scene(root);
            stage.setScene(scene);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onKeyPressed(KeyEvent event) {
        pressedKeys.add(event.getCode().toString());
    }

    @FXML
    public void onKeyReleased(KeyEvent event) {
        pressedKeys.remove(event.getCode().toString());
    }

    private void generarEnemigo() {
        ImageView enemigoView = new ImageView();
        enemigoView.setFitHeight(40);
        enemigoView.setFitWidth(40);
        int borde = random.nextInt(4);

        switch (borde) {
            case 0: // Arriba
                enemigoView.setLayoutX(random.nextDouble() * root.getWidth());
                enemigoView.setLayoutY(-enemigoView.getFitHeight());
                break;
            case 1: // Abajo
                enemigoView.setLayoutX(random.nextDouble() * root.getWidth());
                enemigoView.setLayoutY(root.getHeight());
                break;
            case 2: // Izquierda
                enemigoView.setLayoutX(-enemigoView.getFitWidth());
                enemigoView.setLayoutY(random.nextDouble() * root.getHeight());
                break;
            case 3: // Derecha
                enemigoView.setLayoutX(root.getWidth());
                enemigoView.setLayoutY(random.nextDouble() * root.getHeight());
                break;
        }

        double velocidadX = (random.nextDouble() * 6 - 3); // Velocidad aleatoria enemigos
        double velocidadY = (random.nextDouble() * 6 - 3); // Velocidad aleatoria enemigos

        try {
            Image enemigoImagen = new Image(new File("recursos/Enemigos/1.png").toURI().toString());
            enemigoView.setImage(enemigoImagen);
        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen del enemigo.");
            e.printStackTrace();
        }
        root.getChildren().add(enemigoView);
        enemigos.add(new Enemigo(enemigoView, velocidadX, velocidadY));
    }

    private void moveEnemies() {
        List<Enemigo> enemigosABorrar = new ArrayList<>();
        for (Enemigo enemigo : enemigos) {
            juegoEsquiva.moverEnemigo(enemigo.getImageView(), enemigo.getVelocidadX(), enemigo.getVelocidadY());

            if (enemigo.getImageView().getLayoutX() < -enemigo.getImageView().getFitWidth() ||
                enemigo.getImageView().getLayoutX() > root.getWidth() + enemigo.getImageView().getFitWidth() ||
                enemigo.getImageView().getLayoutY() < -enemigo.getImageView().getFitHeight() ||
                enemigo.getImageView().getLayoutY() > root.getHeight() + enemigo.getImageView().getFitHeight()) {
                enemigosABorrar.add(enemigo);
                root.getChildren().remove(enemigo.getImageView());
            }
        }
        enemigos.removeAll(enemigosABorrar);
    }

    private boolean checkCollisions(ImageView personaje) {
        for (Enemigo enemigo : enemigos) {
            if (personaje.getBoundsInParent().intersects(enemigo.getImageView().getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }
}
