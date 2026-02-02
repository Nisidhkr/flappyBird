package com.flappybird.model;

import com.flappybird.config.GameConfig;
import com.flappybird.util.ImageLoader;
import javafx.geometry.Bounds;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.List;
import java.util.Random;
import java.util.logging.Logger;

public class Pipe {

    private static final Logger LOGGER = Logger.getLogger(Pipe.class.getName());
    private static final Random RANDOM = new Random();

    private final ImageView view;
    private boolean passed = false;

    private Pipe(String imageName, double x, double y) {
        Image pipeImage = ImageLoader.loadOrNull(GameConfig.IMAGE_PATH + imageName);
        if (pipeImage == null) {
            LOGGER.warning("Pipe image not found: " + imageName);
            this.view = new ImageView();
            // ImageView will be empty but game will continue
        } else {
            this.view = new ImageView(pipeImage);
        }
        view.setFitWidth(GameConfig.PIPE_WIDTH);
        view.setFitHeight(GameConfig.PIPE_HEIGHT);
        view.setX(x);
        view.setY(y);
    }

    public static void spawnPair(List<Pipe> pipes, int gap) {
        double offsetY = GameConfig.PIPE_MIN_Y_OFFSET +
                RANDOM.nextDouble() *
                (GameConfig.PIPE_MAX_Y_OFFSET - GameConfig.PIPE_MIN_Y_OFFSET);

        double startX = GameConfig.WINDOW_WIDTH;

        Pipe top = new Pipe("pipe_top.png", startX, offsetY);
        Pipe bottom = new Pipe(
                "pipe_bottom.png",
                startX,
                offsetY + GameConfig.PIPE_HEIGHT + gap
        );

        pipes.add(top);
        pipes.add(bottom);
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

    public void setX(double x) {
        view.setX(x);
    }

    public double getWidth() {
        return view.getFitWidth();
    }

    public boolean isOffScreen() {
        return view.getX() + view.getFitWidth() < 0;
    }

    public boolean isPassed() {
        return passed;
    }

    public void setPassed(boolean passed) {
        this.passed = passed;
    }
}
