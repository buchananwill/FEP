package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.DataSummaries.FeasibilityReportDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.*;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Managers.BuildDataQueries;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.ServiceLayers.Repositories.FeasibilityReportRepository;
import com.futuredyme.ServiceLayers.Repositories.NodeAssignmentFeasibilityRepository;
import com.futuredyme.ServiceLayers.Repositories.NodeCycleFeasibilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class FeasibilityReportService {

    private final SingletonBuildManager singletonBuildManager;
    private final FeasibilityReportRepository feasibilityReportRepository;
    private final NodeCycleFeasibilityRepository nodeCycleFeasibilityRepository;
    private final NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository;

    public FeasibilityReportService(SingletonBuildManager singletonBuildManager,
                                    FeasibilityReportRepository feasibilityReportRepository,
                                    NodeCycleFeasibilityRepository nodeCycleFeasibilityRepository,
                                    NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository) {
        this.singletonBuildManager = singletonBuildManager;
        this.feasibilityReportRepository = feasibilityReportRepository;
        this.nodeCycleFeasibilityRepository = nodeCycleFeasibilityRepository;
        this.nodeAssignmentFeasibilityRepository = nodeAssignmentFeasibilityRepository;
    }

    @Transactional
    public FeasibilityReportDto produceFeasibilityReport(Long cycleId) {
        BuildDataQueries buildDataQueries = singletonBuildManager.mockBuild(cycleId);
        FeasibilityReport savedReport = feasibilityReportRepository.saveAndFlush(buildDataQueries.getFeasibilityReport());
        List<NodeCycleFeasibility> nodeCycleFeasibilities = compileNodeSchemaFeasibilities(buildDataQueries, savedReport);
        compileAssignmentFeasibilities(nodeCycleFeasibilities, buildDataQueries, savedReport);
        compileClassificationFeasibilities(buildDataQueries, savedReport);

        return savedReport.convertToDto();
    }

    private void compileClassificationFeasibilities(BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
    }

    private void compileAssignmentFeasibilities(List<NodeCycleFeasibility> nodeCycleFeasibilities, BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
        Map<WorkSchemaNode, NodeCycleFeasibility> nodeToFeasibilityMap = nodeCycleFeasibilities.stream().collect(Collectors.toMap(
                NodeCycleFeasibility::getWorkSchemaNode,
                Function.identity()
        ));

        /*
         * 1. Calculate the local total for that box.
         * 2. Cache this local total.
         * 3. Retrieve all the cached local amounts for parent boxes.
         * 4. Combine the totals.
         * */

        for (NoOverlapDomainBox noOverlapDomainBox : buildDataQueries.getNoOverlapDomainBoxList().stream().filter(box -> box.getDegreeOfNesting() == 0).toList()) {
            Set<NoOverlapDomainBox> queuedBoxes = new HashSet<>();
            Queue<NoOverlapDomainBox> boxQueue = new PriorityQueue<>(Comparator.comparing(NoOverlapDomainBox::getDegreeOfNesting));
            Map<Organization, NodeAssignmentFeasibility> feasibilityMap = new HashMap<>();
            Map<Organization, Integer> localCycleSubspanRequirementMap = new HashMap<>();
            Map<Organization, List<IntegerScalarProduct>> localGroupRequirementMap = new HashMap<>();
            boxQueue.add(noOverlapDomainBox);
            while (!boxQueue.isEmpty()) {
                NoOverlapDomainBox nextBox = boxQueue.poll();
                Set<NoOverlapDomainBox> childBoxes = nextBox.getChildBoxes();
                childBoxes.removeAll(queuedBoxes);
                boxQueue.addAll(childBoxes);
                queuedBoxes.addAll(childBoxes);
                Organization owner = nextBox.getOwner();
                WorkSchemaNodeAssignment workSchemaNodeAssignment = owner.getWorkSchemaNodeAssignment();
                NodeAssignmentFeasibility nodeAssignmentFeasibility = new NodeAssignmentFeasibility(workSchemaNodeAssignment, savedReport);
                List<NodeCycleFeasibility> list = buildDataQueries.getTaskSourceList(nextBox).stream()
                        .map(WorkSchemaNodeTaskSource::getWorkSchemaNode)
                        .map(nodeToFeasibilityMap::get)
                        .toList();

                Integer totalCycleSubspanRequirementThisBox = list.stream()
                        .map(NodeCycleFeasibility::getCycleSubspansRequirement)
                        .reduce(Integer::sum)
                        .orElse(0);
                localCycleSubspanRequirementMap.put(owner, totalCycleSubspanRequirementThisBox);

                List<CycleSubspanGroupSnapshot> groupFeasibilitiesThisBox = list.stream()
                        .map(NodeCycleFeasibility::getCycleSubspanGroupRequirements)
                        .flatMap(List::stream).toList();
                groupFeasibilitiesThisBox.stream().collect(Collectors.groupingBy(nodeCycleSubspanGroupFeasibility -> nodeCycleSubspanGroupFeasibility.getAllocationArea().getDimensionY()))
                        .forEach((size, listOfCounts) -> {
                            Integer totalCount = listOfCounts.stream()
                                    .map(group -> group.getAllocationArea().getDimensionX())
                                    .reduce(Integer::sum)
                                    .orElse(0);
                            IntegerScalarProduct integerScalarProduct = new IntegerScalarProduct(totalCount, size);
                            localGroupRequirementMap.computeIfAbsent(owner, k -> new ArrayList<>()).add(integerScalarProduct);
                        });
                List<Organization> parentList = owner.getClosuresAsChild().stream().map(OrganizationRelationship::getParent).toList();
                Integer totalCycleSubspanRequirementIncludedInherited = parentList.stream()
                        .map(org -> localCycleSubspanRequirementMap.getOrDefault(org, 0))
                        .reduce(Integer::sum)
                        .orElse(0);
                List<IntegerScalarProduct> fullGroupAreaRequirementList = parentList.stream().map(org -> localGroupRequirementMap.getOrDefault(org, new ArrayList<>()))
                        .flatMap(List::stream)
                        .collect(Collectors.groupingBy(IntegerScalarProduct::getDimensionY))
                        .entrySet()
                        .stream()
                        .map(entry -> {
                            Integer totalCountIncludingInherited = entry.getValue().stream().map(IntegerScalarProduct::getDimensionX)
                                    .reduce(Integer::sum)
                                    .orElse(0);
                            return new IntegerScalarProduct(totalCountIncludingInherited, entry.getKey());
                        }).toList();
                nodeAssignmentFeasibility.setCycleSubspanRequirement(totalCycleSubspanRequirementIncludedInherited);
                fullGroupAreaRequirementList.forEach(area -> new CycleSubspanGroupSnapshot(area, nodeAssignmentFeasibility));
                feasibilityMap.put(owner, nodeAssignmentFeasibility);
            }
            nodeAssignmentFeasibilityRepository.saveAllAndFlush(feasibilityMap.values());
        }
    }

    private List<NodeCycleFeasibility> compileNodeSchemaFeasibilities(BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
        List<NoOverlapDomainBox> noOverlapDomainBoxList = buildDataQueries.getNoOverlapDomainBoxList();
        Map<WorkSchemaNode, NodeCycleFeasibility> nodeNodeCycleFeasibilityMap = new HashMap<>();
        for (NoOverlapDomainBox noOverlapDomainBox : noOverlapDomainBoxList) {
            List<WorkSchemaNodeTaskSource> taskSourceList = buildDataQueries.getTaskSourceList(noOverlapDomainBox);
            List<NodeCycleFeasibility> list = taskSourceList.stream()
                    .filter(source -> !nodeNodeCycleFeasibilityMap.containsKey(source.getWorkSchemaNode()))
                    .map(source -> source.joinFeasibilityReport(savedReport))
                    .toList();
            list.forEach(feasibility -> nodeNodeCycleFeasibilityMap.put(feasibility.getWorkSchemaNode(), feasibility));
        }
        List<NodeCycleFeasibility> nodeCycleFeasibilities = savedReport.getNodeCycleFeasibilities();
        return nodeCycleFeasibilityRepository.saveAllAndFlush(nodeCycleFeasibilities);
    }

}
