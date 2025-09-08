package modelo;

import javafx.scene.image.ImageView;

public class Proyectil {
    private ImageView imageView;
    private double velocidadX;
    private double velocidadY;

    public Proyectil(ImageView imageView, double velocidadX, double velocidadY) {
        this.imageView = imageView;
        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
    }

    public ImageView getImageView() {
        return imageView;
    }

    public double getVelocidadX() {
        return velocidadX;
    }

    public void setVelocidadX(double velocidadX) {
        this.velocidadX = velocidadX;
    }

    public double getVelocidadY() {
        return velocidadY;
    }

    public void setVelocidadY(double velocidadY) {
        this.velocidadY = velocidadY;
    }
}
