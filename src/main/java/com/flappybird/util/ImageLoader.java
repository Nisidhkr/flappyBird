package com.flappybird.util;

import javafx.scene.image.Image;

import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

public final class ImageLoader {

    private static final Logger LOGGER = Logger.getLogger(ImageLoader.class.getName());
    private static final Map<String, Image> CACHE = new HashMap<>();

    private ImageLoader() {
        throw new UnsupportedOperationException("Utility class");
    }

    public static Image load(String path) {
        return CACHE.computeIfAbsent(path, p -> {
            URL resource = ImageLoader.class.getResource(p);
            if (resource == null) {
                String errorMsg = "Image resource not found: " + p;
                LOGGER.severe(errorMsg);
                throw new IllegalArgumentException(errorMsg);
            }
            
            try {
                Image img = new Image(resource.toExternalForm());
                if (img.isError()) {
                    String errorMsg = "Failed to load image: " + p;
                    LOGGER.severe(errorMsg);
                    throw new IllegalStateException(errorMsg);
                }
                return img;
            } catch (Exception e) {
                String errorMsg = "Error loading image " + p + ": " + e.getMessage();
                LOGGER.severe(errorMsg);
                throw new IllegalStateException(errorMsg, e);
            }
        });
    }

    public static Image loadOrNull(String path) {
        try {
            URL resource = ImageLoader.class.getResource(path);
            if (resource == null) {
                LOGGER.warning("Image resource not found: " + path);
                return null;
            }
            
            Image img = new Image(resource.toExternalForm());
            if (img.isError()) {
                LOGGER.warning("Failed to load image: " + path);
                return null;
            }
            return img;
        } catch (Exception e) {
            LOGGER.warning("Error loading image " + path + ": " + e.getMessage());
            return null;
        }
    }
}
