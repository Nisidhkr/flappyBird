package com.flappybird.repository;

import com.flappybird.config.DBConfig;
import com.flappybird.model.Score;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

public class ScoreRepository {

    private static final Logger LOGGER = Logger.getLogger(ScoreRepository.class.getName());

    private static final String INSERT_SCORE =
            "INSERT INTO scores(player_name, score, difficulty, played_at) " +
            "VALUES (?, ?, ?, ?)";

    private static final String TOP_SCORES =
            "SELECT player_name, score, difficulty, played_at " +
            "FROM scores ORDER BY score DESC LIMIT ?";

    public void save(Score score) {
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_SCORE)) {

            ps.setString(1, score.getPlayerName());
            ps.setInt(2, score.getScore());
            ps.setString(3, score.getDifficulty().name());
            ps.setTimestamp(4, java.sql.Timestamp.valueOf(score.getPlayedAt()));
            int rowsAffected = ps.executeUpdate();
            
            if (rowsAffected > 0) {
                LOGGER.info("Score saved successfully: " + score.getPlayerName() + 
                           " - " + score.getScore() + " (" + score.getDifficulty() + ")");
            }

        } catch (SQLException e) {
            // Log but don't throw - allow game to continue
            LOGGER.warning("Failed to save score for '" + score.getPlayerName() + 
                          "' (Score: " + score.getScore() + "): " + e.getMessage());
            DBConfig.resetConnectionStatus(); // Reset cache so we retry next time
        }
    }

    public List<Score> fetchTopScores(int limit) {
        List<Score> scores = new ArrayList<>();

        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(TOP_SCORES)) {

            ps.setInt(1, limit);
            ResultSet rs = ps.executeQuery();

            int count = 0;
            while (rs.next()) {
                try {
                    scores.add(new Score(
                            rs.getString("player_name"),
                            rs.getInt("score"),
                            com.flappybird.config.Difficulty.valueOf(
                                    rs.getString("difficulty")
                            )
                    ));
                    count++;
                } catch (IllegalArgumentException e) {
                    LOGGER.warning("Invalid difficulty in database: " + rs.getString("difficulty"));
                }
            }
            
            if (count > 0) {
                LOGGER.info("Fetched " + count + " scores from leaderboard.");
            } else {
                LOGGER.info("Leaderboard is empty (no scores saved yet).");
            }
            
        } catch (SQLException e) {
            // Log but return empty list - allow game to continue
            LOGGER.warning("Failed to fetch leaderboard: " + e.getMessage());
            DBConfig.resetConnectionStatus(); // Reset cache so we retry next time
        }

        return scores;
    }
    
    public boolean isDatabaseAvailable() {
        return DBConfig.isDatabaseAvailable();
    }
}
