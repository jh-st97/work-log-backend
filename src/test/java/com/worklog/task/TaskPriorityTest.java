package com.worklog.task;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.worklog.member.Member;
import com.worklog.project.Project;

class TaskPriorityTest {

	private final Member member = new Member("owner@test.com", "pw", "owner");
	private final Project project = new Project(member, "프로젝트", null, null, null);

	@Test
	@DisplayName("모든 기존 우선순위는 null로 수정해도 유지되고 다른 필드는 수정된다")
	void update_withNullPriority_keepsEveryExistingPriority() {
		Project updatedProject = new Project(member, "변경 프로젝트", null, null, null);
		LocalDate dueDate = LocalDate.of(2026, 12, 31);

		for (TaskPriority priority : TaskPriority.values()) {
			Task task = new Task(member, project, "원래 제목", "원래 설명", priority, null);

			task.update(updatedProject, "변경 제목", "변경 설명", null, dueDate);

			assertThat(task.getPriority()).isEqualTo(priority);
			assertThat(task.getProject()).isSameAs(updatedProject);
			assertThat(task.getTitle()).isEqualTo("변경 제목");
			assertThat(task.getDescription()).isEqualTo("변경 설명");
			assertThat(task.getDueDate()).isEqualTo(dueDate);
			assertThat(task.getStatus()).isEqualTo(TaskStatus.TODO);
		}
	}

	@Test
	@DisplayName("우선순위를 명시하면 모든 기존 값에서 요청한 값으로 변경된다")
	void update_withExplicitPriority_appliesRequestedPriority() {
		for (TaskPriority original : TaskPriority.values()) {
			for (TaskPriority requested : TaskPriority.values()) {
				Task task = new Task(member, project, "업무", null, original, null);

				task.update(project, "업무", null, requested, null);

				assertThat(task.getPriority()).isEqualTo(requested);
			}
		}
	}

	@Test
	@DisplayName("생성 시 null이면 MEDIUM을 적용하고 명시한 우선순위는 그대로 적용한다")
	void create_appliesDefaultOrExplicitPriority() {
		Task defaultTask = new Task(member, project, "기본 업무", null, null, null);
		assertThat(defaultTask.getPriority()).isEqualTo(TaskPriority.MEDIUM);

		for (TaskPriority priority : TaskPriority.values()) {
			Task task = new Task(member, project, "업무", null, priority, null);
			assertThat(task.getPriority()).isEqualTo(priority);
		}
	}
}
