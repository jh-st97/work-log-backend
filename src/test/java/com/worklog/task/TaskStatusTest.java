package com.worklog.task;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.worklog.member.Member;
import com.worklog.project.Project;

public class TaskStatusTest {
	
	private final Member member = new Member("owner@test.com", "pw", "owner");
	private final Project project = new Project(member, "프로젝트", null, null, null);
	
	@Test
	@DisplayName("완료로 바꾸면 완료일이 기록된다.")
	void changeStatus_toDone_recordsCompletedAt() {
		// 준비: 업무를 만든다
		Task task = new Task(member, project, "테스트업무", null, null, null);
		
		// 실행: 완료로 바꾼다
		task.changeStatus(TaskStatus.DONE);
		
		// 확인: 상태가 DONE이고, 완료일이 있다
		assertThat(task.getStatus()).isEqualTo(TaskStatus.DONE);
		assertThat(task.getCompletedAt()).isNotNull();
	}
	
	@Test
	@DisplayName("완료했던 업무를 다시 진행 중으로 바꾸면, 완료일이 비워진다")
	void changeStatus_fromDoneToInProgress_clearsCompletedAt() {
		// 준비: 업무를 만든다
		Task task = new Task(member, project, "테스트업무", null, null, null);
		
		task.changeStatus(TaskStatus.DONE);
		task.changeStatus(TaskStatus.IN_PROGRESS);
		
		assertThat(task.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
		assertThat(task.getCompletedAt()).isNull();
	}

}
