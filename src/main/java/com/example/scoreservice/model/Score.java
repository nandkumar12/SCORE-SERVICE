package com.example.scoreservice.model;

import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbBean;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbPartitionKey;
import software.amazon.awssdk.enhanced.dynamodb.mapper.annotations.DynamoDbAttribute;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * DynamoDB model for Score entity.
 * Represents a user's score/points in the system.
 */
@DynamoDbBean
public class Score {

    private String userId;
    private Integer points;
    private String description;
    private String createdAt;
    private String updatedAt;

    public Score() {
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
        this.updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    }

    public Score(String userId, Integer points, String description) {
        this.userId = userId;
        this.points = points;
        this.description = description;
        this.createdAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
        this.updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    }

    @DynamoDbPartitionKey
    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    @DynamoDbAttribute("Points")
    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
        this.updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    }

    @DynamoDbAttribute("Description")
    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.updatedAt = LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME);
    }

    @DynamoDbAttribute("CreatedAt")
    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }

    @DynamoDbAttribute("UpdatedAt")
    public String getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(String updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public String toString() {
        return "Score{" +
                "userId='" + userId + '\'' +
                ", points=" + points +
                ", description='" + description + '\'' +
                ", createdAt='" + createdAt + '\'' +
                ", updatedAt='" + updatedAt + '\'' +
                '}';
    }
}
