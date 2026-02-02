package com.flappybird.ui;

import com.flappybird.config.Difficulty;
import com.flappybird.config.GameConfig;
import com.flappybird.engine.GameLoop;
import com.flappybird.model.Bird;
import com.flappybird.model.Pipe;
import com.flappybird.service.GameService;
import com.flappybird.util.ImageLoader;
import com.flappybird.util.SceneManager;
import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class GameScreen {

    private static final Logger LOGGER = Logger.getLogger(GameScreen.class.getName());
    private GameLoop loop;
    private Label scoreLabel;
    private PauseOverlay pauseOverlay;
    private boolean isPaused = false;

    public Scene create(GameService gameService, Difficulty difficulty) {

        Pane root = new Pane();
        root.setPrefSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);

        // Add background image
        Image bgImage = ImageLoader.loadOrNull(GameConfig.IMAGE_PATH + "background.png");
        if (bgImage != null) {
            ImageView bgView = new ImageView(bgImage);
            bgView.setFitWidth(GameConfig.WINDOW_WIDTH);
            bgView.setFitHeight(GameConfig.WINDOW_HEIGHT);
            bgView.setX(0);
            bgView.setY(0);
            root.getChildren().add(bgView);
        } else {
            LOGGER.warning("Background image not found, using default color");
            root.setStyle("-fx-background-color: #87CEEB;");
        }

        Bird bird = new Bird(80, GameConfig.WINDOW_HEIGHT / 2.0);
        List<Pipe> pipes = new ArrayList<>();

        root.getChildren().add(bird.getView());

        // Create score HUD
        scoreLabel = new Label("0");
        scoreLabel.getStyleClass().add("label-hud");
        scoreLabel.setLayoutX(GameConfig.WINDOW_WIDTH / 2.0 - 50);
        scoreLabel.setLayoutY(30);
        root.getChildren().add(scoreLabel);

        // Create pause button
        Button pauseButton = new Button("⏸");
        pauseButton.getStyleClass().add("btn-pause");
        pauseButton.setLayoutX(GameConfig.WINDOW_WIDTH - 80);
        pauseButton.setLayoutY(20);
        pauseButton.setPrefWidth(60);
        pauseButton.setPrefHeight(35);
        
        // Create pause overlay
        pauseOverlay = new PauseOverlay(() -> {
            if (loop != null && isPaused) {
                // Resume the game loop
                loop.start();
                isPaused = false;
            }
        });
        pauseOverlay.setPrefSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        
        StackPane overlayContainer = new StackPane();
        overlayContainer.getChildren().addAll(root, pauseOverlay);
        
        root.getChildren().add(pauseButton);

        loop = new GameLoop(
                bird,
                pipes,
                difficulty,
                root,
                () -> {
                    gameService.endGame(loop.getScore());
                    SceneManager.switchScene(
                            new GameOverScreen().create(loop.getScore())
                    );
                }
        );

        // Update score label periodically
        javafx.animation.AnimationTimer scoreUpdater = new javafx.animation.AnimationTimer() {
            @Override
            public void handle(long now) {
                if (loop != null && !isPaused) {
                    scoreLabel.setText(String.valueOf((int) loop.getScore()));
                }
            }
        };
        scoreUpdater.start();

        // Pause button handler
        pauseButton.setOnAction(e -> {
            if (!isPaused && loop != null) {
                loop.stop();
                isPaused = true;
                pauseOverlay.setVisible(true);
                FadeTransition fadeIn = new FadeTransition(Duration.millis(200), pauseOverlay);
                fadeIn.setFromValue(0);
                fadeIn.setToValue(1);
                fadeIn.play();
            }
        });

        // Set up input handlers
        root.setOnMouseClicked(e -> {
            if (loop != null && !isPaused) {
                loop.flap();
            }
        });

        loop.startGame();

        Scene scene = new Scene(overlayContainer, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/theme.css").toExternalForm());
        
        scene.setOnKeyPressed(e -> {
            if (loop != null && !isPaused) {
                loop.flap();
            }
        });

        // Request focus so keyboard input works
        root.requestFocus();

        return scene;
    }
}
