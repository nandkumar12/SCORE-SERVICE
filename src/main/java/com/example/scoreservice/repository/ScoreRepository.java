package com.example.scoreservice.repository;

import com.example.scoreservice.model.Score;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedClient;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbTable;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.dynamodb.DynamoDbClient;

/**
 * Repository for DynamoDB operations on Score entity.
 * Handles CRUD operations for scores stored in DynamoDB.
 */
public class ScoreRepository {

    private final DynamoDbTable<Score> scoreTable;
    private final DynamoDbClient dynamoDbClient;

    public ScoreRepository() {
        // Initialize DynamoDB client
        this.dynamoDbClient = DynamoDbClient.builder()
                .region(Region.US_EAST_1)
                .build();

        // Initialize Enhanced client
        DynamoDbEnhancedClient enhancedClient = DynamoDbEnhancedClient.builder()
                .dynamoDbClient(dynamoDbClient)
                .build();

        // Get table reference
        this.scoreTable = enhancedClient.table("scores", TableSchema.fromClass(Score.class));
    }

    /**
     * Get a score by user ID
     */
    public Score getScore(String userId) {
        try {
            return scoreTable.getItem(r -> r.key(k -> k.partitionValue(userId)));
        } catch (Exception e) {
            System.err.println("Error getting score for user: " + userId + ", Error: " + e.getMessage());
            return null;
        }
    }

    /**
     * Create or update a score
     */
    public void saveScore(Score score) {
        try {
            scoreTable.putItem(score);
            System.out.println("Score saved for user: " + score.getUserId());
        } catch (Exception e) {
            System.err.println("Error saving score: " + e.getMessage());
            throw new RuntimeException("Failed to save score", e);
        }
    }

    /**
     * Update points for a user
     */
    public void updateScore(String userId, Integer newPoints) {
        try {
            Score score = getScore(userId);
            if (score != null) {
                score.setPoints(newPoints);
                saveScore(score);
            } else {
                throw new RuntimeException("Score not found for user: " + userId);
            }
        } catch (Exception e) {
            System.err.println("Error updating score: " + e.getMessage());
            throw new RuntimeException("Failed to update score", e);
        }
    }

    /**
     * Delete a score by user ID
     */
    public void deleteScore(String userId) {
        try {
            scoreTable.deleteItem(r -> r.key(k -> k.partitionValue(userId)));
            System.out.println("Score deleted for user: " + userId);
        } catch (Exception e) {
            System.err.println("Error deleting score: " + e.getMessage());
            throw new RuntimeException("Failed to delete score", e);
        }
    }

    /**
     * Check if score exists for user
     */
    public boolean scoreExists(String userId) {
        return getScore(userId) != null;
    }

    /**
     * Close the DynamoDB client
     */
    public void close() {
        if (dynamoDbClient != null) {
            dynamoDbClient.close();
        }
    }
}
