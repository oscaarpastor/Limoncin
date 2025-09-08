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
import modelo.Enemigo;
import modelo.Proyectil;

import java.io.IOException;
import java.nio.file.Paths;
import java.util.*;

public class JuegoMataController {

    @FXML
    private AnchorPane root;
    @FXML
    private ImageView personaje;

    private List<Enemigo> enemigos = new ArrayList<>();
    private List<Proyectil> proyectiles = new ArrayList<>();
    private long startTime;
    private Random random = new Random();
    private Set<String> pressedKeys = new HashSet<>();
    private int disparosPorSegundo = 0;
    private static final int MAX_DISPAROS_POR_SEGUNDO = 4;
    private int enemigosMatados = 0;
    private long tiempoTotal;

    @FXML
    public void initialize() {
        startTime = System.currentTimeMillis();
        enemigosMatados = 0;
        root.setOnKeyPressed(this::onKeyPressed);
        root.setOnKeyReleased(this::onKeyReleased);
        root.setFocusTraversable(true);
        personaje.setFocusTraversable(true);
        personaje.requestFocus();
        startGameLoop();
        generarEnemigosPeriodicamente();
        resetDisparosContadorPeriodicamente();
    }

    private void startGameLoop() {
        AnimationTimer gameLoop = new AnimationTimer() {
            @Override
            public void handle(long now) {
                long currentTime = System.currentTimeMillis();
                tiempoTotal = (currentTime - startTime) / 1000;
                updateGame();
            }
        };
        gameLoop.start();
    }

    private void updateGame() {
        handleMovement();
        moveEnemies();
        moveProyectiles();
        checkProyectilEnemigoCollisions();
        if (checkCollisions(personaje)) {
            endGame();
        }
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

        personaje.setLayoutX(clamp(personaje.getLayoutX() + deltaX, 0, root.getWidth() - personaje.getFitWidth()));
        personaje.setLayoutY(clamp(personaje.getLayoutY() + deltaY, 0, root.getHeight() - personaje.getFitHeight()));
    }

    private double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private void endGame() {
        System.out.println("Game Over!");
        mostrarStatusJuego();
    }

    private void mostrarStatusJuego() {
        try {
           
            if (root.getScene() != null && root.getScene().getWindow() != null) {
                Stage stage = (Stage) root.getScene().getWindow();
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/vista/StatusJuego.fxml"));
                Parent root = loader.load();

                ResultadosController controller = loader.getController();
                controller.setResultados(tiempoTotal, enemigosMatados);

                Scene scene = new Scene(root);
                stage.setScene(scene);
            } else {
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void onKeyPressed(KeyEvent event) {
        String code = event.getCode().toString();
        pressedKeys.add(code);
        switch (code) {
            case "UP":
                disparar(personaje, 0, -5);
                break;
            case "DOWN":
                disparar(personaje, 0, 5);
                break;
            case "LEFT":
                disparar(personaje, -5, 0);
                break;
            case "RIGHT":
                disparar(personaje, 5, 0);
                break;
        }
    }

    @FXML
    public void onKeyReleased(KeyEvent event) {
        pressedKeys.remove(event.getCode().toString());
    }

    private void generarEnemigosPeriodicamente() {
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> {
                    for (int i = 0; i < 2; i++) {
                        generarEnemigo();
                    }
                });
            }
        }, 0, 1000);
    }

    private void resetDisparosContadorPeriodicamente() {
        new Timer().schedule(new TimerTask() {
            @Override
            public void run() {
                disparosPorSegundo = 0;
            }
        }, 0, 1000);
    }

    private void generarEnemigo() {
        ImageView enemigoView = new ImageView();
        enemigoView.setFitHeight(40);
        enemigoView.setFitWidth(40);

        double layoutX, layoutY;
        if (random.nextBoolean()) {
            layoutX = random.nextDouble() * root.getWidth();
            layoutY = random.nextBoolean() ? 0 : root.getHeight() - enemigoView.getFitHeight();
        } else {
            layoutY = random.nextDouble() * root.getHeight();
            layoutX = random.nextBoolean() ? 0 : root.getWidth() - enemigoView.getFitWidth();
        }

        enemigoView.setLayoutX(layoutX);
        enemigoView.setLayoutY(layoutY);

        double velocidadX = (random.nextDouble() * 4 - 2);
        double velocidadY = (random.nextDouble() * 4 - 2);

        try {
            Image enemigoImagen = new Image(Paths.get("recursos/Enemigos/1.png").toUri().toString());
            enemigoView.setImage(enemigoImagen);
        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen del enemigo.");
            e.printStackTrace();
        }
        root.getChildren().add(enemigoView);
        enemigos.add(new Enemigo(enemigoView, velocidadX, velocidadY));
    }

    private void moveEnemies() {
        for (Enemigo enemigo : enemigos) {
            ImageView enemigoView = enemigo.getImageView();
            double newX = enemigoView.getLayoutX() + enemigo.getVelocidadX();
            double newY = enemigoView.getLayoutY() + enemigo.getVelocidadY();

            if (newX < 0 || newX > root.getWidth() - enemigoView.getFitWidth()) {
                enemigo.setVelocidadX(-enemigo.getVelocidadX());
                newX = enemigoView.getLayoutX() + enemigo.getVelocidadX();
            }
            if (newY < 0 || newY > root.getHeight() - enemigoView.getFitHeight()) {
                enemigo.setVelocidadY(-enemigo.getVelocidadY());
                newY = enemigoView.getLayoutY() + enemigo.getVelocidadY();
            }

            enemigoView.setLayoutX(newX);
            enemigoView.setLayoutY(newY);
        }
    }

    private void moveProyectiles() {
        List<Proyectil> proyectilesABorrar = new ArrayList<>();
        for (Proyectil proyectil : proyectiles) {
            ImageView imgView = proyectil.getImageView();
            double newX = imgView.getLayoutX() + proyectil.getVelocidadX();
            double newY = imgView.getLayoutY() + proyectil.getVelocidadY();

            if (newX < 0 || newY < 0 || newX > root.getWidth() || newY > root.getHeight()) {
                proyectilesABorrar.add(proyectil);
                root.getChildren().remove(imgView);
            } else {
                imgView.setLayoutX(newX);
                imgView.setLayoutY(newY);
            }
        }
        proyectiles.removeAll(proyectilesABorrar);
    }

    private void disparar(ImageView personaje, double velocidadX, double velocidadY) {
        if (disparosPorSegundo >= MAX_DISPAROS_POR_SEGUNDO) {
            return;
        }
        disparosPorSegundo++;

        ImageView proyectil = new ImageView();
        proyectil.setFitHeight(10);
        proyectil.setFitWidth(10);

        try {
            Image proyectilImagen = new Image(Paths.get("recursos/Proyectiles/1.png").toUri().toString());
            proyectil.setImage(proyectilImagen);
        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen del proyectil.");
            e.printStackTrace();
        }

        proyectil.setLayoutX(personaje.getLayoutX() + personaje.getFitWidth() / 2);
        proyectil.setLayoutY(personaje.getLayoutY() + personaje.getFitHeight() / 2);

        root.getChildren().add(proyectil);
        proyectiles.add(new Proyectil(proyectil, velocidadX, velocidadY));
    }

    private boolean checkCollisions(ImageView player) {
        for (Enemigo enemigo : enemigos) {
            if (player.getBoundsInParent().intersects(enemigo.getImageView().getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    private void checkProyectilEnemigoCollisions() {
        List<Enemigo> enemigosABorrar = new ArrayList<>();
        List<Proyectil> proyectilesABorrar = new ArrayList<>();

        for (Proyectil proyectil : proyectiles) {
            for (Enemigo enemigo : enemigos) {
                if (proyectil.getImageView().getBoundsInParent().intersects(enemigo.getImageView().getBoundsInParent())) {
                    enemigosABorrar.add(enemigo);
                    proyectilesABorrar.add(proyectil);
                    root.getChildren().remove(enemigo.getImageView());
                    root.getChildren().remove(proyectil.getImageView());
                    enemigosMatados++;
                }
            }
        }

        enemigos.removeAll(enemigosABorrar);
        proyectiles.removeAll(proyectilesABorrar);
    }
}
