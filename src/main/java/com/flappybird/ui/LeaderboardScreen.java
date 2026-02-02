package com.flappybird.ui;

import com.flappybird.config.Difficulty;
import com.flappybird.config.GameConfig;
import com.flappybird.model.Score;
import com.flappybird.repository.ScoreRepository;
import com.flappybird.service.GameService;
import com.flappybird.service.ScoreService;
import com.flappybird.util.ImageLoader;
import com.flappybird.util.SceneManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Callback;

import java.util.List;

public class LeaderboardScreen {

    public Scene create() {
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

        // Always create fresh service to ensure we get latest data
        ScoreService service = new ScoreService();
        ScoreRepository repository = new ScoreRepository();
        
        // Create glass card container
        VBox glassCard = new VBox(20);
        glassCard.setAlignment(Pos.CENTER);
        glassCard.setPadding(new Insets(30, 20, 30, 20));
        glassCard.getStyleClass().add("glass-card");
        glassCard.setMaxWidth(340);
        glassCard.setMaxHeight(580);

        Label titleLabel = new Label("LEADERBOARD");
        titleLabel.getStyleClass().add("title-medium");

        Label statusLabel = new Label();
        
        ListView<Score> list = new ListView<>();
        list.setPrefHeight(350);
        list.setPrefWidth(300);
        list.getStyleClass().add("list-view");
        
        // Custom cell factory for styled entries
        list.setCellFactory(new Callback<ListView<Score>, ListCell<Score>>() {
            @Override
            public ListCell<Score> call(ListView<Score> param) {
                return new ListCell<Score>() {
                    private int rank = 1;
                    
                    @Override
                    protected void updateItem(Score score, boolean empty) {
                        super.updateItem(score, empty);
                        if (empty || score == null) {
                            setText(null);
                            setGraphic(null);
                        } else {
                            HBox cellContent = new HBox(10);
                            cellContent.setAlignment(Pos.CENTER_LEFT);
                            cellContent.setPadding(new Insets(5, 10, 5, 10));
                            
                            int currentRank = list.getItems().indexOf(score) + 1;
                            Label rankLabel = new Label(currentRank + ".");
                            rankLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-min-width: 30px;");
                            
                            Label nameLabel = new Label(score.getPlayerName());
                            nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #FFFFFF; -fx-font-weight: 600;");
                            nameLabel.setPrefWidth(120);
                            
                            Label scoreLabel = new Label(String.valueOf(score.getScore()));
                            scoreLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #FFFFFF; -fx-min-width: 50px;");
                            
                            Label difficultyBadge = new Label(score.getDifficulty().toString());
                            Difficulty diff = score.getDifficulty();
                            if (diff == Difficulty.EASY) {
                                difficultyBadge.getStyleClass().add("badge-easy");
                            } else if (diff == Difficulty.MEDIUM) {
                                difficultyBadge.getStyleClass().add("badge-medium");
                            } else {
                                difficultyBadge.getStyleClass().add("badge-hard");
                            }
                            
                            cellContent.getChildren().addAll(rankLabel, nameLabel, scoreLabel, difficultyBadge);
                            setGraphic(cellContent);
                            setText(null);
                        }
                    }
                };
            }
        });

        // Check database availability
        boolean dbAvailable = repository.isDatabaseAvailable();
        
        // Fetch scores (this will be done on JavaFX thread)
        List<Score> scores = service.getTopScores(10);
        
        // Clear and populate list (ensuring we're on JavaFX thread)
        list.getItems().clear();
        
        if (!dbAvailable) {
            statusLabel.setText("⚠ Database unavailable");
            statusLabel.getStyleClass().add("status-warning");
            // Show message in list
            Label dbMessage = new Label("Cannot connect to database.\nScores cannot be saved or retrieved.\n\nPlease check MySQL connection.");
            dbMessage.setStyle("-fx-text-fill: #FF9800; -fx-font-size: 14px; -fx-alignment: center; -fx-padding: 20px;");
            dbMessage.setWrapText(true);
            list.setPlaceholder(dbMessage);
        } else if (scores.isEmpty()) {
            statusLabel.setText("No scores yet");
            statusLabel.getStyleClass().add("status-info");
            // Show message in list
            Label emptyMessage = new Label("No scores saved yet.\n\nBe the first to set a high score!");
            emptyMessage.setStyle("-fx-text-fill: #FFFFFF; -fx-font-size: 14px; -fx-alignment: center; -fx-padding: 20px;");
            emptyMessage.setWrapText(true);
            list.setPlaceholder(emptyMessage);
        } else {
            statusLabel.setText("Top " + scores.size() + " scores");
            statusLabel.getStyleClass().add("status-success");
            list.getItems().addAll(scores);
        }

        Button back = new Button("BACK");
        back.getStyleClass().add("btn-secondary");
        back.setPrefWidth(200);
        back.setPrefHeight(40);
        
        back.setOnAction(e ->
                SceneManager.switchScene(
                        new StartScreen().create(new GameService())
                )
        );

        Button refreshButton = new Button("REFRESH");
        refreshButton.getStyleClass().add("btn-secondary");
        refreshButton.setPrefWidth(200);
        refreshButton.setPrefHeight(40);
        
        refreshButton.setOnAction(e -> {
            // Refresh the leaderboard by creating a new scene
            SceneManager.switchScene(create());
        });

        glassCard.getChildren().addAll(
                titleLabel,
                statusLabel,
                list,
                refreshButton,
                back
        );
        
        root.getChildren().add(glassCard);

        Scene scene = new Scene(root, GameConfig.WINDOW_WIDTH, GameConfig.WINDOW_HEIGHT);
        scene.getStylesheets().add(getClass().getResource("/css/theme.css").toExternalForm());
        
        return scene;
    }
}
