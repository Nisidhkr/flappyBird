package com.flappybird.model;

import com.flappybird.config.GameConfig;
import com.flappybird.util.ImageLoader;
import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.logging.Logger;

public class Bird {

    private static final Logger LOGGER = Logger.getLogger(Bird.class.getName());
    private final ImageView view;

    public Bird(double startX, double startY) {
        Image birdImage = ImageLoader.loadOrNull(GameConfig.IMAGE_PATH + "bird.png");
        if (birdImage == null) {
            LOGGER.severe("Bird image not found! Game may not render correctly.");
            // Create a placeholder - use a simple colored rectangle via Region
            this.view = new ImageView();
            view.setFitWidth(GameConfig.BIRD_WIDTH);
            view.setFitHeight(GameConfig.BIRD_HEIGHT);
            // ImageView doesn't support background-color, but we'll create a minimal image
            // The game will still work, just without the bird sprite
        } else {
            this.view = new ImageView(birdImage);
            view.setFitWidth(GameConfig.BIRD_WIDTH);
            view.setFitHeight(GameConfig.BIRD_HEIGHT);
        }
        view.setX(startX);
        view.setY(startY);
    }

    public ImageView getView() {
        return view;
    }

    public Bounds getBounds() {
        return view.getBoundsInParent();
    }

    public double getX() {
        return view.getX();
    }

    public double getY() {
        return view.getY();
    }

    public void setY(double y) {
        view.setY(y);
    }

    public double getHeight() {
        return view.getFitHeight();
    }

    public void reset(double x, double y) {
        view.setX(x);
        view.setY(y);
    }
}
