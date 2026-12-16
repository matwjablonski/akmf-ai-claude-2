package com.taskflow.task;

import com.taskflow.project.Project;
import com.taskflow.project.ProjectRepository;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class SampleTasks implements CommandLineRunner {
    private final TaskRepository tasks;
    private final ProjectRepository projects;

    public SampleTasks(TaskRepository tasks, ProjectRepository projects) {
        this.tasks = tasks;
        this.projects = projects;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (projects.count() > 0) return;

        Project deployment = projects.save(new Project("Wdrożenie"));
        Project migration = projects.save(new Project("Migracja"));
        if (tasks.count() > 0) return;

        Task agenda = new Task("Przygotować agendę", "Wysłać wersję roboczą zespołowi", deployment);
        Task review = new Task("Przejrzeć API", "Sprawdzić kontrakty endpointów", deployment);
        review.setStatus(TaskStatus.IN_PROGRESS);
        Task repository = new Task("Utworzyć repozytorium", "Projekt warsztatowy", migration);
        repository.setStatus(TaskStatus.DONE);
        Task checklist = new Task("Przejrzeć checklistę", "Potwierdzić kolejność prac", migration);

        tasks.saveAll(List.of(agenda, review, repository, checklist));
    }
}
