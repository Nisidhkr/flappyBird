package com.flappybird.service;

import com.flappybird.model.Player;
import com.flappybird.repository.PlayerRepository;

public class PlayerService {

    private final PlayerRepository repository = new PlayerRepository();

    public Player registerPlayer(String name) {
        Player player = new Player(name);

        if (!repository.exists(player.getName())) {
            repository.save(player);
        }
        return player;
    }
}
