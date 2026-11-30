package com.taskflow.api.controller;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class ControllerApplicationTests {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private EntityManager entityManager;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		this.mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
	}

	@Test
	void contextLoads() {
	}

	@Test
	void categoriesSeededFromDataSql() {
		Long count = entityManager
				.createQuery("SELECT COUNT(c) FROM Category c", Long.class)
				.getSingleResult();
		assertThat(count).isEqualTo(3L);
	}

	@Test
	void healthEndpointReturnsUp() throws Exception {
		mockMvc.perform(get("/api/v1/health"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.status").value("UP"));
	}

	@Test
	void tasksAndStatsEndpointsWork() throws Exception {
		mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks").value(2))
				.andExpect(jsonPath("$.completedTasks").value(0))
				.andExpect(jsonPath("$.pendingTasks").value(2))
				.andExpect(jsonPath("$.environment").value("Desarrollo Local"));

		mockMvc.perform(patch("/api/v1/tasks/1/complete"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.completed").value(true));

		mockMvc.perform(get("/api/v1/stats"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalTasks").value(2))
				.andExpect(jsonPath("$.completedTasks").value(1))
				.andExpect(jsonPath("$.pendingTasks").value(1));
	}
}
