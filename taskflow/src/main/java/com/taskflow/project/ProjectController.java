package com.taskflow.project;

import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProjectController {
    private final ProjectRepository repository;

    public ProjectController(ProjectRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/api/projects")
    public List<ProjectResponse> list() {
        return repository.findAllByOrderByNameAsc().stream().map(ProjectResponse::from).toList();
    }
}
