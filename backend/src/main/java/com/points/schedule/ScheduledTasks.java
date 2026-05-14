package com.points.schedule;

import com.points.entity.PointsRecord;
import com.points.entity.Task;
import com.points.entity.User;
import com.points.enums.TaskStatus;
import com.points.enums.TaskType;
import com.points.storage.DataStorage;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class ScheduledTasks {

    @Scheduled(cron = "0 0 0 * * ?")
    public void settleFrozenPoints() {
        for (PointsRecord record : DataStorage.POINTS_RECORD_MAP.values()) {
            if (record.isFrozen()) {
                User user = DataStorage.USER_MAP.get(record.getUserId());
                if (user != null) {
                    int points = record.getPoints();
                    user.setFrozenPoints(user.getFrozenPoints() - points);
                    user.setAvailablePoints(user.getAvailablePoints() + points);
                    user.setTotalPoints(user.getTotalPoints() + points);
                    
                    record.setFrozen(false);
                    record.setSettleTime(LocalDateTime.now());
                    
                    checkLevelUpgrade(user);
                }
            }
        }
    }

    @Scheduled(cron = "0 0 * * * ?")
    public void checkExpiredTasks() {
        LocalDateTime now = LocalDateTime.now();
        for (Task task : DataStorage.TASK_MAP.values()) {
            if (task.getType() == TaskType.TIME_LIMITED 
                    && task.getDeadline() != null 
                    && now.isAfter(task.getDeadline())
                    && task.getStatus() != TaskStatus.COMPLETED
                    && task.getStatus() != TaskStatus.EXPIRED) {
                task.setStatus(TaskStatus.EXPIRED);
            }
        }
    }

    private void checkLevelUpgrade(User user) {
        com.points.enums.UserLevel currentLevel = user.getLevel();
        com.points.enums.UserLevel newLevel = com.points.enums.UserLevel.getLevelByPoints(user.getTotalPoints());
        if (newLevel.getLevel() > currentLevel.getLevel()) {
            user.setLevel(newLevel);
        }
    }
}
