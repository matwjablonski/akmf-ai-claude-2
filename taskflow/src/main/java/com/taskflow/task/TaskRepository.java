package com.taskflow.task;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByStatusOrderByIdAsc(TaskStatus status);

    List<Task> findAllByOrderByIdAsc();

    List<Task> findByProjectIdOrderByIdAsc(Long projectId);

    List<Task> findByProjectIdAndStatusOrderByIdAsc(Long projectId, TaskStatus status);
}
