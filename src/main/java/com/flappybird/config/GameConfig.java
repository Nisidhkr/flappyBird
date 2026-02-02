package com.flappybird.config;

public final class GameConfig {

    private GameConfig() {
        throw new UnsupportedOperationException("Utility class");
    }

    /* Window */
    public static final int WINDOW_WIDTH = 360;
    public static final int WINDOW_HEIGHT = 640;
    public static final String WINDOW_TITLE = "Flappy Bird FX";

    /* Bird */
    public static final double BIRD_WIDTH = 42;
    public static final double BIRD_HEIGHT = 30;
    public static final double BIRD_FLAP_STRENGTH = -9.5;
    public static final double BIRD_MAX_FALL_SPEED = 12;

    /* Pipes */
    public static final double PIPE_WIDTH = 64;
    public static final double PIPE_HEIGHT = 512;
    public static final double PIPE_MIN_Y_OFFSET = -220;
    public static final double PIPE_MAX_Y_OFFSET = -80;

    /* Game */
    public static final int FPS = 60;
    public static final double SCORE_INCREMENT = 0.5;

    /* Assets */
    public static final String IMAGE_PATH = "/images/";
    public static final String SOUND_PATH = "/sounds/";

    /* UI */
    public static final String FONT_FAMILY = "Arial";
    public static final int SCORE_FONT_SIZE = 32;
}
