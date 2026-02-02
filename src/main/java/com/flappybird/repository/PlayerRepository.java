package com.flappybird.repository;

import com.flappybird.config.DBConfig;
import com.flappybird.model.Player;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Logger;

public class PlayerRepository {

    private static final Logger LOGGER = Logger.getLogger(PlayerRepository.class.getName());
    
    private static final String INSERT_PLAYER =
            "INSERT INTO players(name) VALUES (?)";

    private static final String FIND_PLAYER =
            "SELECT name FROM players WHERE name = ?";

    public void save(Player player) {
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(INSERT_PLAYER)) {

            ps.setString(1, player.getName());
            int rowsAffected = ps.executeUpdate();
            if (rowsAffected > 0) {
                LOGGER.info("Player saved successfully: " + player.getName());
            }

        } catch (SQLException e) {
            // Distinguish between different error types
            if (e.getErrorCode() == 1062) {
                // Duplicate key - player already exists, this is OK
                LOGGER.fine("Player already exists: " + player.getName());
            } else {
                // Database connection or other error
                LOGGER.warning("Failed to save player '" + player.getName() + "': " + e.getMessage());
                DBConfig.resetConnectionStatus(); // Reset cache so we retry next time
            }
            // Don't throw - allow game to continue
        }
    }

    public boolean exists(String name) {
        try (Connection conn = DBConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(FIND_PLAYER)) {

            ps.setString(1, name);
            ResultSet rs = ps.executeQuery();
            boolean exists = rs.next();
            return exists;

        } catch (SQLException e) {
            LOGGER.warning("Failed to check if player exists: " + e.getMessage());
            DBConfig.resetConnectionStatus(); // Reset cache so we retry next time
            return false; // Assume doesn't exist if DB is down
        }
    }
}
