package com.worklog.report.dto;

import java.util.List;

// 한 달 요약. month는 "2026-12" 형식, 시간은 전부 분 단위
public record MonthlyReportResponse(String month, long completedTaskCount, long totalMinutes,
		List<ProjectMinutes> projects) {
}
