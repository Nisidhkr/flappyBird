package com.flappybird.engine;

import com.flappybird.config.Difficulty;
import com.flappybird.config.GameConfig;
import com.flappybird.model.Bird;
import com.flappybird.model.Pipe;
import javafx.animation.AnimationTimer;
import javafx.scene.layout.Pane;

import java.util.Iterator;
import java.util.List;

public class GameLoop extends AnimationTimer {

    private final Bird bird;
    private final List<Pipe> pipes;
    private final PhysicsEngine physicsEngine;
    private final Difficulty difficulty;
    private final Pane rootPane;

    private double score = 0;
    private boolean running = false;
    private long lastPipeSpawnTime = 0;

    private final Runnable onGameOver;

    public GameLoop(
            Bird bird,
            List<Pipe> pipes,
            Difficulty difficulty,
            Pane rootPane,
            Runnable onGameOver
    ) {
        this.bird = bird;
        this.pipes = pipes;
        this.difficulty = difficulty;
        this.rootPane = rootPane;
        this.onGameOver = onGameOver;
        this.physicsEngine = new PhysicsEngine(difficulty.getGravity());
    }

    @Override
    public void handle(long now) {
        if (!running) return;

        updatePhysics();
        updatePipes();
        detectCollisions();
        updateScore();
        spawnPipes(now);
    }

    private void updatePhysics() {
        physicsEngine.update(bird);

        if (CollisionEngine.checkCeilingCollision(bird) ||
            CollisionEngine.checkGroundCollision(bird, GameConfig.WINDOW_HEIGHT)) {
            stopGame();
        }
    }

    private void updatePipes() {
        Iterator<Pipe> iterator = pipes.iterator();

        while (iterator.hasNext()) {
            Pipe pipe = iterator.next();
            pipe.setX(pipe.getX() + difficulty.getPipeSpeed());

            if (pipe.isOffScreen()) {
                rootPane.getChildren().remove(pipe.getView());
                iterator.remove();
            }
        }
    }

    private void detectCollisions() {
        for (Pipe pipe : pipes) {
            if (CollisionEngine.checkCollision(bird, pipe)) {
                stopGame();
                break;
            }
        }
    }

    private void updateScore() {
        for (Pipe pipe : pipes) {
            if (!pipe.isPassed() &&
                bird.getX() > pipe.getX() + pipe.getWidth()) {

                pipe.setPassed(true);
                score += GameConfig.SCORE_INCREMENT;
            }
        }
    }

    private void spawnPipes(long now) {
        if (now - lastPipeSpawnTime >= difficulty.getPipeSpawnIntervalMs() * 1_000_000L) {
            int sizeBefore = pipes.size();
            Pipe.spawnPair(pipes, difficulty.getPipeGap());
            // Add newly spawned pipes to the scene
            for (int i = sizeBefore; i < pipes.size(); i++) {
                rootPane.getChildren().add(pipes.get(i).getView());
            }
            lastPipeSpawnTime = now;
        }
    }

    public void startGame() {
        running = true;
        score = 0;
        physicsEngine.reset();
        lastPipeSpawnTime = System.nanoTime(); // Initialize to current time to delay first spawn
        // Remove all pipes from scene before clearing
        for (Pipe pipe : pipes) {
            rootPane.getChildren().remove(pipe.getView());
        }
        pipes.clear();
        start();
    }

    public void stopGame() {
        running = false;
        stop();
        onGameOver.run();
    }

    public void flap() {
        physicsEngine.flap();
    }

    public double getScore() {
        return score;
    }
}
