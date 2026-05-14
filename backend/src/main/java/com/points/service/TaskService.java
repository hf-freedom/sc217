package com.points.service;

import com.points.entity.Submission;
import com.points.entity.Task;
import com.points.entity.User;
import com.points.enums.ReviewStatus;
import com.points.enums.TaskStatus;
import com.points.enums.TaskType;
import com.points.enums.UserLevel;
import com.points.storage.DataStorage;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class TaskService {

    public Task publishTask(Task task) {
        task.setId(UUID.randomUUID().toString());
        task.setPublishTime(LocalDateTime.now());
        task.setStatus(TaskStatus.PUBLISHED);
        if (task.getParticipantIds() == null) {
            task.setParticipantIds(new ArrayList<>());
        }
        DataStorage.TASK_MAP.put(task.getId(), task);
        return task;
    }

    public List<Task> getAllTasks() {
        return new ArrayList<>(DataStorage.TASK_MAP.values());
    }

    public Task getTaskById(String id) {
        return DataStorage.TASK_MAP.get(id);
    }

    public Task takeTask(String taskId, String userId) {
        Task task = DataStorage.TASK_MAP.get(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (task.getStatus() != TaskStatus.PUBLISHED) {
            throw new RuntimeException("任务不可领取");
        }
        if (DataStorage.hasUserTakenTask(userId, taskId)) {
            throw new RuntimeException("不能重复领取同一任务");
        }

        if (task.getType() == TaskType.TEAM) {
            if (task.getParticipantIds().size() >= task.getMaxTeamSize()) {
                throw new RuntimeException("团队已满");
            }
            task.getParticipantIds().add(userId);
            if (task.getParticipantIds().size() == task.getMaxTeamSize()) {
                task.setStatus(TaskStatus.IN_PROGRESS);
            }
        } else {
            task.setStatus(TaskStatus.IN_PROGRESS);
            task.getParticipantIds().add(userId);
        }

        DataStorage.addUserTask(userId, taskId);
        return task;
    }

    public Submission submitTask(String taskId, String userId, String content, String proof) {
        Task task = DataStorage.TASK_MAP.get(taskId);
        if (task == null) {
            throw new RuntimeException("任务不存在");
        }
        if (!task.getParticipantIds().contains(userId)) {
            throw new RuntimeException("未领取该任务");
        }

        Submission submission = new Submission();
        submission.setId(UUID.randomUUID().toString());
        submission.setTaskId(taskId);
        submission.setUserId(userId);
        submission.setContent(content);
        submission.setProof(proof);
        submission.setSubmitTime(LocalDateTime.now());
        submission.setReviewStatus(ReviewStatus.PENDING);

        DataStorage.SUBMISSION_MAP.put(submission.getId(), submission);

        if (task.getStatus() != TaskStatus.PENDING_REVIEW) {
            task.setStatus(TaskStatus.PENDING_REVIEW);
        }

        return submission;
    }

    public List<Submission> getPendingReviews() {
        List<Submission> result = new ArrayList<>();
        for (Submission submission : DataStorage.SUBMISSION_MAP.values()) {
            if (submission.getReviewStatus() == ReviewStatus.PENDING) {
                result.add(submission);
            }
        }
        return result;
    }

    public Submission reviewSubmission(String submissionId, boolean approved, String comment, String reviewerId) {
        Submission submission = DataStorage.SUBMISSION_MAP.get(submissionId);
        if (submission == null) {
            throw new RuntimeException("提交记录不存在");
        }
        if (submission.getReviewStatus() != ReviewStatus.PENDING) {
            throw new RuntimeException("该提交已审核");
        }

        submission.setReviewStatus(approved ? ReviewStatus.APPROVED : ReviewStatus.REJECTED);
        submission.setReviewComment(comment);
        submission.setReviewTime(LocalDateTime.now());
        submission.setReviewerId(reviewerId);

        Task task = DataStorage.TASK_MAP.get(submission.getTaskId());
        if (task != null) {
            if (approved) {
                task.setStatus(TaskStatus.COMPLETED);
                addFrozenPoints(submission.getUserId(), task.getPoints(), task.getId());
                updateUserStats(submission.getUserId(), task);
            } else {
                boolean allRejected = true;
                for (Submission s : DataStorage.SUBMISSION_MAP.values()) {
                    if (s.getTaskId().equals(task.getId()) && s.getReviewStatus() != ReviewStatus.REJECTED) {
                        allRejected = false;
                        break;
                    }
                }
                if (allRejected) {
                    task.setStatus(TaskStatus.IN_PROGRESS);
                }
            }
        }

        return submission;
    }

    private void addFrozenPoints(String userId, int points, String taskId) {
        User user = DataStorage.USER_MAP.get(userId);
        if (user != null) {
            user.setFrozenPoints(user.getFrozenPoints() + points);

            com.points.entity.PointsRecord record = new com.points.entity.PointsRecord();
            record.setId(UUID.randomUUID().toString());
            record.setUserId(userId);
            record.setTaskId(taskId);
            record.setPoints(points);
            record.setReason("任务完成奖励");
            record.setFrozen(true);
            record.setCreateTime(LocalDateTime.now());
            DataStorage.POINTS_RECORD_MAP.put(record.getId(), record);
        }
    }

    private void updateUserStats(String userId, Task task) {
        User user = DataStorage.USER_MAP.get(userId);
        if (user != null) {
            user.setCompletedTasks(user.getCompletedTasks() + 1);

            java.time.LocalDate today = java.time.LocalDate.now();
            if (user.getLastTaskDate() != null && user.getLastTaskDate().equals(today.minusDays(1))) {
                user.setConsecutiveDays(user.getConsecutiveDays() + 1);
            } else if (user.getLastTaskDate() == null || !user.getLastTaskDate().equals(today)) {
                user.setConsecutiveDays(1);
            }
            user.setLastTaskDate(today);
        }
    }

    public List<Submission> getUserSubmissions(String userId) {
        List<Submission> result = new ArrayList<>();
        for (Submission submission : DataStorage.SUBMISSION_MAP.values()) {
            if (submission.getUserId().equals(userId)) {
                result.add(submission);
            }
        }
        return result;
    }
}
