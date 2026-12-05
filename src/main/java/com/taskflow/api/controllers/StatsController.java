package com.taskflow.api.controllers;

import com.taskflow.api.dto.TaskStatsResponse;
import com.taskflow.api.services.TaskStatsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/stats")
public class StatsController {

    private final TaskStatsService taskStatsService;

    public StatsController (TaskStatsService taskStatsService){
        this.taskStatsService = taskStatsService;
    }

    @GetMapping
    public TaskStatsResponse getStatus(){
        return taskStatsService.calculateStats();
    }
}
