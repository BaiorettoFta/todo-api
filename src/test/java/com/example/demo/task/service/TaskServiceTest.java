package com.example.demo.task.service;

import com.example.demo.task.domain.Task;
import com.example.demo.task.domain.TaskStatus;
import com.example.demo.task.dto.CreateTaskRequest;
import com.example.demo.task.dto.UpdateTaskRequest;
import com.example.demo.task.exception.ResourceNotFoundException;
import com.example.demo.task.mapper.TaskMapper;
import com.example.demo.task.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

	@Mock
	private TaskRepository taskRepository;

	@Mock
	private TaskMapper taskMapper;

	@InjectMocks
	private TaskServiceImpl taskService;

	private Task persistedTask;

	@BeforeEach
	void setUp() {
		persistedTask = Task.builder()
				.id(1L)
				.title("Buy milk")
				.description("2%")
				.status(TaskStatus.NEW)
				.createdAt(LocalDateTime.now())
				.build();
	}

	@Test
	void create_savesAndReturnsResponse() {
		var request = CreateTaskRequest.builder()
				.title("Buy milk")
				.description("2%")
				.status(TaskStatus.NEW)
				.build();
		var unsaved = Task.builder().title("Buy milk").description("2%").status(TaskStatus.NEW).build();
		when(taskMapper.toEntity(request)).thenReturn(unsaved);
		when(taskRepository.save(unsaved)).thenReturn(persistedTask);
		when(taskMapper.toResponse(persistedTask)).thenReturn(
				com.example.demo.task.dto.TaskResponse.builder()
						.id(1L)
						.title("Buy milk")
						.description("2%")
						.status(TaskStatus.NEW)
						.createdAt(persistedTask.getCreatedAt())
						.build());

		var result = taskService.create(request);

		assertThat(result.getId()).isEqualTo(1L);
		assertThat(result.getTitle()).isEqualTo("Buy milk");
		verify(taskRepository).save(unsaved);
	}

	@Test
	void findAll_returnsMappedList() {
		when(taskRepository.findAll()).thenReturn(List.of(persistedTask));
		when(taskMapper.toResponse(persistedTask)).thenReturn(
				com.example.demo.task.dto.TaskResponse.builder()
						.id(1L)
						.title("Buy milk")
						.status(TaskStatus.NEW)
						.createdAt(persistedTask.getCreatedAt())
						.build());

		var all = taskService.findAll();

		assertThat(all).hasSize(1);
		assertThat(all.getFirst().getId()).isEqualTo(1L);
	}

	@Test
	void findById_returnsWhenExists() {
		when(taskRepository.findById(1L)).thenReturn(Optional.of(persistedTask));
		when(taskMapper.toResponse(persistedTask)).thenReturn(
				com.example.demo.task.dto.TaskResponse.builder()
						.id(1L)
						.title("Buy milk")
						.status(TaskStatus.NEW)
						.createdAt(persistedTask.getCreatedAt())
						.build());

		var result = taskService.findById(1L);

		assertThat(result.getId()).isEqualTo(1L);
	}

	@Test
	void findById_throwsWhenMissing() {
		when(taskRepository.findById(99L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> taskService.findById(99L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("99");
	}

	@Test
	void update_appliesAndSaves() {
		var request = UpdateTaskRequest.builder()
				.title("Done shopping")
				.description(null)
				.status(TaskStatus.DONE)
				.build();
		when(taskRepository.findById(1L)).thenReturn(Optional.of(persistedTask));
		when(taskRepository.save(persistedTask)).thenReturn(persistedTask);
		when(taskMapper.toResponse(persistedTask)).thenReturn(
				com.example.demo.task.dto.TaskResponse.builder()
						.id(1L)
						.title("Done shopping")
						.status(TaskStatus.DONE)
						.createdAt(persistedTask.getCreatedAt())
						.build());

		var result = taskService.update(1L, request);

		verify(taskMapper).applyUpdate(persistedTask, request);
		assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
	}

	@Test
	void update_throwsWhenMissing() {
		when(taskRepository.findById(2L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> taskService.update(2L, UpdateTaskRequest.builder()
				.title("x")
				.status(TaskStatus.NEW)
				.build()))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(taskMapper, never()).applyUpdate(any(), any());
	}

	@Test
	void delete_deletesWhenExists() {
		when(taskRepository.existsById(1L)).thenReturn(true);

		taskService.deleteById(1L);

		verify(taskRepository).deleteById(1L);
	}

	@Test
	void delete_throwsWhenMissing() {
		when(taskRepository.existsById(5L)).thenReturn(false);

		assertThatThrownBy(() -> taskService.deleteById(5L))
				.isInstanceOf(ResourceNotFoundException.class);
		verify(taskRepository, never()).deleteById(any());
	}
}
