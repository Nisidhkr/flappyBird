package com.flappybird.service;

import com.flappybird.config.Difficulty;
import com.flappybird.model.Player;
import com.flappybird.model.Score;

public class GameService {

    private final PlayerService playerService = new PlayerService();
    private final ScoreService scoreService = new ScoreService();

    private Player currentPlayer;
    private Difficulty currentDifficulty;

    public void startGame(String playerName, Difficulty difficulty) {
        this.currentPlayer = playerService.registerPlayer(playerName);
        this.currentDifficulty = difficulty;
    }

    public void endGame(double finalScore) {
        if (currentPlayer == null || currentDifficulty == null) return;

        Score score = new Score(
                currentPlayer.getName(),
                (int) finalScore,
                currentDifficulty
        );
        scoreService.recordScore(score);
    }
}
