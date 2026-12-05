package com.taskflow.api.controllers;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthCheckController {

    @GetMapping("/daludo")
    public Map<String,Object> checkHealth(){
        return Map.of(
                "status","UP",
                "service","taskflow api",
                "timestamp", LocalDateTime.now()
        );
    }

    @GetMapping("/message")
    public String message(@RequestParam String message){
        return message;
    }
}
