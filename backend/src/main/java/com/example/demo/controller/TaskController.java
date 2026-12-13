package com.example.demo.controller;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ApiDtos.StatusRequest;
import com.example.demo.dto.ApiDtos.TaskDto;
import com.example.demo.dto.ApiDtos.TaskRequest;
import com.example.demo.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService tasks;

    public TaskController(TaskService tasks) {
        this.tasks = tasks;
    }

    @PutMapping("/{id}")
    public TaskDto update(@PathVariable Long id, @Valid @RequestBody TaskRequest req) {
        return tasks.update(id, req);
    }

    @PutMapping("/{id}/status")
    public TaskDto updateStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        return tasks.updateStatus(id, req.status());
    }
}