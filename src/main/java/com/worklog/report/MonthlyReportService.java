package com.worklog.report;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.worklog.report.dto.MonthlyReportResponse;
import com.worklog.report.dto.ProjectMinutes;
import com.worklog.task.TaskRepository;
import com.worklog.tasklog.TaskLogRepository;

// 한 달 동안 완료한 업무 수와 프로젝트별로 쓴 시간을 모은다. 보관한 업무·프로젝트도 포함한다.
@Service
public class MonthlyReportService {

	private final TaskRepository taskRepository;
	private final TaskLogRepository taskLogRepository;

	public MonthlyReportService(TaskRepository taskRepository, TaskLogRepository taskLogRepository) {
		this.taskRepository = taskRepository;
		this.taskLogRepository = taskLogRepository;
	}

	@Transactional(readOnly = true)
	public MonthlyReportResponse getMonthlyReport(Long memberId, YearMonth month) {
		LocalDate firstDay = month.atDay(1);
		LocalDate lastDay = month.atEndOfMonth();

		// 완료일에는 시각이 있어서 "1일 0시 이상 ~ 다음 달 1일 0시 미만"으로 센다 (말일 밤에 완료한 것도 포함)
		long completedTaskCount = taskRepository.countByMemberIdAndCompletedAtGreaterThanEqualAndCompletedAtLessThan(
				memberId, firstDay.atStartOfDay(), lastDay.plusDays(1).atStartOfDay());

		// 시간은 메모를 쓴 시각이 아니라 일일 기록의 날짜(일한 날짜) 기준이다
		List<ProjectMinutes> projects = taskLogRepository.sumMinutesByProject(memberId, firstDay, lastDay);
		long totalMinutes = projects.stream().mapToLong(ProjectMinutes::minutes).sum();

		return new MonthlyReportResponse(month.toString(), completedTaskCount, totalMinutes, projects);
	}

}
