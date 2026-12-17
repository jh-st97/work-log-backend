package com.worklog.tasklog;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.worklog.report.dto.ProjectMinutes;

public interface TaskLogRepository extends JpaRepository<TaskLog, Long> {

	// 하루 일지 화면에서 그 날짜의 진행 메모를 시간순으로 보여줄 때 씀
	List<TaskLog> findByDailyLogIdOrderByCreatedAtAsc(Long dailyLogId);

	// 업무별 진행 메모 조회 (시간순) — GET /api/tasks/{taskId}/task-logs
	List<TaskLog> findByTaskIdOrderByCreatedAtAsc(Long taskId);

	// 업무를 영구 삭제하기 전에, 그 업무의 진행 메모를 전부 지운다 (일일 기록 자체는 남는다)
	void deleteByTaskId(Long taskId);

	// 기간 안의 소요 시간을 프로젝트별로 합산한다 (많이 쓴 순). 시간을 안 적은 메모는 뺀다
	@Query("""
			select new com.worklog.report.dto.ProjectMinutes(p.id, p.name, sum(tl.spentMinutes))
			from TaskLog tl join tl.task t join t.project p
			where tl.dailyLog.member.id = :memberId
			  and tl.dailyLog.logDate between :from and :to
			  and tl.spentMinutes is not null
			group by p.id, p.name
			order by sum(tl.spentMinutes) desc, p.id
			""")
	List<ProjectMinutes> sumMinutesByProject(@Param("memberId") Long memberId, @Param("from") LocalDate from,
			@Param("to") LocalDate to);

}
