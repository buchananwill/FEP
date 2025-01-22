package com.futuredyme.Entities.Metrics;

import com.futuredyme.Entities.Closures.ClosureManager;
import com.futuredyme.Entities.Closures.ClosureNode;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Schedule.Schedule;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.autoconfigure.info.ProjectInfoProperties;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "task_source_entity")
public class TaskSourceEntity implements ClosureNode<TaskSourceEntity, TaskSourceClosure> {

    @Transient
    private final ClosureManager<TaskSourceEntity, TaskSourceClosure> closureManager = new ClosureManager<>(this, TaskSourceClosure::new);

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "task_source_entity_id_gen")
    @SequenceGenerator(name = "task_source_entity_id_gen", sequenceName = "task_source_entity_id_seq", allocationSize = 1)
    @Column(name = "id", nullable = false)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "organization_id")
    private Organization organization;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "work_schema_node_id")
    private WorkSchemaNode workSchemaNode;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "build_metric_id")
    private BuildMetric buildMetric;

    @OneToMany(mappedBy = "child")
    private List<TaskSourceClosure> closuresAsChild = new ArrayList<>();

    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL)
    private List<TaskSourceClosure> closuresAsParent = new ArrayList<>();

    @OneToMany(mappedBy = "taskSourceEntity", cascade = CascadeType.ALL)
    private List<TaskSourceCycleSubspanGroupMetric> taskSourceCycleSubspanGroupMetrics = new ArrayList<>();

    /**
     * HIBERNATE
     * */
    protected TaskSourceEntity() {
    }


    public TaskSourceEntity(BuildMetric buildMetric, Organization organization, WorkSchemaNode workSchemaNode) {
        this.buildMetric = buildMetric;
        this.organization = organization;
        this.workSchemaNode = workSchemaNode;
        closureManager.addRecursiveRelationship();
    }

    public TaskSourceCycleSubspanGroupMetric addCycleSubspanGroupMetric(CycleSubspanGroup cycleSubspanGroup) {
        TaskSourceCycleSubspanGroupMetric taskSourceCycleSubspanGroupMetric = new TaskSourceCycleSubspanGroupMetric(this, cycleSubspanGroup);
        taskSourceCycleSubspanGroupMetrics.add(taskSourceCycleSubspanGroupMetric);
        return taskSourceCycleSubspanGroupMetric;
    }


}