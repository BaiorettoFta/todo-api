package com.example.demo.task.mapper;

import com.example.demo.task.domain.Task;
import com.example.demo.task.dto.CreateTaskRequest;
import com.example.demo.task.dto.TaskResponse;
import com.example.demo.task.dto.UpdateTaskRequest;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

	public Task toEntity(CreateTaskRequest request) {
		return Task.builder()
				.title(request.getTitle().trim())
				.description(request.getDescription())
				.status(request.getStatus())
				.build();
	}

	public TaskResponse toResponse(Task task) {
		return TaskResponse.builder()
				.id(task.getId())
				.title(task.getTitle())
				.description(task.getDescription())
				.status(task.getStatus())
				.createdAt(task.getCreatedAt())
				.build();
	}

	public void applyUpdate(Task task, UpdateTaskRequest request) {
		task.setTitle(request.getTitle().trim());
		task.setDescription(request.getDescription());
		task.setStatus(request.getStatus());
	}
}
