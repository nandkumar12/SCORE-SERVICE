package com.example.scoreservice.controller;

import com.example.scoreservice.model.Score;
import com.example.scoreservice.service.ScoreService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

/**
 * REST Controller for score/points endpoints.
 * Handles CRUD operations for user scores stored in DynamoDB.
 */
@RestController
@RequestMapping("/api")
public class PointsController {

    private final ScoreService scoreService;

    public PointsController() {
        this.scoreService = new ScoreService();
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "score-service");
        response.put("database", "DynamoDB");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        response.put("version", "1.0.0");
        response.put("environment", "spring-boot");
        return ResponseEntity.ok(response);
    }

    /**
     * Get all points (returns a message since we'd need to scan the table)
     */
    @GetMapping("/points")
    public ResponseEntity<Map<String, Object>> getPoints() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Use /api/points/{userId} to get a specific user's points");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        return ResponseEntity.ok(response);
    }

    /**
     * Get points for a specific user from DynamoDB
     */
    @GetMapping("/points/{userId}")
    public ResponseEntity<Object> getPointsByUserId(@PathVariable String userId) {
        try {
            Score score = scoreService.getUserScore(userId);
            if (score == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("Score not found for user: " + userId));
            }
            return ResponseEntity.ok(score);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error retrieving score: " + e.getMessage()));
        }
    }

    /**
     * Create a new score entry in DynamoDB
     */
    @PostMapping("/points")
    public ResponseEntity<Object> createScore(@RequestBody Map<String, Object> request) {
        try {
            String userId = (String) request.get("userId");
            Integer points = ((Number) request.get("points")).intValue();
            String description = (String) request.getOrDefault("description", "");

            Score score = scoreService.createScore(userId, points, description);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Score created successfully");
            response.put("data", score);
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid request: " + e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error creating score: " + e.getMessage()));
        }
    }

    /**
     * Update points for a user
     */
    @PutMapping("/points/{userId}")
    public ResponseEntity<Object> updateScore(@PathVariable String userId, @RequestBody Map<String, Object> request) {
        try {
            Integer newPoints = ((Number) request.get("points")).intValue();
            Score score = scoreService.updateUserScore(userId, newPoints);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Score updated successfully");
            response.put("data", score);
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid request: " + e.getMessage()));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error updating score: " + e.getMessage()));
        }
    }

    /**
     * Add points to a user's existing score
     */
    @PostMapping("/points/{userId}/add")
    public ResponseEntity<Object> addPoints(@PathVariable String userId, @RequestBody Map<String, Object> request) {
        try {
            Integer pointsToAdd = ((Number) request.get("pointsToAdd")).intValue();
            Score score = scoreService.addPoints(userId, pointsToAdd);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Points added successfully");
            response.put("data", score);
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(createErrorResponse("Invalid request: " + e.getMessage()));
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error adding points: " + e.getMessage()));
        }
    }

    /**
     * Delete score for a user
     */
    @DeleteMapping("/points/{userId}")
    public ResponseEntity<Object> deleteScore(@PathVariable String userId) {
        try {
            scoreService.deleteUserScore(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Score deleted successfully for user: " + userId);
            response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse(e.getMessage()));
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(createErrorResponse("Error deleting score: " + e.getMessage()));
        }
    }

    /**
     * Status endpoint for testing
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> status() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Score Service is running");
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        response.put("runtime", "Java 21");
        response.put("framework", "Spring Boot 3.3.0");
        response.put("database", "DynamoDB");
        return ResponseEntity.ok(response);
    }

    /**
     * Echo endpoint for testing
     */
    @PostMapping("/echo")
    public ResponseEntity<Map<String, Object>> echo(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        response.put("echo", request.get("message"));
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        return ResponseEntity.ok(response);
    }

    private Map<String, Object> createErrorResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", message);
        response.put("timestamp", LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME));
        return response;
    }
}
