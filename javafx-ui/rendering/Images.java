package com.racing;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

// Images: loads PNG pictures as sized image views
final class Images {

    // image sharpness
    private static final double SHARPNESS = 4;

    private Images() { }

    // load image view
    static ImageView view(String name, double width, double height) {
        Image image = new Image(Images.class.getResource("/" + name + ".png").toExternalForm());
        ImageView view = new ImageView(image);
        view.setFitWidth(width);
        view.setFitHeight(height);
        view.setSmooth(true);
        return view;
    }

    // centered image with size
    static ImageView centered(String name, double width, double height) {
        ImageView view = view(name, width, height);
        view.setX(-width / 2);
        view.setY(-height / 2);
        return view;
    }

    // centered image natural size
    static ImageView centered(String name) {
        Image image = view(name, 0, 0).getImage();
        return centered(name, image.getWidth() / SHARPNESS, image.getHeight() / SHARPNESS);
    }
}
