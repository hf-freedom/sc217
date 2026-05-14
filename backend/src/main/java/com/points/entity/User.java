package com.points.entity;

import com.points.enums.UserLevel;

import java.time.LocalDate;

public class User {
    private String id;
    private String username;
    private int availablePoints;
    private int frozenPoints;
    private int totalPoints;
    private UserLevel level;
    private int creditScore;
    private int completedTasks;
    private int consecutiveDays;
    private LocalDate lastTaskDate;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public int getAvailablePoints() { return availablePoints; }
    public void setAvailablePoints(int availablePoints) { this.availablePoints = availablePoints; }
    public int getFrozenPoints() { return frozenPoints; }
    public void setFrozenPoints(int frozenPoints) { this.frozenPoints = frozenPoints; }
    public int getTotalPoints() { return totalPoints; }
    public void setTotalPoints(int totalPoints) { this.totalPoints = totalPoints; }
    public UserLevel getLevel() { return level; }
    public void setLevel(UserLevel level) { this.level = level; }
    public int getCreditScore() { return creditScore; }
    public void setCreditScore(int creditScore) { this.creditScore = creditScore; }
    public int getCompletedTasks() { return completedTasks; }
    public void setCompletedTasks(int completedTasks) { this.completedTasks = completedTasks; }
    public int getConsecutiveDays() { return consecutiveDays; }
    public void setConsecutiveDays(int consecutiveDays) { this.consecutiveDays = consecutiveDays; }
    public LocalDate getLastTaskDate() { return lastTaskDate; }
    public void setLastTaskDate(LocalDate lastTaskDate) { this.lastTaskDate = lastTaskDate; }
}
