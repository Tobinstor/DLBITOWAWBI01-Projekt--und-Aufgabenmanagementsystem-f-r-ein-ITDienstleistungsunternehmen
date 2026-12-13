package com.example.demo.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.dto.ApiDtos.MembersRequest;
import com.example.demo.dto.ApiDtos.ProjectDto;
import com.example.demo.dto.ApiDtos.ProjectRequest;
import com.example.demo.dto.ApiDtos.TaskDto;
import com.example.demo.dto.ApiDtos.TaskRequest;
import com.example.demo.service.ProjectService;
import com.example.demo.service.TaskService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/projects")
public class ProjectController {

    private final ProjectService projects;
    private final TaskService tasks;

    public ProjectController(ProjectService projects, TaskService tasks) {
        this.projects = projects;
        this.tasks = tasks;
    }

    @GetMapping
    public List<ProjectDto> list(@RequestParam(defaultValue = "false") boolean includeArchived) {
        return projects.list(includeArchived);
    }

    @GetMapping("/{id}")
    public ProjectDto get(@PathVariable Long id) {
        return projects.get(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ResponseEntity<ProjectDto> create(@Valid @RequestBody ProjectRequest req) {
        ProjectDto created = projects.create(req);
        return ResponseEntity.created(URI.create("/api/projects/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectDto update(@PathVariable Long id, @Valid @RequestBody ProjectRequest req) {
        return projects.update(id, req);
    }

    @PutMapping("/{id}/archive")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectDto archive(@PathVariable Long id) {
        return projects.setArchived(id, true);
    }

    @PutMapping("/{id}/unarchive")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectDto unarchive(@PathVariable Long id) {
        return projects.setArchived(id, false);
    }

    @PutMapping("/{id}/members")
    @PreAuthorize("hasRole('PROJECT_MANAGER')")
    public ProjectDto setMembers(@PathVariable Long id, @Valid @RequestBody MembersRequest req) {
        return projects.setMembers(id, req.userIds());
    }

    @GetMapping("/{id}/tasks")
    public List<TaskDto> listTasks(@PathVariable Long id) {
        return tasks.list(id);
    }

    @PostMapping("/{id}/tasks")
    public ResponseEntity<TaskDto> createTask(@PathVariable Long id,
                                              @Valid @RequestBody TaskRequest req) {
        TaskDto created = tasks.create(id, req);
        return ResponseEntity.created(URI.create("/api/tasks/" + created.id())).body(created);
    }
}