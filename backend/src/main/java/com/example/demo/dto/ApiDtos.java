package com.example.demo.dto;

import java.util.List;

import com.example.demo.model.Role;
import com.example.demo.model.TaskStatus;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class ApiDtos {

    private ApiDtos() {
    }

    // ---- Antworten ----

    public record ProjectDto(Long id, String name, String description, boolean archived,
                             Long projectManagerId, String projectManagerName,
                             List<Long> memberIds, List<String> memberNames,
                             int taskCount, int doneCount, int progressPercent) {
    }

    public record TaskDto(Long id, String title, String description, TaskStatus status,
                          Long assigneeId, String assigneeName) {
    }

    public record UserDto(Long id, String username, String fullName, Role role) {
    }

    // ---- Anfragen (mit Validierung) ----

    public record ProjectRequest(
            @NotBlank(message = "Bitte einen Namen eingeben")
            @Size(max = 100, message = "Maximal 100 Zeichen")
            String name,
            @Size(max = 1000, message = "Maximal 1000 Zeichen")
            String description) {
    }

    public record MembersRequest(
            @NotNull(message = "Mitgliederliste fehlt")
            List<Long> userIds) {
    }

    public record TaskRequest(
            @NotBlank(message = "Bitte einen Titel eingeben")
            @Size(max = 200, message = "Maximal 200 Zeichen")
            String title,
            @Size(max = 1000, message = "Maximal 1000 Zeichen")
            String description,
            Long assigneeId,
            TaskStatus status) {
    }

    public record StatusRequest(
            @NotNull(message = "Status fehlt")
            TaskStatus status) {
    }

    public record CreateUserRequest(
            @NotBlank(message = "Benutzername fehlt")
            @Size(min = 3, max = 50, message = "3 bis 50 Zeichen")
            String username,
            @NotBlank(message = "Name fehlt")
            @Size(max = 100, message = "Maximal 100 Zeichen")
            String fullName,
            @NotBlank(message = "Passwort fehlt")
            @Size(min = 6, max = 100, message = "Mindestens 6 Zeichen")
            String password,
            @NotNull(message = "Rolle fehlt")
            Role role) {
    }

    public record RoleRequest(
            @NotNull(message = "Rolle fehlt")
            Role role) {
    }
}