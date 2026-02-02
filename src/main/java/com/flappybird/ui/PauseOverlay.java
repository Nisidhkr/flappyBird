package com.flappybird.ui;

import javafx.animation.FadeTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class PauseOverlay extends StackPane {

    public PauseOverlay(Runnable onResume) {
        // Dark overlay background
        getStyleClass().add("overlay-dark");
        
        // Glass panel container
        VBox glassPanel = new VBox(20);
        glassPanel.getStyleClass().add("glass-panel");
        glassPanel.setAlignment(Pos.CENTER);
        glassPanel.setMaxWidth(280);
        glassPanel.setPadding(new Insets(40, 30, 40, 30));

        // Pause title
        Label pauseTitle = new Label("PAUSED");
        pauseTitle.getStyleClass().add("title-medium");

        // Resume button
        Button resume = new Button("RESUME");
        resume.getStyleClass().add("btn-primary");
        resume.setPrefWidth(200);
        resume.setPrefHeight(45);
        
        resume.setOnAction(e -> {
            FadeTransition fadeOut = new FadeTransition(Duration.millis(200), this);
            fadeOut.setFromValue(1);
            fadeOut.setToValue(0);
            fadeOut.setOnFinished(event -> {
                setVisible(false);
                onResume.run();
            });
            fadeOut.play();
        });

        glassPanel.getChildren().addAll(pauseTitle, resume);
        getChildren().add(glassPanel);
        setVisible(false);
        setOpacity(0);
    }
}
