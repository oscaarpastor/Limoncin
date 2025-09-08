package modelo;

import javafx.scene.image.ImageView;

public class JuegoEsquiva {

    private ImageView personaje;

    public JuegoEsquiva(ImageView personaje) {
        this.personaje = personaje;
    }

    public void movePersonaje(double deltaX, double deltaY, double paneWidth, double paneHeight) {
        double newLayoutX = personaje.getLayoutX() + deltaX;
        double newLayoutY = personaje.getLayoutY() + deltaY;

        double personajeWidth = personaje.getFitWidth();
        double personajeHeight = personaje.getFitHeight();

        if (newLayoutX >= 0 && newLayoutX + personajeWidth <= paneWidth) {
            personaje.setLayoutX(newLayoutX);
        }

        if (newLayoutY >= 0 && newLayoutY + personajeHeight <= paneHeight) {
            personaje.setLayoutY(newLayoutY);
        }
    }

    public void moverEnemigo(ImageView enemigo, double deltaX, double deltaY) {
        enemigo.setLayoutX(enemigo.getLayoutX() + deltaX);
        enemigo.setLayoutY(enemigo.getLayoutY() + deltaY);
    }
}
