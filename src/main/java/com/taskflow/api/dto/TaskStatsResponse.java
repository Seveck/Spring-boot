package com.taskflow.api.dto;

import com.taskflow.api.config.AppConfig;
import lombok.AllArgsConstructor;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class TaskStatsResponse {
    private final int totalTasks;
    private final int completedTasks;
    private final int pendingTasks;
    private final String enviroment;
    private final LocalDateTime generatedAt;

    public TaskStatsResponse(int total, int completed, int pendingTasks,String enviroment){
        this.totalTasks = total;
        this.completedTasks = completed;
        this.pendingTasks = pendingTasks;
        this.enviroment = enviroment;
        this.generatedAt = LocalDateTime.now();
    }
}
