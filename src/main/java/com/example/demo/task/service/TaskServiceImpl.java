package com.example.demo.task.service;

import com.example.demo.task.dto.CreateTaskRequest;
import com.example.demo.task.dto.TaskResponse;
import com.example.demo.task.dto.UpdateTaskRequest;
import com.example.demo.task.exception.ResourceNotFoundException;
import com.example.demo.task.mapper.TaskMapper;
import com.example.demo.task.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TaskServiceImpl implements TaskService {

	private final TaskRepository taskRepository;
	private final TaskMapper taskMapper;

	@Override
	@Transactional
	public TaskResponse create(CreateTaskRequest request) {
		var entity = taskMapper.toEntity(request);
		var saved = taskRepository.save(entity);
		return taskMapper.toResponse(saved);
	}

	@Override
	@Transactional(readOnly = true)
	public List<TaskResponse> findAll() {
		return taskRepository.findAll().stream()
				.map(taskMapper::toResponse)
				.toList();
	}

	@Override
	@Transactional(readOnly = true)
	public TaskResponse findById(Long id) {
		return taskRepository.findById(id)
				.map(taskMapper::toResponse)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
	}

	@Override
	@Transactional
	public TaskResponse update(Long id, UpdateTaskRequest request) {
		var task = taskRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
		taskMapper.applyUpdate(task, request);
		return taskMapper.toResponse(taskRepository.save(task));
	}

	@Override
	@Transactional
	public void deleteById(Long id) {
		if (!taskRepository.existsById(id)) {
			throw new ResourceNotFoundException("Task not found with id: " + id);
		}
		taskRepository.deleteById(id);
	}
}
