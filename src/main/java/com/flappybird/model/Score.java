package com.flappybird.model;

import com.flappybird.config.Difficulty;

import java.time.LocalDateTime;

public class Score {

    private final String playerName;
    private final int score;
    private final Difficulty difficulty;
    private final LocalDateTime playedAt;

    public Score(String playerName, int score, Difficulty difficulty) {
        this.playerName = playerName;
        this.score = score;
        this.difficulty = difficulty;
        this.playedAt = LocalDateTime.now();
    }

    public String getPlayerName() {
        return playerName;
    }

    public int getScore() {
        return score;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public LocalDateTime getPlayedAt() {
        return playedAt;
    }
}
