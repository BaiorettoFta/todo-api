package com.example.demo.task.controller;

import com.example.demo.task.dto.CreateTaskRequest;
import com.example.demo.task.dto.TaskResponse;
import com.example.demo.task.dto.UpdateTaskRequest;
import com.example.demo.task.service.TaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
@RequiredArgsConstructor
@Tag(name = "Tasks", description = "TODO task management API")
public class TaskController {

	private final TaskService taskService;

	@PostMapping
	@Operation(summary = "Create a new task")
	public ResponseEntity<TaskResponse> create(
			@Valid @RequestBody CreateTaskRequest request,
			UriComponentsBuilder uriBuilder) {
		TaskResponse created = taskService.create(request);
		URI location = uriBuilder.path("/api/tasks/{id}").buildAndExpand(created.getId()).toUri();
		return ResponseEntity.created(location).body(created);
	}

	@GetMapping
	@Operation(summary = "List all tasks")
	public List<TaskResponse> findAll() {
		return taskService.findAll();
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get task by id")
	public TaskResponse findById(@PathVariable Long id) {
		return taskService.findById(id);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update task")
	public TaskResponse update(@PathVariable Long id, @Valid @RequestBody UpdateTaskRequest request) {
		return taskService.update(id, request);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Delete task")
	public void delete(@PathVariable Long id) {
		taskService.deleteById(id);
	}
}
