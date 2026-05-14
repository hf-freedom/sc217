package com.points.controller;

import com.points.dto.Result;
import com.points.entity.Submission;
import com.points.entity.Task;
import com.points.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PostMapping("/publish")
    public Result<Task> publishTask(@RequestBody Task task) {
        try {
            return Result.success(taskService.publishTask(task));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping
    public Result<List<Task>> getAllTasks() {
        return Result.success(taskService.getAllTasks());
    }

    @GetMapping("/{id}")
    public Result<Task> getTaskById(@PathVariable String id) {
        return Result.success(taskService.getTaskById(id));
    }

    @PostMapping("/{id}/take")
    public Result<Task> takeTask(@PathVariable String id, @RequestBody Map<String, String> params) {
        try {
            String userId = params.get("userId");
            return Result.success(taskService.takeTask(id, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/submit")
    public Result<Submission> submitTask(@PathVariable String id, @RequestBody Map<String, String> params) {
        try {
            String userId = params.get("userId");
            String content = params.get("content");
            String proof = params.get("proof");
            return Result.success(taskService.submitTask(id, userId, content, proof));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/reviews/pending")
    public Result<List<Submission>> getPendingReviews() {
        return Result.success(taskService.getPendingReviews());
    }

    @PostMapping("/reviews/{submissionId}")
    public Result<Submission> reviewSubmission(
            @PathVariable String submissionId,
            @RequestBody Map<String, Object> params) {
        try {
            boolean approved = (Boolean) params.get("approved");
            String comment = (String) params.get("comment");
            String reviewerId = (String) params.get("reviewerId");
            return Result.success(taskService.reviewSubmission(submissionId, approved, comment, reviewerId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/submissions/{userId}")
    public Result<List<Submission>> getUserSubmissions(@PathVariable String userId) {
        return Result.success(taskService.getUserSubmissions(userId));
    }
}
