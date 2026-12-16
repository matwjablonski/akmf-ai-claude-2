package com.taskflow.task;

public record TaskCreateRequest(String title, String description, Long projectId) {
}
