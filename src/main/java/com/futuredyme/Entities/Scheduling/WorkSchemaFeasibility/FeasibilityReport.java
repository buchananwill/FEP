package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Dto.DataSummaries.FeasibilityReportDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassificationFeasibility;
import com.futuredyme.Entities.Time.Cycle;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "feasibility_report")
public class FeasibilityReport implements SelfSerializing<FeasibilityReport, FeasibilityReportDto, Long> {

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeCycleFeasibility> nodeCycleFeasibilities = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @Column(name = "cycle_subspan_count_snapshot", nullable = false)
    private Integer cycleSubspanCountSnapshot;

    @OneToMany(mappedBy = "feasibilityReport")
    private List<TaskTypeClassificationFeasibility> taskTypeClassificationFeasibility = new ArrayList<>();



    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<CycleSubspanGroupSnapshot> cycleSubspanGroupSnapshots = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<TaskTypeClassification> taskTypeClassifications = new ArrayList<>();

    public List<TaskTypeClassification> getTaskTypeClassifications() {
        return taskTypeClassifications;
    }

    public void setTaskTypeClassifications(List<TaskTypeClassification> taskTypeClassifications) {
        this.taskTypeClassifications = taskTypeClassifications;
    }

    public List<CycleSubspanGroupSnapshot> getCycleSubspanGroupSnapshots() {
        return cycleSubspanGroupSnapshots;
    }



    public FeasibilityReport(Cycle cycle) {
        this.cycle = cycle;
        this.cycleSubspanCountSnapshot = cycle.getCycleSubSpans().size();
        this.creationTime = LocalDateTime.now();
        cycle.getCycleSubspanGroupSnapshotList(this);
    }

    /**
     * HIBERNATE
     * */
    protected FeasibilityReport() {
    }




    public Integer getCycleSubspanCountSnapshot() {
        return cycleSubspanCountSnapshot;
    }

    public void setCycleSubspanCountSnapshot(Integer cycleSubspanCountSnapshot) {
        this.cycleSubspanCountSnapshot = cycleSubspanCountSnapshot;
    }

    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public List<NodeCycleFeasibility> getNodeCycleFeasibilities() {
        return nodeCycleFeasibilities;
    }

    public void setNodeCycleFeasibilities(List<NodeCycleFeasibility> nodeCycleFeasibilities) {
        this.nodeCycleFeasibilities = nodeCycleFeasibilities;
    }

    public List<NodeAssignmentFeasibility> getNodeAssignmentFeasibilities() {
        return nodeAssignmentFeasibilities;
    }

    public void setNodeAssignmentFeasibilities(List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities) {
        this.nodeAssignmentFeasibilities = nodeAssignmentFeasibilities;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public List<TaskTypeClassificationFeasibility> getTaskTypeClassificationFeasibility() {
        return taskTypeClassificationFeasibility;
    }

    @Override
    public FeasibilityReportDto convertToDto() {
        return new FeasibilityReportDto(
                getCreationTime(),
                getId(),
                getCycle().getId(),
                getCycleSubspanCountSnapshot(),
                getCycleSubspanGroupSnapshots().stream().
                        map(CycleSubspanGroupSnapshot::convertToDto)
                        .toList()
        );
    }
}