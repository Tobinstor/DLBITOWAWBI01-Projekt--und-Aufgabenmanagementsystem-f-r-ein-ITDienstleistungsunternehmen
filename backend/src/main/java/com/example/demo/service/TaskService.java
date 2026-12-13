package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ApiDtos.TaskDto;
import com.example.demo.dto.ApiDtos.TaskRequest;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.AppUser;
import com.example.demo.model.Project;
import com.example.demo.model.Task;
import com.example.demo.model.TaskStatus;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class TaskService {

    private final TaskRepository tasks;
    private final UserRepository users;
    private final ProjectService projectService;

    public TaskService(TaskRepository tasks, UserRepository users, ProjectService projectService) {
        this.tasks = tasks;
        this.users = users;
        this.projectService = projectService;
    }

    @Transactional(readOnly = true)
    public List<TaskDto> list(Long projectId) {
        Project p = projectService.loadAccessible(projectId);
        return tasks.findByProject(p).stream()
                .sorted(Comparator.comparing(Task::getId))
                .map(this::toDto)
                .toList();
    }

    public TaskDto create(Long projectId, TaskRequest req) {
        Project p = projectService.loadAccessible(projectId);
        Task t = new Task(req.title().trim(), p, resolveAssignee(p, req.assigneeId()),
                req.status() == null ? TaskStatus.OPEN : req.status());
        t.setDescription(req.description());
        return toDto(tasks.save(t));
    }

    public TaskDto update(Long taskId, TaskRequest req) {
        Task t = loadTask(taskId);
        t.setTitle(req.title().trim());
        t.setDescription(req.description());
        t.setAssignee(resolveAssignee(t.getProject(), req.assigneeId()));
        if (req.status() != null) {
            t.setStatus(req.status());
        }
        return toDto(t);
    }

    public TaskDto updateStatus(Long taskId, TaskStatus status) {
        Task t = loadTask(taskId);
        t.setStatus(status);
        return toDto(t);
    }

    private Task loadTask(Long id) {
        Task t = tasks.findById(id).orElseThrow(() -> new NotFoundException("Aufgabe nicht gefunden"));
        projectService.loadAccessible(t.getProject().getId()); // Rechteprüfung
        return t;
    }

    private AppUser resolveAssignee(Project p, Long assigneeId) {
        if (assigneeId == null) {
            return null;
        }
        AppUser u = users.findById(assigneeId)
                .orElseThrow(() -> new IllegalArgumentException("Bearbeiter nicht gefunden"));
        boolean inProject = u.getId().equals(p.getProjectManager().getId())
                || p.getMembers().stream().anyMatch(m -> m.getId().equals(u.getId()));
        if (!inProject) {
            throw new IllegalArgumentException("Bearbeiter muss Mitglied des Projekts sein");
        }
        return u;
    }

    private TaskDto toDto(Task t) {
        AppUser a = t.getAssignee();
        return new TaskDto(t.getId(), t.getTitle(), t.getDescription(), t.getStatus(),
                a == null ? null : a.getId(), a == null ? null : a.getFullName());
    }
}