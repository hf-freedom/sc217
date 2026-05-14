package com.points.service;

import com.points.entity.User;
import com.points.entity.Violation;
import com.points.enums.UserLevel;
import com.points.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class UserService {

    public User registerUser(String username) {
        User user = new User();
        user.setId(UUID.randomUUID().toString());
        user.setUsername(username);
        user.setAvailablePoints(0);
        user.setFrozenPoints(0);
        user.setTotalPoints(0);
        user.setLevel(UserLevel.BRONZE);
        user.setCreditScore(100);
        user.setCompletedTasks(0);
        user.setConsecutiveDays(0);
        DataStorage.USER_MAP.put(user.getId(), user);
        return user;
    }

    public User getUserById(String id) {
        return DataStorage.USER_MAP.get(id);
    }

    public List<User> getAllUsers() {
        return new ArrayList<>(DataStorage.USER_MAP.values());
    }

    public void deductPointsForViolation(String userId, String taskId, String reason, int points, int credit) {
        User user = DataStorage.USER_MAP.get(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setAvailablePoints(Math.max(0, user.getAvailablePoints() - points));
        user.setTotalPoints(Math.max(0, user.getTotalPoints() - points));
        user.setCreditScore(Math.max(0, user.getCreditScore() - credit));
        checkAndUpdateLevel(user);

        Violation violation = new Violation();
        violation.setId(UUID.randomUUID().toString());
        violation.setUserId(userId);
        violation.setTaskId(taskId);
        violation.setReason(reason);
        violation.setPointsDeducted(points);
        violation.setCreditDeducted(credit);
        violation.setCreateTime(LocalDateTime.now());
        DataStorage.VIOLATION_MAP.put(violation.getId(), violation);
    }

    public void checkAndUpdateLevel(User user) {
        UserLevel newLevel = UserLevel.getLevelByPoints(user.getTotalPoints());
        user.setLevel(newLevel);
    }

    public List<User> getLeaderboard() {
        List<User> users = new ArrayList<>(DataStorage.USER_MAP.values());
        users.sort(Comparator.comparingInt((User u) -> u.getAvailablePoints())
                .thenComparingInt(User::getCompletedTasks)
                .thenComparingInt(User::getConsecutiveDays)
                .reversed());
        return users;
    }

    public List<Violation> getUserViolations(String userId) {
        List<Violation> result = new ArrayList<>();
        for (Violation violation : DataStorage.VIOLATION_MAP.values()) {
            if (violation.getUserId().equals(userId)) {
                result.add(violation);
            }
        }
        return result;
    }
}
