package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.demo.model.Project;
import com.example.demo.model.Task;
import com.example.demo.model.TaskStatus;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findByProject(Project project);

    long countByProject(Project project);

    long countByProjectAndStatus(Project project, TaskStatus status);
}