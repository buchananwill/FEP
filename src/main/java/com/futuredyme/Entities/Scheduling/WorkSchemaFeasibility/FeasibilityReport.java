package com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility;

import com.futuredyme.Dto.DataSummaries.Feasibility.*;
import com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces.NestedReportItemReportItem;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeFeasibility;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collector;
import java.util.stream.Collectors;

@Entity
@Table(name = "feasibility_report")
public class FeasibilityReport implements SelfSerializing<FeasibilityReport, FeasibilityReportDto, Long> {

    @Column(name = "creation_time", nullable = false)
    private LocalDateTime creationTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "report_status", nullable = false)
    private ReportStatus reportStatus = ReportStatus.PENDING;

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    @Column(name = "id", nullable = false)
    private Long id;

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<WorkSchemaNodeFeasibility> nodeCycleFeasibilities = new ArrayList<>();

    @ManyToOne(optional = false)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @Column(name = "cycle_subspan_count_snapshot", nullable = false)
    private Integer cycleSubspanCountSnapshot;

    @OneToMany(mappedBy = "feasibilityReport")
    private List<TaskTypeFeasibility> taskTypeClassificationFeasibilities = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<CycleSubspanGroupSnapshot> cycleSubspanGroupSnapshots = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    private List<TaskTypeClassification> taskTypeClassifications = new ArrayList<>();

    public ReportStatus getReportStatus() {
        return reportStatus;
    }

    public void setReportStatus(ReportStatus reportStatus) {
        this.reportStatus = reportStatus;
    }

    public FeasibilityReport(Cycle cycle) {
        this.cycle = cycle;
        this.cycleSubspanCountSnapshot = cycle.getCycleSubSpans().size();
        this.creationTime = LocalDateTime.now();
        cycle.createCycleSubspanGroupSnapshotList(this);
    }

    /**
     * HIBERNATE
     * */
    protected FeasibilityReport() {
    }

    public List<TaskTypeClassification> getTaskTypeClassifications() {
        return taskTypeClassifications;
    }

    public void setTaskTypeClassifications(List<TaskTypeClassification> taskTypeClassifications) {
        this.taskTypeClassifications = taskTypeClassifications;
    }

    public List<WorkSchemaNodeFeasibility> getNodeCycleFeasibilities() {
        return nodeCycleFeasibilities;
    }

    public void setNodeCycleFeasibilities(List<WorkSchemaNodeFeasibility> nodeCycleFeasibilities) {
        this.nodeCycleFeasibilities = nodeCycleFeasibilities;
    }

    public List<NodeAssignmentFeasibility> getNodeAssignmentFeasibilities() {
        return nodeAssignmentFeasibilities;
    }

    public void setNodeAssignmentFeasibilities(List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities) {
        this.nodeAssignmentFeasibilities = nodeAssignmentFeasibilities;
    }

    public List<TaskTypeFeasibility> getTaskTypeClassificationFeasibilities() {
        return taskTypeClassificationFeasibilities;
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
                        .toList(),
                getReportStatus().toString()
        );
    }

    public FullReportDto convertToFullDto() {
        List<NestedReportItemReportItem<?>> children = new ArrayList<>();

        // 1. WorkSchemaNode feasibility
        List<WorkSchemaNodeFeasibilityDto> workSchemaNodeFeasibilityDtoList = MappingFunctions.listToOtherList(getNodeCycleFeasibilities().stream().filter(ncf -> ncf.getParent() == null).toList(), WorkSchemaNodeFeasibility::convertToDto);
        children.add(new WorkSchemaNodeFeasibilitySummaryDto(
                workSchemaNodeFeasibilityDtoList.stream().allMatch(WorkSchemaNodeFeasibilityDto::passes),
                workSchemaNodeFeasibilityDtoList
        ));

        // 2. Assignment Feasibility
        List<NodeAssignmentFeasibilityDto> nodeAssignmentFeasibilityDtoList = MappingFunctions.listToOtherList(getNodeAssignmentFeasibilities(), NodeAssignmentFeasibility::convertToDto);
        children.add(new NodeAssignmentFeasibilitySummaryDto(nodeAssignmentFeasibilityDtoList.stream().allMatch(NodeAssignmentFeasibilityDto::passes),
                nodeAssignmentFeasibilityDtoList));

        // 3. TaskTypeClassification feasibility
        Map<Boolean, List<TaskTypeFeasibility>> partyFeasibilitiesAreTrue = getTaskTypeClassificationFeasibilities().stream()
                .collect(Collectors.partitioningBy(taskTypeFeasibility -> Set.of(ClassificationType.WORK_TASK_TYPE_TO_PARTY, ClassificationType.PARTY_TO_WORK_TASK_TYPE).contains(taskTypeFeasibility.getRootTaskTypeClassification().getClassificationType())));
        List<TaskTypeFeasibilityDto> partyFeasibilities = MappingFunctions.listToOtherList(partyFeasibilitiesAreTrue.get(true), TaskTypeFeasibility::convertToDto);
        List<TaskTypeFeasibilityDto> assetFeasibilities = MappingFunctions.listToOtherList(partyFeasibilitiesAreTrue.get(false), TaskTypeFeasibility::convertToDto);
        children.add(new TaskTypeFeasibilitySummaryDto(
                partyFeasibilities.stream().allMatch(TaskTypeFeasibilityDto::passes),
                partyFeasibilities,
                "PartyFeasibilities"
        ));
        children.add(new TaskTypeFeasibilitySummaryDto(
                assetFeasibilities.stream().allMatch(TaskTypeFeasibilityDto::passes),
                assetFeasibilities,
                "AssetFeasibilities"
        ));

        boolean passes = nodeAssignmentFeasibilityDtoList.stream().allMatch(NodeAssignmentFeasibilityDto::passes)
                && workSchemaNodeFeasibilityDtoList.stream().allMatch(WorkSchemaNodeFeasibilityDto::passes)
                && partyFeasibilities.stream().allMatch(TaskTypeFeasibilityDto::passes);
        return new FullReportDto(
                getCreationTime(),
                getId(),
                children,
                getCycle().getId(),
                getCycleSubspanCountSnapshot(),
                MappingFunctions.listToOtherList(getCycleSubspanGroupSnapshots(), CycleSubspanGroupSnapshot::convertToDto),
                MappingFunctions.listToOtherList(getTaskTypeClassifications(), TaskTypeClassification::convertToDto),
                passes,
                getReportStatus().name()
        );
    }


    public LocalDateTime getCreationTime() {
        return creationTime;
    }

    public void setCreationTime(LocalDateTime creationTime) {
        this.creationTime = creationTime;
    }

    public Long getId() {
        return id;
    }

    public Cycle getCycle() {
        return cycle;
    }

    public Integer getCycleSubspanCountSnapshot() {
        return cycleSubspanCountSnapshot;
    }

    public List<CycleSubspanGroupSnapshot> getCycleSubspanGroupSnapshots() {
        return cycleSubspanGroupSnapshots;
    }

    public void setCycleSubspanCountSnapshot(Integer cycleSubspanCountSnapshot) {
        this.cycleSubspanCountSnapshot = cycleSubspanCountSnapshot;
    }

    public void setCycle(Cycle cycle) {
        this.cycle = cycle;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Optional<TaskTypeClassification> getWorkTaskTypeClassification(WorkTaskType workTaskType, ClassificationType classificationType) {
        return getTaskTypeClassifications().stream()
                .filter(ttc -> ttc.isClassificationType(classificationType))
                .filter(ttc -> ttc.hasWorkTaskType(workTaskType))
                .findFirst();
    }
}