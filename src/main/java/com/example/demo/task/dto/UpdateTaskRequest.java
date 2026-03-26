package com.example.demo.task.dto;

import com.example.demo.task.domain.TaskStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateTaskRequest {

	@NotBlank(message = "Title must not be blank")
	private String title;

	private String description;

	@NotNull(message = "Status must not be null")
	private TaskStatus status;
}
