package com.points.controller;

import com.points.dto.Result;
import com.points.entity.PointsRecord;
import com.points.entity.User;
import com.points.enums.UserLevel;
import com.points.schedule.ScheduledTasks;
import com.points.storage.DataStorage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/points")
public class PointsController {

    @Autowired
    private ScheduledTasks scheduledTasks;

    @PostMapping("/settle")
    public Result<Void> settleFrozenPoints() {
        scheduledTasks.settleFrozenPoints();
        return Result.success();
    }

    @GetMapping("/records/{userId}")
    public Result<List<PointsRecord>> getUserPointsRecords(@PathVariable String userId) {
        List<PointsRecord> result = new ArrayList<>();
        for (PointsRecord record : DataStorage.POINTS_RECORD_MAP.values()) {
            if (record.getUserId().equals(userId)) {
                result.add(record);
            }
        }
        return Result.success(result);
    }
}
