package com.flappybird.service;

import com.flappybird.model.Score;
import com.flappybird.repository.ScoreRepository;

import java.util.List;

public class ScoreService {

    private final ScoreRepository repository = new ScoreRepository();

    public void recordScore(Score score) {
        repository.save(score);
    }

    public List<Score> getTopScores(int limit) {
        return repository.fetchTopScores(limit);
    }
}
