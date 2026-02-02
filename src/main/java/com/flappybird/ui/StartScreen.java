package com.flappybird.ui;

import com.flappybird.config.Difficulty;
import com.flappybird.config.GameConfig;
import com.flappybird.service.GameService;
import com.flappybird.util.ImageLoader;
import com.flappybird.util.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class StartScreen {

    public Scene create(GameService gameService) {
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
        VBox glassCard = new VBox(25);
        glassCard.setAlignment(Pos.CENTER);
        glassCard.setPadding(new Insets(40, 30, 40, 30));
        glassCard.getStyleClass().add("glass-card");
        glassCard.setMaxWidth(320);
        glassCard.setMaxHeight(500);

        // Title
        Label titleLabel = new Label("FLAPPY BIRD");
        titleLabel.getStyleClass().add("title-large");

        // Player name input
        TextField nameField = new TextField();
        nameField.setPromptText("Enter player name");
        nameField.getStyleClass().add("input-field");
        nameField.setMaxWidth(250);
        nameField.setPrefHeight(45);

        // Difficulty selector
        ComboBox<Difficulty> difficultyBox = new ComboBox<>();
        difficultyBox.getItems().addAll(Difficulty.values());
        difficultyBox.setValue(Difficulty.MEDIUM);
        difficultyBox.getStyleClass().add("combo-box");
        difficultyBox.setMaxWidth(250);
        difficultyBox.setPrefHeight(45);

        // Start button
        Button startBtn = new Button("START GAME");
        startBtn.getStyleClass().add("btn-primary");
        startBtn.setMaxWidth(250);
        startBtn.setPrefHeight(50);

        glassCard.getChildren().addAll(titleLabel, nameField, difficultyBox, startBtn);
        root.getChildren().add(glassCard);

        // Event handlers
        startBtn.setOnAction(e -> {
            gameService.startGame(
                    nameField.getText(),
                    difficultyBox.getValue()
            );
            SceneManager.switchScene(
                    new GameScreen().create(gameService, difficultyBox.getValue())
            );
        });

        Scene scene = new Scene(root, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/theme.css").toExternalForm());
        
        return scene;
    }
}
