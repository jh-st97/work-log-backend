package com.worklog.report.dto;

// 프로젝트 하나에 쓴 시간(분). TaskLogRepository의 합계 쿼리가 이 record를 바로 만들어 준다
public record ProjectMinutes(Long projectId, String projectName, Long minutes) {
}
