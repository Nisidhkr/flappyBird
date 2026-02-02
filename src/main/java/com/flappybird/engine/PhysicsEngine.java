package com.flappybird.engine;

import com.flappybird.config.GameConfig;
import com.flappybird.model.Bird;

public class PhysicsEngine {

    private double gravity;
    private double velocityY = 0;

    public PhysicsEngine(double gravity) {
        this.gravity = gravity;
    }

    public void update(Bird bird) {
        velocityY += gravity;

        if (velocityY > GameConfig.BIRD_MAX_FALL_SPEED) {
            velocityY = GameConfig.BIRD_MAX_FALL_SPEED;
        }

        bird.setY(bird.getY() + velocityY);
    }

    public void flap() {
        velocityY = GameConfig.BIRD_FLAP_STRENGTH;
    }

    public void reset() {
        velocityY = 0;
    }
}
