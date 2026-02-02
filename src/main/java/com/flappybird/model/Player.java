package com.flappybird.model;

public class Player {

    private final String name;

    public Player(String name) {
        this.name = name == null || name.isBlank() ? "Guest" : name.trim();
    }

    public String getName() {
        return name;
    }
}
