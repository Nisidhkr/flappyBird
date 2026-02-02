package com.flappybird.config;

public enum Difficulty {

    EASY(
            "Easy",
            -2.5,
            0.45,
            200,
            1800
    ),

    MEDIUM(
            "Medium",
            -3.5,
            0.60,
            160,
            1400
    ),

    HARD(
            "Hard",
            -4.8,
            0.75,
            120,
            1100
    );

    private final String label;
    private final double pipeSpeed;
    private final double gravity;
    private final int pipeGap;
    private final int pipeSpawnIntervalMs;

    Difficulty(
            String label,
            double pipeSpeed,
            double gravity,
            int pipeGap,
            int pipeSpawnIntervalMs
    ) {
        this.label = label;
        this.pipeSpeed = pipeSpeed;
        this.gravity = gravity;
        this.pipeGap = pipeGap;
        this.pipeSpawnIntervalMs = pipeSpawnIntervalMs;
    }

    public String getLabel() {
        return label;
    }

    public double getPipeSpeed() {
        return pipeSpeed;
    }

    public double getGravity() {
        return gravity;
    }

    public int getPipeGap() {
        return pipeGap;
    }

    public int getPipeSpawnIntervalMs() {
        return pipeSpawnIntervalMs;
    }

    @Override
    public String toString() {
        return label;
    }
}
