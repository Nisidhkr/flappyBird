package com.flappybird.util;

import javafx.scene.media.AudioClip;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public final class SoundManager {

    private static final Logger LOGGER = Logger.getLogger(SoundManager.class.getName());
    private static final Map<String, AudioClip> SOUNDS = new HashMap<>();
    private static boolean soundEnabled = true;

    private SoundManager() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static void play(String path) {
        if (!soundEnabled) {
            return;
        }

        try {
            AudioClip clip = SOUNDS.computeIfAbsent(path, p -> {
                URL resource = SoundManager.class.getResource(p);
                if (resource == null) {
                    LOGGER.warning("Sound file not found: " + p);
                    return null;
                }
                try {
                    return new AudioClip(resource.toExternalForm());
                } catch (Exception e) {
                    LOGGER.warning("Failed to load sound " + p + ": " + e.getMessage());
                    return null;
                }
            });

            if (clip != null) {
                clip.play();
            }
        } catch (Exception e) {
            LOGGER.warning("Error playing sound " + path + ": " + e.getMessage());
            // Disable sound on persistent errors
            soundEnabled = false;
        }
    }

    public static void setSoundEnabled(boolean enabled) {
        soundEnabled = enabled;
    }

    public static boolean isSoundEnabled() {
        return soundEnabled;
    }
}
