package modelo;

import javafx.application.Platform;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;

import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class JuegoMata {

    private List<Enemigo> enemigos;
    private List<Proyectil> proyectiles;
    private AnchorPane root;
    private Random random = new Random();

    public JuegoMata(List<Enemigo> enemigos, List<Proyectil> proyectiles, AnchorPane root) {
        this.enemigos = enemigos;
        this.proyectiles = proyectiles;
        this.root = root;
    }

    public void generarEnemigosAleatoriamente() {
        new Thread(() -> {
            while (true) {
                try {
                    int sleepTime = random.nextInt(2000) + 500;
                    Thread.sleep(sleepTime);

                    Platform.runLater(() -> {
                        generarEnemigo(random);
                    });

                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    public void generarEnemigo(Random random) {
        ImageView enemigo = new ImageView();
        enemigo.setFitHeight(60);
        enemigo.setFitWidth(40);

        double velocidadX = 0;
        double velocidadY = 0;

        switch (random.nextInt(4)) {
            case 0: // arriba
                enemigo.setLayoutX(random.nextDouble() * root.getWidth());
                enemigo.setLayoutY(0);
                velocidadY = random.nextDouble() * 1.5 + 0.5;
                break;
            case 1: // abajo
                enemigo.setLayoutX(random.nextDouble() * root.getWidth());
                enemigo.setLayoutY(root.getHeight());
                velocidadY = -(random.nextDouble() * 1.5 + 0.5);
                break;
            case 2: // izquierda
                enemigo.setLayoutX(0);
                enemigo.setLayoutY(random.nextDouble() * root.getHeight());
                velocidadX = random.nextDouble() * 1.5 + 0.5;
                break;
            case 3: // derecha
                enemigo.setLayoutX(root.getWidth());
                enemigo.setLayoutY(random.nextDouble() * root.getHeight());
                velocidadX = -(random.nextDouble() * 1.5 + 0.5);
                break;
        }

        try {
            Image enemigoImagen = new Image(Paths.get("recursos/Enemigos/1.png").toUri().toString());
            enemigo.setImage(enemigoImagen);
        } catch (Exception e) {
            System.out.println("No se pudo cargar la imagen del enemigo.");
            e.printStackTrace();
        }

        enemigos.add(new Enemigo(enemigo, velocidadX, velocidadY));
        root.getChildren().add(enemigo);
    }

    public void movePersonaje(ImageView personaje, double deltaX, double deltaY) {
        double newLayoutX = personaje.getLayoutX() + deltaX;
        double newLayoutY = personaje.getLayoutY() + deltaY;

        double paneWidth = root.getWidth();
        double paneHeight = root.getHeight();
        double personajeWidth = personaje.getFitWidth();
        double personajeHeight = personaje.getFitHeight();

        if (newLayoutX >= 0 && newLayoutX + personajeWidth <= paneWidth) {
            personaje.setLayoutX(newLayoutX);
        }

        if (newLayoutY >= 0 && newLayoutY + personajeHeight <= paneHeight) {
            personaje.setLayoutY(newLayoutY);
        }
    }

    public void moveEnemigos(ImageView personaje) {
        for (Enemigo enemigo : enemigos) {
            double personajeX = personaje.getLayoutX() + personaje.getFitWidth() / 2;
            double personajeY = personaje.getLayoutY() + personaje.getFitHeight() / 2;
            double enemigoX = enemigo.getImageView().getLayoutX();
            double enemigoY = enemigo.getImageView().getLayoutY();

            double deltaX = personajeX - enemigoX;
            double deltaY = personajeY - enemigoY;
            double distance = Math.sqrt(deltaX * deltaX + deltaY * deltaY);

            double speed = 0.75;

            if (distance > 0) {
                double velocityX = (deltaX / distance) * speed;
                double velocityY = (deltaY / distance) * speed;

                enemigo.setVelocidadX(velocityX);
                enemigo.setVelocidadY(velocityY);
            }

            enemigo.getImageView().setLayoutX(enemigoX + enemigo.getVelocidadX());
            enemigo.getImageView().setLayoutY(enemigoY + enemigo.getVelocidadY());
        }
    }

    public void moveProyectiles() {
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

    public void disparar(ImageView personaje) {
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
        proyectil.setLayoutY(personaje.getLayoutY());

        double velocidadX = 0;
        double velocidadY = -5;

        proyectiles.add(new Proyectil(proyectil, velocidadX, velocidadY));
        root.getChildren().add(proyectil);
    }

    public boolean checkCollisions(ImageView personaje) {
        for (Enemigo enemigo : enemigos) {
            if (personaje.getBoundsInParent().intersects(enemigo.getImageView().getBoundsInParent())) {
                return true;
            }
        }
        return false;
    }

    public void checkProyectilEnemigoCollisions() {
        List<Enemigo> enemigosABorrar = new ArrayList<>();
        List<Proyectil> proyectilesABorrar = new ArrayList<>();

        for (Proyectil proyectil : proyectiles) {
            for (Enemigo enemigo : enemigos) {
                if (proyectil.getImageView().getBoundsInParent().intersects(enemigo.getImageView().getBoundsInParent())) {
                    enemigosABorrar.add(enemigo);
                    proyectilesABorrar.add(proyectil);
                    root.getChildren().remove(enemigo.getImageView());
                    root.getChildren().remove(proyectil.getImageView());
                }
            }
        }

        enemigos.removeAll(enemigosABorrar);
        proyectiles.removeAll(proyectilesABorrar);
    }
}
