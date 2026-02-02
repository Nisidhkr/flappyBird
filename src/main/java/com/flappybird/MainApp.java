package com.flappybird;

import com.flappybird.config.DBConfig;
import com.flappybird.service.GameService;
import com.flappybird.ui.StartScreen;
import com.flappybird.util.SceneManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Flappy Bird FX");
        primaryStage.setResizable(false);

        // Test database connection on startup
        DBConfig.testConnectionOnStartup();

        SceneManager.init(primaryStage);

        GameService gameService = new GameService();
        Scene startScene = new StartScreen().create(gameService);

        SceneManager.switchScene(startScene);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
