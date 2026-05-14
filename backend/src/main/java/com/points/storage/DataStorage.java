package com.points.storage;

import com.points.entity.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DataStorage {
    public static final Map<String, Task> TASK_MAP = new ConcurrentHashMap<>();
    public static final Map<String, User> USER_MAP = new ConcurrentHashMap<>();
    public static final Map<String, Submission> SUBMISSION_MAP = new ConcurrentHashMap<>();
    public static final Map<String, PointsRecord> POINTS_RECORD_MAP = new ConcurrentHashMap<>();
    public static final Map<String, Violation> VIOLATION_MAP = new ConcurrentHashMap<>();
    public static final Map<String, List<String>> USER_TASK_MAP = new ConcurrentHashMap<>();

    public static List<Task> getTasksByUserId(String userId) {
        List<String> taskIds = USER_TASK_MAP.getOrDefault(userId, new ArrayList<>());
        List<Task> tasks = new ArrayList<>();
        for (String taskId : taskIds) {
            Task task = TASK_MAP.get(taskId);
            if (task != null) {
                tasks.add(task);
            }
        }
        return tasks;
    }

    public static void addUserTask(String userId, String taskId) {
        USER_TASK_MAP.computeIfAbsent(userId, k -> new ArrayList<>()).add(taskId);
    }

    public static boolean hasUserTakenTask(String userId, String taskId) {
        List<String> taskIds = USER_TASK_MAP.get(userId);
        return taskIds != null && taskIds.contains(taskId);
    }
}
