package com.example.task_distribution.controller;

import com.example.task_distribution.dto.AgentCreateDTO;
import com.example.task_distribution.entity.User;
import com.example.task_distribution.service.AgentService;
import com.example.task_distribution.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AgentService agentService;

    @Autowired
    private TaskService taskService;

    @PostMapping("/agents")
        public ResponseEntity<User> createAgent(@RequestBody AgentCreateDTO AgentDTO) {
        User newAgent = agentService.createAgent(AgentDTO);
        return new ResponseEntity<>(newAgent, HttpStatus.CREATED);
    }

    @PostMapping("/tasks/upload-csv")
        public ResponseEntity<String> uploadTasks(@RequestParam("file") MultipartFile file) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please upload a CSV file.");
        }
    }

    @PostMapping("/tasks/upload-csv")
    public ResponseEntity<String> uploadTasks(@RequestParam("file") MultipartFile file) {
        // Basic validation for the uploaded file
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body("Please upload a CSV file.");
        }

        try {
            taskService.distributeTasksFromCSV(file);
            return ResponseEntity.ok("Tasks have been distributed successfully.");
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred while processing the file.");
        }
    }
}
}
