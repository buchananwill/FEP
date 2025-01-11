package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "task_source", schema = "org_some_data")
public class TaskSourceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "task_source_id_gen")
    @SequenceGenerator(name = "task_source_id_gen", sequenceName = "task_source_id_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_node_id")
    private WorkSchemaNode workSchemaNode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "schedule_id")
    private Schedule schedule;

    /**
     * HIBERNATE
     * */
    protected TaskSourceEntity() {
    }

    public TaskSourceEntity(Schedule schedule, Organization organization, WorkSchemaNode workSchemaNode) {
        this.schedule = schedule;
        this.organization = organization;
        this.workSchemaNode = workSchemaNode;
    }
}