package com.example.demo.task.service;

import com.example.demo.task.dto.CreateTaskRequest;
import com.example.demo.task.dto.TaskResponse;
import com.example.demo.task.dto.UpdateTaskRequest;

import java.util.List;

public interface TaskService {

	TaskResponse create(CreateTaskRequest request);

	List<TaskResponse> findAll();

	TaskResponse findById(Long id);

	TaskResponse update(Long id, UpdateTaskRequest request);

	void deleteById(Long id);
}
