package com.worklog.report;

import java.time.YearMonth;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.worklog.report.dto.MonthlyReportResponse;

@RestController
@RequestMapping("/api/reports")
public class MonthlyReportController {

	private final MonthlyReportService monthlyReportService;

	public MonthlyReportController(MonthlyReportService monthlyReportService) {
		this.monthlyReportService = monthlyReportService;
	}

	// GET /api/reports/monthly?month=2026-12 : 그달의 업무 요약
	@GetMapping("/monthly")
	public MonthlyReportResponse getMonthlyReport(@AuthenticationPrincipal Long memberId,
			@RequestParam YearMonth month) {
		return monthlyReportService.getMonthlyReport(memberId, month);
	}

}
