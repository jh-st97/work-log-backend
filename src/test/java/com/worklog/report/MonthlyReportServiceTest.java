package com.worklog.report;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;

import com.worklog.project.Project;
import com.worklog.report.dto.MonthlyReportResponse;
import com.worklog.report.dto.ProjectMinutes;
import com.worklog.support.ServiceTestSupport;
import com.worklog.task.TaskPriority;
import com.worklog.task.TaskStatus;
import com.worklog.task.dto.TaskRequest;
import com.worklog.task.dto.TaskResponse;
import com.worklog.task.dto.TaskStatusRequest;
import com.worklog.tasklog.TaskLogService;
import com.worklog.tasklog.dto.TaskLogRequest;

class MonthlyReportServiceTest extends ServiceTestSupport {

	private static final YearMonth DECEMBER = YearMonth.of(2026, 12);

	@Autowired
	private MonthlyReportService monthlyReportService;
	@Autowired
	private TaskLogService taskLogService;
	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	@DisplayName("기록이 없는 달은 에러가 아니라 0과 빈 목록으로 나온다")
	void emptyMonth_returnsZero() {
		MonthlyReportResponse report = monthlyReportService.getMonthlyReport(owner.getId(), DECEMBER);

		assertThat(report.month()).isEqualTo("2026-12");
		assertThat(report.completedTaskCount()).isZero();
		assertThat(report.totalMinutes()).isZero();
		assertThat(report.projects()).isEmpty();
	}

	@Test
	@DisplayName("완료한 업무는 그달 1일 0시부터 말일 밤까지만 센다")
	void completedTasks_countsOnlyThatMonth() {
		completeAt(createTask("11월 말일 밤"), LocalDateTime.of(2026, 11, 30, 23, 59, 59));
		completeAt(createTask("12월 첫 순간"), LocalDateTime.of(2026, 12, 1, 0, 0));
		completeAt(createTask("12월 말일 밤"), LocalDateTime.of(2026, 12, 31, 23, 59, 59));
		completeAt(createTask("1월 첫 순간"), LocalDateTime.of(2027, 1, 1, 0, 0));
		createTask("아직 안 끝난 업무");

		MonthlyReportResponse report = monthlyReportService.getMonthlyReport(owner.getId(), DECEMBER);

		assertThat(report.completedTaskCount()).isEqualTo(2);
	}

	@Test
	@DisplayName("시간은 일한 날짜가 그달인 것만 더한다")
	void minutes_sumsOnlyThatMonth() {
		TaskResponse task = createTask("업무");
		writeLog(task, LocalDate.of(2026, 11, 30), 1000);
		writeLog(task, LocalDate.of(2026, 12, 1), 30);
		writeLog(task, LocalDate.of(2026, 12, 31), 60);
		writeLog(task, LocalDate.of(2027, 1, 1), 1000);

		MonthlyReportResponse report = monthlyReportService.getMonthlyReport(owner.getId(), DECEMBER);

		assertThat(report.totalMinutes()).isEqualTo(90);
	}

	@Test
	@DisplayName("시간은 프로젝트별로 합쳐서 많이 쓴 순으로 나오고, 시간을 안 적은 메모는 빠진다")
	void minutes_groupedByProject() {
		Project bigProject = projectRepository.save(new Project(owner, "큰 프로젝트", null, null, null));
		Project noTimeProject = projectRepository.save(new Project(owner, "시간 없는 프로젝트", null, null, null));
		LocalDate day = LocalDate.of(2026, 12, 10);

		writeLog(createTask("작은 업무"), day, 30);
		writeLog(createTaskIn(bigProject, "큰 업무 1"), day, 100);
		writeLog(createTaskIn(bigProject, "큰 업무 2"), day, 50);
		writeLog(createTaskIn(bigProject, "큰 업무 3"), day, null);
		writeLog(createTaskIn(noTimeProject, "시간을 안 적은 업무"), day, null);

		MonthlyReportResponse report = monthlyReportService.getMonthlyReport(owner.getId(), DECEMBER);

		assertThat(report.totalMinutes()).isEqualTo(180);
		assertThat(report.projects()).containsExactly(
				new ProjectMinutes(bigProject.getId(), "큰 프로젝트", 150L),
				new ProjectMinutes(project.getId(), "내 프로젝트", 30L));
	}

	@Test
	@DisplayName("보관한 업무도 요약에 포함된다")
	void archivedTask_isIncluded() {
		TaskResponse task = createTask("보관할 업무");
		writeLog(task, LocalDate.of(2026, 12, 10), 60);
		completeAt(task, LocalDateTime.of(2026, 12, 10, 18, 0));
		taskService.archiveTask(task.id(), owner.getId());

		MonthlyReportResponse report = monthlyReportService.getMonthlyReport(owner.getId(), DECEMBER);

		assertThat(report.completedTaskCount()).isEqualTo(1);
		assertThat(report.totalMinutes()).isEqualTo(60);
	}

	@Test
	@DisplayName("다른 회원의 업무와 시간은 섞이지 않는다")
	void otherMembersData_isExcluded() {
		TaskResponse mine = createTask("내 업무");
		writeLog(mine, LocalDate.of(2026, 12, 10), 60);
		completeAt(mine, LocalDateTime.of(2026, 12, 10, 18, 0));

		MonthlyReportResponse othersReport = monthlyReportService.getMonthlyReport(other.getId(), DECEMBER);

		assertThat(othersReport.completedTaskCount()).isZero();
		assertThat(othersReport.totalMinutes()).isZero();
		assertThat(othersReport.projects()).isEmpty();
	}

	private TaskResponse createTaskIn(Project targetProject, String title) {
		return taskService.createTask(owner.getId(), new TaskRequest(title, null, TaskPriority.MEDIUM, null,
				targetProject.getId(), List.of(), List.of()));
	}

	private void writeLog(TaskResponse task, LocalDate date, Integer minutes) {
		taskLogService.createTaskLog(owner.getId(), date, new TaskLogRequest(task.id(), "메모", minutes));
	}

	// 완료로 바꾸면 완료일이 "지금"으로 기록되므로, 원하는 시각으로 DB에서 직접 바꾼다
	private void completeAt(TaskResponse task, LocalDateTime completedAt) {
		taskService.changeStatus(task.id(), owner.getId(), new TaskStatusRequest(TaskStatus.DONE));
		jdbcTemplate.update("UPDATE task SET completed_at = ? WHERE id = ?", completedAt, task.id());
	}

}
