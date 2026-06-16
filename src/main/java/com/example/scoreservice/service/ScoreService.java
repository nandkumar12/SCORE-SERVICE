package com.example.scoreservice.service;

import com.example.scoreservice.model.Score;
import com.example.scoreservice.repository.ScoreRepository;

/**
 * Service layer for score operations.
 * Provides business logic for managing scores.
 */
public class ScoreService {

    private final ScoreRepository scoreRepository;

    public ScoreService() {
        this.scoreRepository = new ScoreRepository();
    }

    /**
     * Get score for a user
     */
    public Score getUserScore(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        return scoreRepository.getScore(userId);
    }

    /**
     * Create a new score entry
     */
    public Score createScore(String userId, Integer points, String description) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (points == null || points < 0) {
            throw new IllegalArgumentException("Points must be a non-negative number");
        }

        Score score = new Score(userId, points, description);
        scoreRepository.saveScore(score);
        return score;
    }

    /**
     * Update user's score
     */
    public Score updateUserScore(String userId, Integer newPoints) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (newPoints == null || newPoints < 0) {
            throw new IllegalArgumentException("Points must be a non-negative number");
        }

        Score score = scoreRepository.getScore(userId);
        if (score == null) {
            throw new RuntimeException("Score not found for user: " + userId);
        }

        scoreRepository.updateScore(userId, newPoints);
        return scoreRepository.getScore(userId);
    }

    /**
     * Delete user's score
     */
    public void deleteUserScore(String userId) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }

        if (!scoreRepository.scoreExists(userId)) {
            throw new RuntimeException("Score not found for user: " + userId);
        }

        scoreRepository.deleteScore(userId);
    }

    /**
     * Add points to existing score
     */
    public Score addPoints(String userId, Integer pointsToAdd) {
        if (userId == null || userId.trim().isEmpty()) {
            throw new IllegalArgumentException("User ID cannot be empty");
        }
        if (pointsToAdd == null || pointsToAdd < 0) {
            throw new IllegalArgumentException("Points must be a non-negative number");
        }

        Score score = scoreRepository.getScore(userId);
        if (score == null) {
            throw new RuntimeException("Score not found for user: " + userId);
        }

        Integer updatedPoints = score.getPoints() + pointsToAdd;
        scoreRepository.updateScore(userId, updatedPoints);
        return scoreRepository.getScore(userId);
    }

    /**
     * Check health of service
     */
    public String checkHealth() {
        // String timestamp = new java.time.LocalDateTime.now().format(
        //         java.time.format.DateTimeFormatter.ISO_DATE_TIME);
       // return "{\"status\": \"UP\", \"service\": \"score-service\", \"database\": \"DynamoDB\", \"timestamp\": \"" + timestamp + "\", \"version\": \"1.0.0\"}";
       return "date";
    }

}
