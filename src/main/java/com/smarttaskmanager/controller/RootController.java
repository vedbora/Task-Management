package com.smarttaskmanager.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
public class RootController {

    @GetMapping("/")
    public Map<String, Object> welcome() {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Welcome to the Smart Task Manager API");
        response.put("status", "Running");
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("Create Task", "POST /tasks");
        endpoints.put("List Tasks", "GET /tasks");
        endpoints.put("Complete Task", "PATCH /tasks/{id}");
        
        response.put("endpoints", endpoints);
        return response;
    }
}
