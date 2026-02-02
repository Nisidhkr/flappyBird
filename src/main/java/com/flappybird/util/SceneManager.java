package com.flappybird.util;

import javafx.scene.Scene;
import javafx.stage.Stage;

public final class SceneManager {

    private static Stage stage;

    private SceneManager() {}

    public static void init(Stage primaryStage) {
        stage = primaryStage;
    }

    public static void switchScene(Scene scene) {
        stage.setScene(scene);
        stage.show();
    }
}
