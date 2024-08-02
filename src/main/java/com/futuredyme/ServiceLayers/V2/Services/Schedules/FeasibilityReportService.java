package com.futuredyme.ServiceLayers.V2.Services.Schedules;

import com.cosium.spring.data.jpa.entity.graph.domain2.NamedEntityGraph;
import com.futuredyme.Dto.DataSummaries.Feasibility.*;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.ClassificationType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import com.futuredyme.ServiceLayers.Repositories.NodeAssignmentFeasibilityRepository;
import com.futuredyme.ServiceLayers.Repositories.TaskTypeClassificationRepository;
import com.futuredyme.ServiceLayers.Repositories.WorkSchemaNodeFeasibilityRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FeasibilityReportService extends AbstractBaseService<FeasibilityReport, FeasibilityReportDto, Long> {

    private final SingletonBuildManager singletonBuildManager;
    private final FeasibilityReportRepository feasibilityReportRepository;
    private final WorkSchemaNodeFeasibilityRepository workSchemaNodeFeasibilityRepository;
    private final CycleSubspanGroupSnapshotRepository cycleSubspanGroupSnapshotRepository;
    private final NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository;
    private final TaskTypeClassificationRepository taskTypeClassificationRepository;


    public FeasibilityReportService(
            SingletonBuildManager singletonBuildManager,
            FeasibilityReportRepository feasibilityReportRepository,
            WorkSchemaNodeFeasibilityRepository workSchemaNodeFeasibilityRepository,
            CycleSubspanGroupSnapshotRepository cycleSubspanGroupSnapshotRepository, NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository,
            TaskTypeClassificationRepository taskTypeClassificationRepository) {
        this.singletonBuildManager = singletonBuildManager;
        this.feasibilityReportRepository = feasibilityReportRepository;
        this.workSchemaNodeFeasibilityRepository = workSchemaNodeFeasibilityRepository;
        this.cycleSubspanGroupSnapshotRepository = cycleSubspanGroupSnapshotRepository;
        this.nodeAssignmentFeasibilityRepository = nodeAssignmentFeasibilityRepository;
        this.taskTypeClassificationRepository = taskTypeClassificationRepository;
    }

    public FeasibilityReportDto produceFeasibilityReport(Long cycleId) {
        FeasibilityReport savedReport = singletonBuildManager.createAndSaveReport(cycleId, feasibilityReportRepository);
        FeasibilityReportDto feasibilityReportDto = savedReport.convertToDto();
        singletonBuildManager.completeReport(feasibilityReportDto);
        return feasibilityReportDto;
    }


    @Transactional(readOnly = true)
    public FullReportDto getFullFeasibilityReport(Long feasibilityReportId) {
        List<WorkSchemaNodeFeasibilityDto> workSchemaNodeFeasibilities = getWorkSchemaNodeFeasibilities(feasibilityReportId);
        List<NodeAssignmentFeasibilityDto> nodeAssignmentFeasibilities = getNodeAssignmentFeasibilities(feasibilityReportId);
        List<List<TaskTypeClassificationDto>> list = Arrays.stream(ClassificationType.values()).map(value -> getTaskTypeClassifications(feasibilityReportId, value)).toList();

        return feasibilityReportRepository.findById(feasibilityReportId).orElseThrow().convertToFullDto();
    }

    public List<TaskTypeClassificationDto> getTaskTypeClassifications(Long feasibilityReportId, ClassificationType classificationType) {
        NamedEntityGraph namedEntityGraph = null;
        switch (classificationType) {
            case WORK_TASK_TYPE_TO_ASSET, WORK_TASK_TYPE_TO_PARTY -> namedEntityGraph = NamedEntityGraph.fetching(TaskTypeClassification.WITH_WORK_TASK_TYPE_ITEMS);
        }
        List<TaskTypeClassification> byFeasibilityReportId = taskTypeClassificationRepository.findByFeasibilityReport_Id(feasibilityReportId, namedEntityGraph);
        return byFeasibilityReportId.stream().map(TaskTypeClassification::convertToDto).toList();
    }

    @Transactional(readOnly = true)
    public List<NodeAssignmentFeasibilityDto> getNodeAssignmentFeasibilities(Long feasibilityReportId) {
        List<NodeAssignmentFeasibility> byFeasibilityReportId = nodeAssignmentFeasibilityRepository.findByFeasibilityReport_Id(feasibilityReportId);
        return byFeasibilityReportId.stream().map(NodeAssignmentFeasibility::convertToDto).toList();
    }

    @Transactional(readOnly = true)
    public List<WorkSchemaNodeFeasibilityDto> getWorkSchemaNodeFeasibilities(Long feasibilityReportId) {
        List<WorkSchemaNodeFeasibility> byFeasibilityReportId = workSchemaNodeFeasibilityRepository.findByFeasibilityReport_Id(feasibilityReportId);
        List<WorkSchemaNodeFeasibility> rootFeasibilities = workSchemaNodeFeasibilityRepository.findByFeasibilityReport_IdAndParentNull(feasibilityReportId);
        List<CycleSubspanGroupSnapshot> byWorkSchemaNodeFeasibilityIn = cycleSubspanGroupSnapshotRepository.findByWorkSchemaNodeFeasibilityIn(byFeasibilityReportId);
        Map<WorkSchemaNodeFeasibility, List<CycleSubspanGroupSnapshot>> wsnToCsgsListMap = byWorkSchemaNodeFeasibilityIn.stream().collect(Collectors.groupingBy(CycleSubspanGroupSnapshot::getWorkSchemaNodeFeasibility));
        Map<WorkSchemaNodeFeasibility, List<WorkSchemaNodeFeasibility>> parentToChildrenMap = byFeasibilityReportId.stream().collect(Collectors.groupingBy(WorkSchemaNodeFeasibility::getParent));
        List<WorkSchemaNodeFeasibilityDto> list = rootFeasibilities.stream()
                .map(workSchemaNodeFeasibility -> getDtoWithParentToChildrenMapAndCsgsMap(workSchemaNodeFeasibility, parentToChildrenMap, wsnToCsgsListMap))
                .toList();
        return list;

    }

    private WorkSchemaNodeFeasibilityDto getDtoWithParentToChildrenMapAndCsgsMap(WorkSchemaNodeFeasibility workSchemaNodeFeasibility, Map<WorkSchemaNodeFeasibility, List<WorkSchemaNodeFeasibility>> parentToChildrenMap, Map<WorkSchemaNodeFeasibility, List<CycleSubspanGroupSnapshot>> wsnToCsgsListMap) {
        List<WorkSchemaNodeFeasibility> workSchemaNodeFeasibilities = parentToChildrenMap.getOrDefault(workSchemaNodeFeasibility, new ArrayList<>());
        List<WorkSchemaNodeFeasibilityDto> list = workSchemaNodeFeasibilities.stream()
                .map(wsnf -> getDtoWithParentToChildrenMapAndCsgsMap(wsnf, parentToChildrenMap, wsnToCsgsListMap))
                .toList();
        return WorkSchemaNodeFeasibilityDto.extractWithChildrenList(list, workSchemaNodeFeasibility, wsnToCsgsListMap);
    }

    @Override
    protected Function<FeasibilityReportDto, FeasibilityReport> getEntityCreationFunction() {
        return feasibilityReportDto -> {
            FeasibilityReportDto producedFeasibilityReport = produceFeasibilityReport(feasibilityReportDto.cycleId());
            return feasibilityReportRepository.findById(producedFeasibilityReport.id()).orElseThrow();
        };
    }

    @Override
    protected PatchFromDto<FeasibilityReport, FeasibilityReportDto> getPatchingFunction() {
        return (feasibilityReport, feasibilityReportDto) -> feasibilityReport;
    }

    @Override
    protected JpaRepository<FeasibilityReport, Long> getRepository() {
        return feasibilityReportRepository;
    }

    @Override
    protected JpaSpecificationExecutor<FeasibilityReport> getSpecificationExecutor() {
        return feasibilityReportRepository;
    }
}
