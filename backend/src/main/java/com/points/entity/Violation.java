package com.points.entity;

import java.time.LocalDateTime;

public class Violation {
    private String id;
    private String userId;
    private String taskId;
    private String reason;
    private int pointsDeducted;
    private int creditDeducted;
    private LocalDateTime createTime;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public int getPointsDeducted() { return pointsDeducted; }
    public void setPointsDeducted(int pointsDeducted) { this.pointsDeducted = pointsDeducted; }
    public int getCreditDeducted() { return creditDeducted; }
    public void setCreditDeducted(int creditDeducted) { this.creditDeducted = creditDeducted; }
    public LocalDateTime getCreateTime() { return createTime; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
