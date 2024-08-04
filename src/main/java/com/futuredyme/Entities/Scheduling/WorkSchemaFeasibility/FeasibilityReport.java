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
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@NamedEntityGraph(
        name = FeasibilityReport.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "creationTime"),
                @NamedAttributeNode(value = "reportStatus"),
                @NamedAttributeNode(value = "nodeAssignmentFeasibilities", subgraph = "nodeAssignmentFeasibilities.subgraph"),
                @NamedAttributeNode(value = "nodeCycleFeasibilities", subgraph = "workSchemaNodeFeasibilities.subgraph"),
                @NamedAttributeNode(value = "cycleSubspanCountSnapshot"),
                @NamedAttributeNode(value = "cycle"),
                @NamedAttributeNode(value = "taskTypeClassificationFeasibilities", subgraph = "taskTypeClassificationFeasibilities.subgraph"),
                @NamedAttributeNode(value = "feasibilityReportCsgSnapshots", subgraph = "cycleSubspanGroupSnapshot.subgraph"),
                @NamedAttributeNode(value = "taskTypeClassifications")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "workSchemaNodeFeasibilities.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("workSchemaNode"),
                                @NamedAttributeNode("cycleSubspansRequirement"),
                                @NamedAttributeNode(value = "cycleSubspanGroupRequirements", subgraph = "cycleSubspanGroupSnapshot.subgraph"),
//                                @NamedAttributeNode(value = "children", subgraph = "workSchemaNodeFeasibilities.subgraph"),
                        }
                ),
                @NamedSubgraph(
                        name = "nodeAssignmentFeasibilities.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("cycleSubspanRequirement"),
                                @NamedAttributeNode("workSchemaNodeAssignment"),
                                @NamedAttributeNode(value = "cycleSubspanGroupSnapshots", subgraph = "cycleSubspanGroupSnapshot.subgraph"),
                        }
                ),
                @NamedSubgraph(
                        name = "cycleSubspanGroupSnapshot.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode("allocationArea")
                        }
                ),
                @NamedSubgraph(
                        name = "taskTypeClassificationFeasibilities.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "rootTaskTypeClassification", subgraph = "taskTypeClassification.subgraph"),
                                @NamedAttributeNode(value = "bandwidthFeasibilityLayers", subgraph = "bandwidthFeasibilityLayers.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "taskTypeClassification.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "cycleSubspanTotal"),
                                @NamedAttributeNode(value = "taskTypeClassificationItems", subgraph = "taskTypeClassificationItem.subgraph"),
                                @NamedAttributeNode(value = "partyClassificationItems", subgraph = "partyClassificationItem.subgraph"),
                                @NamedAttributeNode(value = "assetClassificationItems", subgraph = "assetClassificationItem.subgraph"),
                                @NamedAttributeNode(value = "classificationType")
                        }
                ),
                @NamedSubgraph(
                        name = "bandwidthFeasibilityLayers.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "layerOrdinal"),
                                @NamedAttributeNode(value = "bandwidthFeasibilityLayerItems", subgraph = "bandwidthFeasibilityLayerItem")
                        }
                ),
                @NamedSubgraph(
                        name = "bandwidthFeasibilityLayerItem",
                        attributeNodes = {
                                @NamedAttributeNode(value = "taskTypeClassification", subgraph = "taskTypeClassification.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "taskTypeClassificationItem.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "workTaskType")
                        }
                ),
                @NamedSubgraph(
                        name = "partyClassificationItem.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "party")
                        }
                ),
                @NamedSubgraph(
                        name = "assetClassificationItem.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "asset")
                        }
                )
        }
)
@Entity
@Table(name = "feasibility_report")
public class FeasibilityReport implements SelfSerializing<FeasibilityReport, FeasibilityReportDto, Long> {

    public static final String GRAPH = "FeasibilityReport.graph";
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
    @Fetch(FetchMode.SUBSELECT)
    private List<NodeAssignmentFeasibility> nodeAssignmentFeasibilities = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<WorkSchemaNodeFeasibility> nodeCycleFeasibilities = new ArrayList<>();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "cycle_id", nullable = false)
    private Cycle cycle;

    @Column(name = "cycle_subspan_count_snapshot", nullable = false)
    private Integer cycleSubspanCountSnapshot;

    @OneToMany(mappedBy = "feasibilityReport")
    @Fetch(FetchMode.SUBSELECT)
    private List<TaskTypeFeasibility> taskTypeClassificationFeasibilities = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<CycleSubspanGroupSnapshot> feasibilityReportCsgSnapshots = new ArrayList<>();

    @OneToMany(mappedBy = "feasibilityReport", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @Fetch(FetchMode.SUBSELECT)
    private List<TaskTypeClassification> taskTypeClassifications = new ArrayList<>();

    public FeasibilityReport(@NotNull Cycle cycle) {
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

    public static FullReportDto convertToFullDto(
            FeasibilityReport report,
            List<WorkSchemaNodeFeasibilityDto> workSchemaNodeFeasibilities,
            List<NodeAssignmentFeasibilityDto> nodeAssignmentFeasibilities,
            List<TaskTypeClassificationDto> ttcList,
            List<TaskTypeFeasibility> taskTypeFeasibilityList
    ) {
        List<NestedReportItemReportItem<?>> children = new ArrayList<>();

        // 1. WorkSchemaNode feasibility OPTIMIZED
        children.add(new WorkSchemaNodeFeasibilitySummaryDto(
                workSchemaNodeFeasibilities.stream().allMatch(WorkSchemaNodeFeasibilityDto::passes),
                workSchemaNodeFeasibilities
        ));

        // 2. Assignment Feasibility OPTIMIZED
        children.add(new NodeAssignmentFeasibilitySummaryDto(
                nodeAssignmentFeasibilities.stream().allMatch(NodeAssignmentFeasibilityDto::passes),
                nodeAssignmentFeasibilities));

        // 3. TaskTypeClassification feasibility
        Map<Boolean, List<TaskTypeFeasibility>> partyFeasibilitiesAreTrue = taskTypeFeasibilityList.stream()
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

        boolean passes = nodeAssignmentFeasibilities.stream().allMatch(NodeAssignmentFeasibilityDto::passes)
                && workSchemaNodeFeasibilities.stream().allMatch(WorkSchemaNodeFeasibilityDto::passes)
                && partyFeasibilities.stream().allMatch(TaskTypeFeasibilityDto::passes);
        return new FullReportDto(
                report.getCreationTime(),
                report.getId(),
                children,
                report.getCycle().getId(),
                report.getCycleSubspanCountSnapshot(),
                MappingFunctions.listToOtherList(report.getFeasibilityReportCsgSnapshots(), CycleSubspanGroupSnapshot::convertToDto),
                ttcList,
                passes,
                report.getReportStatus().name()
        );
    }

    @Override
    public FeasibilityReportDto convertToDto() {
        return new FeasibilityReportDto(
                getCreationTime(),
                getId(),
                getCycle().getId(),
                getCycleSubspanCountSnapshot(),
                getFeasibilityReportCsgSnapshots().stream().
                        map(CycleSubspanGroupSnapshot::convertToDto)
                        .toList(),
                getReportStatus().toString()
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

    public List<CycleSubspanGroupSnapshot> getFeasibilityReportCsgSnapshots() {
        return feasibilityReportCsgSnapshots;
    }

    public ReportStatus getReportStatus() {
        return reportStatus;
    }

    public void setReportStatus(ReportStatus reportStatus) {
        this.reportStatus = reportStatus;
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

    public FullReportDto convertToFullDto() {
        List<NestedReportItemReportItem<?>> children = new ArrayList<>();

        // 1. WorkSchemaNode feasibility OPTIMIZED
        List<WorkSchemaNodeFeasibilityDto> workSchemaNodeFeasibilityDtoList = MappingFunctions.listToOtherList(getNodeCycleFeasibilities().stream().filter(ncf -> ncf.getParent() == null).toList(), WorkSchemaNodeFeasibility::convertToDto);
        children.add(new WorkSchemaNodeFeasibilitySummaryDto(
                workSchemaNodeFeasibilityDtoList.stream().allMatch(WorkSchemaNodeFeasibilityDto::passes),
                workSchemaNodeFeasibilityDtoList
        ));

        // 2. Assignment Feasibility OPTIMIZED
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
                MappingFunctions.listToOtherList(getFeasibilityReportCsgSnapshots(), CycleSubspanGroupSnapshot::convertToDto),
                MappingFunctions.listToOtherList(getTaskTypeClassifications(), TaskTypeClassification::convertToDto),
                passes,
                getReportStatus().name()
        );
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

    public List<TaskTypeClassification> getTaskTypeClassifications() {
        return taskTypeClassifications;
    }

    public void setTaskTypeClassifications(List<TaskTypeClassification> taskTypeClassifications) {
        this.taskTypeClassifications = taskTypeClassifications;
    }

    public Optional<TaskTypeClassification> getWorkTaskTypeClassification(WorkTaskType workTaskType, ClassificationType classificationType) {
        return getTaskTypeClassifications().stream()
                .filter(ttc -> ttc.isClassificationType(classificationType))
                .filter(ttc -> ttc.hasWorkTaskType(workTaskType))
                .findFirst();
    }
}