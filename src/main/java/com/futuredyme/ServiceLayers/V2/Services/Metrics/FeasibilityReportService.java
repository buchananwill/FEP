package com.futuredyme.ServiceLayers.V2.Services.Metrics;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportFullDto;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.*;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeClassificationGraph;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Managers.BuildDataQueries;
import com.futuredyme.Scheduling.Build.Managers.SingletonBuildManager;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.ServiceLayers.Repositories.*;
import org.jetbrains.annotations.NotNull;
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
    private final TaskTypeClassificationRepository taskTypeClassificationRepository;
    private final TaskTypeClassificationFeasibilityRepository taskTypeClassificationFeasibilityRepository;

    public FeasibilityReportService(SingletonBuildManager singletonBuildManager,
                                    FeasibilityReportRepository feasibilityReportRepository,
                                    NodeCycleFeasibilityRepository nodeCycleFeasibilityRepository,
                                    NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository,
                                    TaskTypeClassificationRepository taskTypeClassificationRepository,
                                    TaskTypeClassificationFeasibilityRepository taskTypeClassificationFeasibilityRepository) {
        this.singletonBuildManager = singletonBuildManager;
        this.feasibilityReportRepository = feasibilityReportRepository;
        this.nodeCycleFeasibilityRepository = nodeCycleFeasibilityRepository;
        this.nodeAssignmentFeasibilityRepository = nodeAssignmentFeasibilityRepository;
        this.taskTypeClassificationRepository = taskTypeClassificationRepository;
        this.taskTypeClassificationFeasibilityRepository = taskTypeClassificationFeasibilityRepository;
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

    @Transactional(readOnly = true)
    public FeasibilityReportFullDto getFullFeasibilityReport(Long feasibilityReportId) {
        return feasibilityReportRepository.findById(feasibilityReportId).orElseThrow().convertToFullDto();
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
        nodeCycleFeasibilities.forEach(report -> nodeNodeCycleFeasibilityMap.putIfAbsent(report.getWorkSchemaNode(), report));
        List<NodeCycleFeasibility> newParentNodeList = new ArrayList<>();

        // make a deque, so we can add new nodes and check if they have parents still waiting to be added.
        Deque<NodeCycleFeasibility> cycleFeasibilities = new ArrayDeque<>(nodeCycleFeasibilities);
        // Loop until the deque is empty
        while (!cycleFeasibilities.isEmpty()) {
            NodeCycleFeasibility nodeCycleFeasibility = cycleFeasibilities.poll();
            Optional<WorkSchemaNode> first = nodeCycleFeasibility.getWorkSchemaNode().getClosureManager().getParents(1).stream().findFirst();
            if (first.isPresent()) {
                WorkSchemaNode parentNode = first.get();
                NodeCycleFeasibility parentReport = nodeNodeCycleFeasibilityMap.computeIfAbsent(parentNode, k -> {
                    NodeCycleFeasibility newReport = new NodeCycleFeasibility(parentNode, savedReport);
                    cycleFeasibilities.addLast(newReport);
                    newParentNodeList.add(newReport);
                    return newReport;
                });
                nodeCycleFeasibility.setParent(parentReport);
            }

        }
        Comparator<NodeCycleFeasibility> childClosureComparator = Comparator.comparingInt(ncf -> ncf.getWorkSchemaNode().getClosuresAsChild().size());

        newParentNodeList.sort(childClosureComparator.reversed());

        for (NodeCycleFeasibility parentReport : newParentNodeList) {
            WorkSchemaNode workSchemaNode = parentReport.getWorkSchemaNode();
            WorkSchemaNodeTypes resolutionMode = workSchemaNode.getResolutionMode();
            if (!Set.of(WorkSchemaNodeTypes.CAROUSEL_GROUP, WorkSchemaNodeTypes.OPEN).contains(resolutionMode)) throw new IllegalArgumentException(String.format("Unexpected node state: all non-open nodes should resolve to a distinct task source. Found: %s", resolutionMode.name()));
            List<NodeCycleFeasibility> childReportList = parentReport.getChildren();
            childReportList.stream().map(NodeCycleFeasibility::getCycleSubspanGroupRequirements)
                    .flatMap(List::stream)
                    .map(CycleSubspanGroupSnapshot::getAllocationArea)
                    .collect(Collectors.groupingBy(IntegerScalarProduct::getDimensionY))
                    .forEach((size, listOfAreas) -> {
                        Integer totalCount = listOfAreas.stream().map(IntegerScalarProduct::getDimensionX).reduce(Integer::sum).orElse(0);
                        new CycleSubspanGroupSnapshot(new IntegerScalarProduct(totalCount, size), parentReport);
                    });
            Integer totalCycleSubspanRequirement = childReportList.stream()
                    .map(NodeCycleFeasibility::getCycleSubspansRequirement)
                    .reduce(Integer::sum)
                    .orElse(0);
            parentReport.setCycleSubspansRequirement(totalCycleSubspanRequirement);

        }

        return nodeCycleFeasibilityRepository.saveAllAndFlush(nodeCycleFeasibilities);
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

    private void compileClassificationFeasibilities(BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
        WorkTaskTypeClassificationGraph bandwidthGraph = buildDataQueries.getBandwidthGraph();
        Set<WorkTaskTypeBandwidthClassification> classificationSet = buildDataQueries.getClassificationSet();
        Map<WorkTaskType, Integer> workTaskTypeVolumeMap = buildDataQueries.getWorkTaskTypeVolumeMap();
        Map<Boolean, List<BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>>> partitionedNodeMap = bandwidthGraph.vertexSet()
                .stream()
                .collect(Collectors.partitioningBy(BiPartiteNode::isTypeA));
        Map<WorkTaskTypeBandwidthClassification, TaskTypeClassification> workTaskTypeEntityMap = partitionedNodeMap.get(true)
                .stream()
                .map(BiPartiteNode::getTypeAReference)
                .collect(Collectors.toMap(
                        Function.identity(),
                        TaskTypeClassification::new
                ));
        Map<ProviderRoleSuitabilityClassification, TaskTypeClassification> partyEntityMap = partitionedNodeMap.get(false)
                .stream()
                .map(BiPartiteNode::getTypeBReference)
                .collect(Collectors.toMap(
                        Function.identity(),
                        TaskTypeClassification::new
                ));

        workTaskTypeEntityMap.values().forEach(ttc -> {
            ttc.setFeasibilityReport(savedReport);
            int totalCycleSubspanVolume = ttc.getWorkTaskTypeBandwidthClassification()
                    .getSetOfT()
                    .stream()
                    .mapToInt(wtt -> workTaskTypeVolumeMap.getOrDefault(wtt, 0))
                    .reduce(Integer::sum)
                    .orElse(0);
            ttc.setCycleSubspanTotal(totalCycleSubspanVolume);
        });

        partyEntityMap.values().forEach(ttc -> {
            ttc.setFeasibilityReport(savedReport);
            ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification = ttc.getProviderRoleSuitabilityClassification();
                Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                long countRelevantAvailabilities = setOfT.stream().map(Party::getProviderRoleAvailabilities)
                        .flatMap(Collection::stream)
                        .filter(availability -> availability.getProviderRole().getType().equals(providerRoleSuitabilityClassification.getClassificationReference()))
                        .count();
                ttc.setCycleSubspanTotal((int) countRelevantAvailabilities);
        });

        taskTypeClassificationRepository.saveAllAndFlush(workTaskTypeEntityMap.values());
        taskTypeClassificationRepository.saveAllAndFlush(partyEntityMap.values());

        Map<WorkTaskTypeBandwidthClassification, LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>>> graphComponentTraversals = classificationSet.stream().collect(Collectors.toMap(
                Function.identity(),
                bandwidthGraph::getBreadthFirstConnectedComponent
        ));

        Map<WorkTaskTypeBandwidthClassification, TaskTypeClassificationFeasibility> feasibilityTraversalMap = createFeasibilityTraversalMap(workTaskTypeEntityMap, graphComponentTraversals, partyEntityMap, savedReport);
        taskTypeClassificationFeasibilityRepository.saveAllAndFlush(feasibilityTraversalMap.values());

    }

    private @NotNull Map<WorkTaskTypeBandwidthClassification, TaskTypeClassificationFeasibility> createFeasibilityTraversalMap(Map<WorkTaskTypeBandwidthClassification, TaskTypeClassification> wttClassificationMap, Map<WorkTaskTypeBandwidthClassification, LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>>> breadthFirstLayerMap, Map<ProviderRoleSuitabilityClassification, TaskTypeClassification> partyClassificationMap, FeasibilityReport feasibilityReport) {

        Map<WorkTaskTypeBandwidthClassification, TaskTypeClassificationFeasibility> validationTraversalMap = new HashMap<>();

        for (WorkTaskTypeBandwidthClassification rootClassification : wttClassificationMap.keySet()) {
            TaskTypeClassification rootTaskTypeClassification = wttClassificationMap.get(rootClassification);
            TaskTypeClassificationFeasibility taskTypeClassificationFeasibility = new TaskTypeClassificationFeasibility(feasibilityReport, rootTaskTypeClassification);
            validationTraversalMap.put(rootClassification, taskTypeClassificationFeasibility);
            LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> orderedConnectedComponent = breadthFirstLayerMap.get(rootClassification);
            int currentLayer = 0;
            for (Map.Entry<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> setSetEntry : orderedConnectedComponent.entrySet()) {
                Set<WorkTaskTypeBandwidthClassification> key = setSetEntry.getKey();
                BandwidthFeasibilityLayer feasibilityLayerA = new BandwidthFeasibilityLayer(taskTypeClassificationFeasibility, currentLayer);
                for (WorkTaskTypeBandwidthClassification classification : key) {
                    TaskTypeClassification taskTypeClassificationItem = wttClassificationMap.get(classification);
                    new BandwidthFeasibilityLayerItem(feasibilityLayerA, taskTypeClassificationItem);
                }
                currentLayer++;

                BandwidthFeasibilityLayer feasibilityLayerB = new BandwidthFeasibilityLayer(taskTypeClassificationFeasibility, currentLayer);
                Set<ProviderRoleSuitabilityClassification> value = setSetEntry.getValue();
                for (ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification : value) {
                    TaskTypeClassification taskTypeClassification = partyClassificationMap.get(providerRoleSuitabilityClassification);
                    new BandwidthFeasibilityLayerItem(feasibilityLayerB, taskTypeClassification);
                }
                currentLayer++;

            }
        }


        return validationTraversalMap;
    }

}
