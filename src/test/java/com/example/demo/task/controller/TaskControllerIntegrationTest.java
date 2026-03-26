package com.example.demo.task.controller;

import com.example.demo.task.domain.TaskStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class TaskControllerIntegrationTest {

	@Autowired
	private MockMvc mockMvc;

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void create_returns201WithLocation() throws Exception {
		String body = """
				{"title":"Learn Spring","description":"Boot 4","status":"NEW"}
				""";
		mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location", containsString("/api/tasks/")))
				.andExpect(jsonPath("$.id").exists())
				.andExpect(jsonPath("$.title").value("Learn Spring"))
				.andExpect(jsonPath("$.status").value("NEW"))
				.andExpect(jsonPath("$.createdAt").exists());
	}

	@Test
	void getAll_afterCreate_returnsList() throws Exception {
		createTask("A", "NEW");
		createTask("B", "IN_PROGRESS");

		mockMvc.perform(get("/api/tasks"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$", hasSize(2)));
	}

	@Test
	void getById_returns404WhenMissing() throws Exception {
		mockMvc.perform(get("/api/tasks/999999"))
				.andExpect(status().isNotFound())
				.andExpect(jsonPath("$.status").value(404))
				.andExpect(jsonPath("$.message").value(containsString("999999")));
	}

	@Test
	void getById_returns200WhenExists() throws Exception {
		String loc = createTaskAndReturnLocation("Single", "DONE");
		String id = loc.substring(loc.lastIndexOf('/') + 1);

		mockMvc.perform(get("/api/tasks/" + id))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("Single"))
				.andExpect(jsonPath("$.status").value("DONE"));
	}

	@Test
	void update_returns200() throws Exception {
		String loc = createTaskAndReturnLocation("Old", "NEW");
		String id = loc.substring(loc.lastIndexOf('/') + 1);
		String update = """
				{"title":"New title","description":null,"status":"IN_PROGRESS"}
				""";

		mockMvc.perform(put("/api/tasks/" + id)
						.contentType(MediaType.APPLICATION_JSON)
						.content(update))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.title").value("New title"))
				.andExpect(jsonPath("$.status").value("IN_PROGRESS"));
	}

	@Test
	void delete_returns204() throws Exception {
		String loc = createTaskAndReturnLocation("To delete", "NEW");
		String id = loc.substring(loc.lastIndexOf('/') + 1);

		mockMvc.perform(delete("/api/tasks/" + id))
				.andExpect(status().isNoContent());

		mockMvc.perform(get("/api/tasks/" + id))
				.andExpect(status().isNotFound());
	}

	@Test
	void create_withBlankTitle_returns400() throws Exception {
		String body = objectMapper.writeValueAsString(new CreateTaskJson("   ", null, TaskStatus.NEW));
		mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.errors.title").exists());
	}

	@Test
	void create_withInvalidJson_returns400() throws Exception {
		mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"title\":\"x\",\"status\":\"NOT_A_STATUS\"}"))
				.andExpect(status().isBadRequest());
	}

	private void createTask(String title, String status) throws Exception {
		String body = String.format("""
				{"title":"%s","status":"%s"}
				""", title, status);
		mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated());
	}

	private String createTaskAndReturnLocation(String title, String status) throws Exception {
		String body = String.format("""
				{"title":"%s","status":"%s"}
				""", title, status);
		return mockMvc.perform(post("/api/tasks")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getHeader("Location");
	}

	private record CreateTaskJson(String title, String description, TaskStatus status) {
	}
}
