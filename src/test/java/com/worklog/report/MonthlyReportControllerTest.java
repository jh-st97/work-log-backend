package com.worklog.report;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import com.worklog.support.ControllerTestSupport;

class MonthlyReportControllerTest extends ControllerTestSupport {

	@Test
	@DisplayName("연월을 주면 그달의 요약을 JSON으로 돌려준다")
	void getMonthlyReport_returnsSummary() throws Exception {
		String token = signupAndLogin("a@test.com");
		long projectId = createProject(token, "my project");
		long taskId = createTask(token, projectId, "my task");
		mockMvc.perform(post("/api/daily-logs/2026-12-10/task-logs").header("Authorization", bearer(token))
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"taskId\":" + taskId + ",\"content\":\"memo\",\"spentMinutes\":90}"))
				.andExpect(status().is2xxSuccessful());

		mockMvc.perform(get("/api/reports/monthly?month=2026-12").header("Authorization", bearer(token)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.month").value("2026-12"))
				.andExpect(jsonPath("$.completedTaskCount").value(0))
				.andExpect(jsonPath("$.totalMinutes").value(90))
				.andExpect(jsonPath("$.projects.length()").value(1))
				.andExpect(jsonPath("$.projects[0].projectName").value("my project"))
				.andExpect(jsonPath("$.projects[0].minutes").value(90));
	}

	@Test
	@DisplayName("토큰이 없으면 401")
	void getMonthlyReport_withoutToken_returnsUnauthorized() throws Exception {
		mockMvc.perform(get("/api/reports/monthly?month=2026-12"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@DisplayName("연월 형식이 틀리거나 없으면 400 INVALID_INPUT")
	void getMonthlyReport_withInvalidMonth_returnsBadRequest() throws Exception {
		String token = signupAndLogin("a@test.com");

		mockMvc.perform(get("/api/reports/monthly?month=abc").header("Authorization", bearer(token)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"));
		mockMvc.perform(get("/api/reports/monthly").header("Authorization", bearer(token)))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("INVALID_INPUT"));
	}

}
