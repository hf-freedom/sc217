package com.points.controller;

import com.points.dto.Result;
import com.points.entity.User;
import com.points.entity.Violation;
import com.points.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public Result<User> registerUser(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        return Result.success(userService.registerUser(username));
    }

    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable String id) {
        return Result.success(userService.getUserById(id));
    }

    @GetMapping
    public Result<List<User>> getAllUsers() {
        return Result.success(userService.getAllUsers());
    }

    @PostMapping("/violation")
    public Result<Void> deductPointsForViolation(@RequestBody Map<String, Object> params) {
        try {
            String userId = (String) params.get("userId");
            String taskId = (String) params.get("taskId");
            String reason = (String) params.get("reason");
            int points = (Integer) params.get("points");
            int credit = (Integer) params.get("credit");
            userService.deductPointsForViolation(userId, taskId, reason, points, credit);
            return Result.success();
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/leaderboard")
    public Result<List<User>> getLeaderboard() {
        return Result.success(userService.getLeaderboard());
    }

    @GetMapping("/{userId}/violations")
    public Result<List<Violation>> getUserViolations(@PathVariable String userId) {
        return Result.success(userService.getUserViolations(userId));
    }
}
