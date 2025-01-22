package com.futuredyme.EntityViews;

import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

/**
 * Mapping for DB view
 */
@Getter
@Setter
@Entity
@Immutable
@Table(name = "work_task_cycle_subspan_assignments")
public class WorkTaskCycleSubspanAssignment {
    @EmbeddedId
    private WorkTaskCycleSubspanAssignmentId id;

    @Column(name = "cycle_subspan_group_id")
    private Long cycleSubspanGroupId;

    @Column(name = "work_type_id")
    private Long workTypeId;

    @Column(name = "work_project_id")
    private Long workProjectId;

    @Column(name = "schedule_id")
    private Long scheduleId;

    @Column(name = "organization_id")
    private Long organizationId;

}