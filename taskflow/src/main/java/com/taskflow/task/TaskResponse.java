package com.taskflow.task;

public record TaskResponse(Long id, String title, String description, TaskStatus status, Long projectId) {
    public static TaskResponse from(Task task) {
        Long projectId = task.getProject() == null ? null : task.getProject().getId();
        return new TaskResponse(task.getId(), task.getTitle(), task.getDescription(), task.getStatus(), projectId);
    }
}
