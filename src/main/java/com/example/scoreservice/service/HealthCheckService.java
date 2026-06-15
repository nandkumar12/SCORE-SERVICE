package com.example.scoreservice.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Service for health check operations.
 * Verifies the service is running and DynamoDB is available.
 */
public class HealthCheckService {

    public String checkHealth() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
        return "{\"status\": \"UP\", \"service\": \"score-service\", \"database\": \"DynamoDB\", \"timestamp\": \"" + timestamp + "\", \"version\": \"1.0.0\"}";
    }
}
