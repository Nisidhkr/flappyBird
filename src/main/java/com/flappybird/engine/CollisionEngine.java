package com.flappybird.engine;

import com.flappybird.model.Bird;
import com.flappybird.model.Pipe;
import javafx.geometry.Bounds;

public final class CollisionEngine {

    private CollisionEngine() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static boolean checkCollision(Bird bird, Pipe pipe) {
        Bounds birdBounds = bird.getBounds();
        Bounds pipeBounds = pipe.getBounds();
        return birdBounds.intersects(pipeBounds);
    }

    public static boolean checkGroundCollision(Bird bird, double groundY) {
        return bird.getY() + bird.getHeight() >= groundY;
    }

    public static boolean checkCeilingCollision(Bird bird) {
        return bird.getY() <= 0;
    }
}
