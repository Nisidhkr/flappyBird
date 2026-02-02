package com.flappybird.ui;

import com.flappybird.config.GameConfig;
import com.flappybird.service.GameService;
import com.flappybird.util.ImageLoader;
import com.flappybird.util.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class GameOverScreen {

    public Scene create(double score) {
        // Create root with background
        StackPane root = new StackPane();
        root.setPrefSize(GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        
        // Add background image
        Image bgImage = ImageLoader.loadOrNull(GameConfig.IMAGE_PATH + "background.png");
        if (bgImage != null) {
            ImageView bgView = new ImageView(bgImage);
            bgView.setFitWidth(GameConfig.WINDOW_WIDTH);
            bgView.setFitHeight(GameConfig.WINDOW_HEIGHT);
            root.getChildren().add(bgView);
        } else {
            root.setStyle("-fx-background-color: linear-gradient(to bottom, #87CEEB 0%, #98D8E8 100%);");
        }

        // Create glass card container
        VBox glassCard = new VBox(30);
        glassCard.setAlignment(Pos.CENTER);
        glassCard.setPadding(new Insets(50, 30, 50, 30));
        glassCard.getStyleClass().add("glass-panel");
        glassCard.setMaxWidth(320);
        glassCard.setMaxHeight(500);

        // Game Over title
        Label gameOverLabel = new Label("GAME OVER");
        gameOverLabel.getStyleClass().add("title-medium");

        // Score display
        Label scoreLabel = new Label("SCORE");
        scoreLabel.getStyleClass().add("title-small");
        
        Label scoreValue = new Label(String.valueOf((int) score));
        scoreValue.getStyleClass().add("label-score");

        // Buttons
        Button retry = new Button("PLAY AGAIN");
        retry.getStyleClass().add("btn-primary");
        retry.setPrefWidth(220);
        retry.setPrefHeight(50);
        
        Button leaderboard = new Button("LEADERBOARD");
        leaderboard.getStyleClass().add("btn-secondary");
        leaderboard.setPrefWidth(220);
        leaderboard.setPrefHeight(45);

        retry.setOnAction(e ->
                SceneManager.switchScene(
                        new StartScreen().create(new GameService())
                )
        );

        leaderboard.setOnAction(e ->
                SceneManager.switchScene(
                        new LeaderboardScreen().create()
                )
        );

        glassCard.getChildren().addAll(
                gameOverLabel,
                scoreLabel,
                scoreValue,
                retry,
                leaderboard
        );
        
        root.getChildren().add(glassCard);

        Scene scene = new Scene(root, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/theme.css").toExternalForm());
        
        return scene;
    }
}
