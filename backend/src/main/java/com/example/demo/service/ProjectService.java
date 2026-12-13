package com.example.demo.service;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ApiDtos.ProjectDto;
import com.example.demo.dto.ApiDtos.ProjectRequest;
import com.example.demo.exception.ForbiddenException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.AppUser;
import com.example.demo.model.Project;
import com.example.demo.model.Role;
import com.example.demo.model.TaskStatus;
import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class ProjectService {

    private final ProjectRepository projects;
    private final TaskRepository tasks;
    private final UserRepository users;
    private final CurrentUserService currentUser;

    public ProjectService(ProjectRepository projects, TaskRepository tasks,
                          UserRepository users, CurrentUserService currentUser) {
        this.projects = projects;
        this.tasks = tasks;
        this.users = users;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> list(boolean includeArchived) {
        AppUser me = currentUser.get();
        List<Project> found = me.getRole() == Role.ADMIN
                ? projects.findByOrganization(me.getOrganization())
                : projects.findVisibleFor(me.getOrganization(), me);
        return found.stream()
                .filter(p -> includeArchived || !p.isArchived())
                .sorted(Comparator.comparing(Project::getName, String.CASE_INSENSITIVE_ORDER))
                .map(this::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto get(Long id) {
        return toDto(loadAccessible(id));
    }

    public ProjectDto create(ProjectRequest req) {
        AppUser me = currentUser.get();
        Project p = new Project(req.name().trim(), req.description(), me.getOrganization(), me);
        return toDto(projects.save(p));
    }

    public ProjectDto update(Long id, ProjectRequest req) {
        Project p = loadManaged(id);
        p.setName(req.name().trim());
        p.setDescription(req.description());
        return toDto(p);
    }

    public ProjectDto setArchived(Long id, boolean archived) {
        Project p = loadManaged(id);
        p.setArchived(archived);
        return toDto(p);
    }

    public ProjectDto setMembers(Long id, List<Long> userIds) {
        Project p = loadManaged(id);
        Set<Long> wanted = new HashSet<>(userIds);
        Set<AppUser> members = new HashSet<>();
        for (AppUser u : users.findAllById(wanted)) {
            if (!u.getOrganization().getId().equals(p.getOrganization().getId())) {
                throw new IllegalArgumentException("Benutzer gehört nicht zur Organisation");
            }
            if (!u.getId().equals(p.getProjectManager().getId())) {
                members.add(u);
            }
        }
        wanted.remove(p.getProjectManager().getId());
        if (members.size() != wanted.size()) {
            throw new IllegalArgumentException("Mindestens ein Benutzer existiert nicht");
        }
        p.getMembers().clear();
        p.getMembers().addAll(members);
        return toDto(p);
    }

    /** Lädt ein Projekt, wenn der angemeldete Benutzer es sehen darf. */
    public Project loadAccessible(Long id) {
        AppUser me = currentUser.get();
        Project p = projects.findById(id)
                .orElseThrow(() -> new NotFoundException("Projekt nicht gefunden"));
        // Projekte anderer Organisationen werden wie nicht existent behandelt
        if (!p.getOrganization().getId().equals(me.getOrganization().getId())) {
            throw new NotFoundException("Projekt nicht gefunden");
        }
        boolean allowed = me.getRole() == Role.ADMIN
                || p.getProjectManager().getId().equals(me.getId())
                || p.getMembers().stream().anyMatch(m -> m.getId().equals(me.getId()));
        if (!allowed) {
            throw new ForbiddenException("Kein Zugriff auf dieses Projekt");
        }
        return p;
    }

    private Project loadManaged(Long id) {
        Project p = loadAccessible(id);
        if (!p.getProjectManager().getId().equals(currentUser.get().getId())) {
            throw new ForbiddenException("Nur die Projektleitung darf das Projekt ändern");
        }
        return p;
    }

    private ProjectDto toDto(Project p) {
        long total = tasks.countByProject(p);
        long done = tasks.countByProjectAndStatus(p, TaskStatus.DONE);
        List<AppUser> sorted = p.getMembers().stream()
                .sorted(Comparator.comparing(AppUser::getFullName)).toList();
        return new ProjectDto(p.getId(), p.getName(), p.getDescription(), p.isArchived(),
                p.getProjectManager().getId(), p.getProjectManager().getFullName(),
                sorted.stream().map(AppUser::getId).toList(),
                sorted.stream().map(AppUser::getFullName).toList(),
                (int) total, (int) done, ProgressCalculator.percent(done, total));
    }
}