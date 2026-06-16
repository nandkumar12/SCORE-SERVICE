package com.example.scoreservice.lambda;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestStreamHandler;
import com.example.scoreservice.model.Score;
import com.example.scoreservice.service.HealthCheckService;
import com.example.scoreservice.service.ScoreService;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * AWS Lambda Handler for processing API Gateway requests.
 * This handler processes HTTP requests from API Gateway and returns HTTP responses.
 * Supports CRUD operations for scores stored in DynamoDB.
 */
public class StreamLambdaHandler implements RequestStreamHandler {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();
    private final HealthCheckService healthCheckService;
    private final ScoreService scoreService;

    public StreamLambdaHandler() {
        this.healthCheckService = new HealthCheckService();
        this.scoreService = new ScoreService();
    }

    @Override
    public void handleRequest(InputStream input, OutputStream output, Context context) throws IOException {
        context.getLogger().log("Received request in Lambda handler");

        try {
            // Parse the incoming request
            BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
            Map<String, Object> request = gson.fromJson(reader, Map.class);

            context.getLogger().log("Request: " + gson.toJson(request));

            // Extract path and method from API Gateway event
            String path = (String) request.get("path");
            String httpMethod = (String) request.get("httpMethod");
            String body = (String) request.get("body");

            // Route the request
            Map<String, Object> response = routeRequest(path, httpMethod, body, context);

            // Write response
            OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
            writer.write(gson.toJson(response));
            writer.flush();

        } catch (Exception e) {
            context.getLogger().log("Error processing request: " + e.getMessage());
            e.printStackTrace();
            writeErrorResponse(output, 500, "Internal Server Error", e.getMessage());
        }
    }

    private Map<String, Object> routeRequest(String path, String httpMethod, String body, Context context) {
        context.getLogger().log("Routing: " + httpMethod + " " + path);

        // Health check
        if ("/health".equals(path) && "GET".equals(httpMethod)) {
            return handleHealthCheck(context);
        }

        // Points endpoints
        if (path != null && path.startsWith("/api/points")) {
            if (path.equals("/api/points") && "GET".equals(httpMethod)) {
                return handleGetAllPoints(context);
            } else if (path.matches("/api/points/[^/]+$") && "GET".equals(httpMethod)) {
                String userId = extractUserId(path);
                return handleGetUserScore(userId, context);
            } else if (path.equals("/api/points") && "POST".equals(httpMethod)) {
                return handleCreateScore(body, context);
            } else if (path.matches("/api/points/[^/]+$") && "PUT".equals(httpMethod)) {
                String userId = extractUserId(path);
                return handleUpdateScore(userId, body, context);
            } else if (path.matches("/api/points/[^/]+/add$") && "POST".equals(httpMethod)) {
                String userId = extractUserIdFromAddPath(path);
                return handleAddPoints(userId, body, context);
            } else if (path.matches("/api/points/[^/]+$") && "DELETE".equals(httpMethod)) {
                String userId = extractUserId(path);
                return handleDeleteScore(userId, context);
            }
        }

        // Status endpoint
        if ("/status".equals(path) && "GET".equals(httpMethod)) {
            return handleStatus(context);
        }

        return createResponse(404, "Not Found", "{\"error\": \"Endpoint not found\"}");
    }

    private Map<String, Object> handleHealthCheck(Context context) {
        context.getLogger().log("Processing /health endpoint");
        String healthStatus = healthCheckService.checkHealth();
        return createResponse(200, "OK", healthStatus);
    }

    private Map<String, Object> handleGetAllPoints(Context context) {
        context.getLogger().log("Processing GET /api/points");
        String response = "{\"message\": \"Use /api/points/{userId} to get a specific user's points\"}";
        return createResponse(200, "OK", response);
    }

    private Map<String, Object> handleGetUserScore(String userId, Context context) {
        context.getLogger().log("Processing GET /api/points/" + userId);
        try {
            Score score = scoreService.getUserScore(userId);
            if (score == null) {
                return createResponse(404, "Not Found", "{\"error\": \"Score not found for user: " + userId + "\"}");
            }
            return createResponse(200, "OK", gson.toJson(score));
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            return createResponse(500, "Error", "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private Map<String, Object> handleCreateScore(String body, Context context) {
        context.getLogger().log("Processing POST /api/points");
        try {
            Map<String, Object> request = gson.fromJson(body, Map.class);
            String userId = (String) request.get("userId");
            Integer points = ((Number) request.get("points")).intValue();
            String description = (String) request.getOrDefault("description", "");

            Score score = scoreService.createScore(userId, points, description);
            String response = "{\"message\": \"Score created successfully\", \"data\": " + gson.toJson(score) + "}";
            return createResponse(201, "Created", response);
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            return createResponse(400, "Bad Request", "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private Map<String, Object> handleUpdateScore(String userId, String body, Context context) {
        context.getLogger().log("Processing PUT /api/points/" + userId);
        try {
            Map<String, Object> request = gson.fromJson(body, Map.class);
            Integer newPoints = ((Number) request.get("points")).intValue();

            Score score = scoreService.updateUserScore(userId, newPoints);
            String response = "{\"message\": \"Score updated successfully\", \"data\": " + gson.toJson(score) + "}";
            return createResponse(200, "OK", response);
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return createResponse(404, "Not Found", "{\"error\": \"" + e.getMessage() + "\"}");
            }
            return createResponse(500, "Error", "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private Map<String, Object> handleAddPoints(String userId, String body, Context context) {
        context.getLogger().log("Processing POST /api/points/" + userId + "/add");
        try {
            Map<String, Object> request = gson.fromJson(body, Map.class);
            Integer pointsToAdd = ((Number) request.get("pointsToAdd")).intValue();

            Score score = scoreService.addPoints(userId, pointsToAdd);
            String response = "{\"message\": \"Points added successfully\", \"data\": " + gson.toJson(score) + "}";
            return createResponse(200, "OK", response);
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return createResponse(404, "Not Found", "{\"error\": \"" + e.getMessage() + "\"}");
            }
            return createResponse(500, "Error", "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private Map<String, Object> handleDeleteScore(String userId, Context context) {
        context.getLogger().log("Processing DELETE /api/points/" + userId);
        try {
            scoreService.deleteUserScore(userId);
            String response = "{\"message\": \"Score deleted successfully for user: " + userId + "\"}";
            return createResponse(200, "OK", response);
        } catch (Exception e) {
            context.getLogger().log("Error: " + e.getMessage());
            if (e.getMessage().contains("not found")) {
                return createResponse(404, "Not Found", "{\"error\": \"" + e.getMessage() + "\"}");
            }
            return createResponse(500, "Error", "{\"error\": \"" + e.getMessage() + "\"}");
        }
    }

    private Map<String, Object> handleStatus(Context context) {
        context.getLogger().log("Processing /status endpoint");
        String response = "{\"message\": \"Score Service is running\", \"runtime\": \"Java 21\", \"framework\": \"Spring Boot 3.3.0\", \"database\": \"DynamoDB\"}";
        return createResponse(200, "OK", response);
    }

    private String extractUserId(String path) {
        // Extract userId from path like /api/points/user123
        String[] parts = path.split("/");
        return parts[parts.length - 1];
    }

    private String extractUserIdFromAddPath(String path) {
        // Extract userId from path like /api/points/user123/add
        String[] parts = path.split("/");
        return parts[parts.length - 2];
    }

    private Map<String, Object> createResponse(int statusCode, String status, String body) {
        Map<String, Object> response = new HashMap<>();
        response.put("statusCode", statusCode);

        Map<String, String> headers = new HashMap<>();
        headers.put("Content-Type", "application/json");
        headers.put("X-Custom-Header", "score-service");
        response.put("headers", headers);

        response.put("body", body);
        return response;
    }

    private void writeErrorResponse(OutputStream output, int statusCode, String message, String details) throws IOException {
        String errorBody = "{\"error\": \"" + message + "\", \"details\": \"" + details + "\"}";
        Map<String, Object> errorResponse = createResponse(statusCode, "Error", errorBody);
        OutputStreamWriter writer = new OutputStreamWriter(output, StandardCharsets.UTF_8);
        writer.write(gson.toJson(errorResponse));
        writer.flush();
    }
}
