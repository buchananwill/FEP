package com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels;

import com.futuredyme.Dto.DataSummaries.Feasibility.FeasibilityReportDto;
import com.futuredyme.Entities.Asset.Asset;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Party.Organization.Organization;
import com.futuredyme.Entities.Party.Organization.OrganizationRelationship;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Roles.Asset.AssetRole;
import com.futuredyme.Entities.Roles.Party.Provider.ProviderRole;
import com.futuredyme.Entities.Scheduling.Series.Schema.IntegerScalarProduct;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeAssignment;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNodeTypes;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.WorkTaskTypeResourceRequirement;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.*;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.BandwidthFeasibilityLayer;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.BandwidthFeasibilityLayerItem;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeClassification;
import com.futuredyme.Entities.Scheduling.WorkSchemaFeasibility.Classification.TaskTypeFeasibility;
import com.futuredyme.JGraphT.Graphs.ClassificationGraph;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.Scheduling.Build.Jank.ScheduleBuilderBean;
import com.futuredyme.Scheduling.Build.Managers.BuildDataQueries;
import com.futuredyme.Scheduling.Build.Managers.ScheduleBuilderBeanDataQueries;
import com.futuredyme.Scheduling.DataAnalysis.AssetRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.Classification;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.TaskSources.Interfaces.WorkSchemaNodeTaskSource;
import com.futuredyme.ServiceLayers.Repositories.*;
import jakarta.transaction.Transactional;
import org.jetbrains.annotations.NotNull;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Component
public class FeasibilityReportFulfillment {

    private final WorkSchemaNodeFeasibilityRepository workSchemaNodeFeasibilityRepository;
    private final NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository;
    private final TaskTypeClassificationRepository taskTypeClassificationRepository;
    private final FeasibilityReportRepository feasibilityReportRepository;
    private final TaskTypeClassificationFeasibilityRepository taskTypeClassificationFeasibilityRepository;

    public FeasibilityReportFulfillment(WorkSchemaNodeFeasibilityRepository workSchemaNodeFeasibilityRepository, NodeAssignmentFeasibilityRepository nodeAssignmentFeasibilityRepository, TaskTypeClassificationRepository taskTypeClassificationRepository, FeasibilityReportRepository feasibilityReportRepository, TaskTypeClassificationFeasibilityRepository taskTypeClassificationFeasibilityRepository) {
        this.workSchemaNodeFeasibilityRepository = workSchemaNodeFeasibilityRepository;
        this.nodeAssignmentFeasibilityRepository = nodeAssignmentFeasibilityRepository;
        this.taskTypeClassificationRepository = taskTypeClassificationRepository;
        this.feasibilityReportRepository = feasibilityReportRepository;
        this.taskTypeClassificationFeasibilityRepository = taskTypeClassificationFeasibilityRepository;
    }


    @Transactional
    public FeasibilityReport fulfillReport(ScheduleBuilderBean buildManager, FeasibilityReportDto reportDto) {
        FeasibilityReport savedReport = feasibilityReportRepository.findById(reportDto.id()).orElseThrow();
        ScheduleBuilderBeanDataQueries buildDataQueries = new ScheduleBuilderBeanDataQueries(buildManager, savedReport.getCycle().getId());
        fillInReport(buildDataQueries, savedReport);
        boolean passes = savedReport.convertToFullDto().getPasses();
        savedReport.setReportStatus(passes ? ReportStatus.PASS : ReportStatus.FAIL);
        return feasibilityReportRepository.saveAndFlush(savedReport);

    }

    private void fillInReport(BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
        List<WorkSchemaNodeFeasibility> nodeCycleFeasibilities = compileNodeSchemaFeasibilities(buildDataQueries, savedReport);
        compileAssignmentFeasibilities(nodeCycleFeasibilities, buildDataQueries, savedReport);

        // party feasibilities
        compileClassificationFeasibilities(
                buildDataQueries,
                savedReport,
                buildDataQueries::getPartyBandwidthGraph,
                buildDataQueries::getPartyBasedClassificationSet,
                TaskTypeClassification.Factory::createWttToPartyClassification,
                TaskTypeClassification.Factory::createPartyToWttClassification,
                (map) -> partyMapConsumer(map, savedReport)
        );

        // asset feasibilities
        compileClassificationFeasibilities(
                buildDataQueries,
                savedReport,
                buildDataQueries::getAssetBandwidthGraph,
                buildDataQueries::getAssetBasedClassificationSet,
                TaskTypeClassification.Factory::createWttToAssetClassification,
                TaskTypeClassification.Factory::createAssetToWttClassification,
                (map) -> assetMapConsumer(map, savedReport)
        );
    }



    private void partyMapConsumer(Map<Classification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> bEntityMap, FeasibilityReport savedReport) {
        bEntityMap.values().forEach(ttc -> {
            ttc.setFeasibilityReport(savedReport);
            ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification = ttc.getProviderRoleSuitabilityClassification();
            Set<WorkTaskTypeResourceRequirement> classificationReference = providerRoleSuitabilityClassification.getClassificationReference();
            Predicate<Collection<ProviderRole>> roleListPredicate = (Collection<ProviderRole> list) ->
                    list.stream().anyMatch(role ->
                            classificationReference.stream().anyMatch(workTaskTypeResourceRequirement ->
                                    workTaskTypeResourceRequirement.matchProviderRoleType(role.getType())));
            Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
            // TODO Look at this logic more closely. How do we determine the bounds for availability when parties may have multiple permitted roles?? This method may be double counting?
            int countRelevantAvailabilities = setOfT.stream()
                    .map(Party::getProviderRoles)
                    .filter(roleListPredicate)
                    .mapToInt(prList -> prList.stream().max(Comparator.comparing(pr -> pr.getMaximumAllocationPerCycle(savedReport.getCycle())))
                            .map(pr -> pr.getMaximumAllocationPerCycle(savedReport.getCycle())).orElse(0))
                    .sum();
            ttc.setCycleSubspanTotal(countRelevantAvailabilities);
        });
    }
    private void assetMapConsumer(Map<Classification<Asset, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> bEntityMap, FeasibilityReport savedReport) {
        bEntityMap.values().forEach(ttc -> {
            ttc.setFeasibilityReport(savedReport);
            AssetRoleSuitabilityClassification providerRoleSuitabilityClassification = ttc.getAssetRoleSuitabilityClassification();
            Set<WorkTaskTypeResourceRequirement> classificationReference = providerRoleSuitabilityClassification.getClassificationReference();
            Predicate<AssetRole> rolePredicate = role ->
                    matchAssetRoleAgainstClassificationReference(role, classificationReference);
            Predicate<Collection<AssetRole>> roleListPredicate = (Collection<AssetRole> list) ->
                    list.stream().anyMatch(rolePredicate);
            Set<Asset> setOfT = providerRoleSuitabilityClassification.getSetOfT();
            // TODO Look at this logic more closely. How do we determine the bounds for availability when ASSETs may have multiple permitted roles?? This method may be double counting?
            Function<Collection<AssetRole>, List<AssetRole>> removeUnmatchingRoles = (list) -> list.stream().filter(rolePredicate).toList();
            int countRelevantAvailabilities = setOfT.stream()
                    .map(Asset::getAssetRoles)
                    .map(removeUnmatchingRoles)
                    .filter(list -> !list.isEmpty())
                    .mapToInt(list -> list.stream().map(AssetRole::getAssetRoleAvailabilities).mapToInt(Collection::size).sum())
                    .sum();
            ttc.setCycleSubspanTotal(countRelevantAvailabilities);
        });
    }

    private static boolean matchAssetRoleAgainstClassificationReference(AssetRole role, Set<WorkTaskTypeResourceRequirement> classificationReference) {
        return classificationReference.stream().anyMatch(workTaskTypeResourceRequirement ->
                workTaskTypeResourceRequirement.matchAssetRoleType(role.getType()));
    }


    private List<WorkSchemaNodeFeasibility> compileNodeSchemaFeasibilities(BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
        List<NoOverlapDomainBox> noOverlapDomainBoxList = buildDataQueries.getNoOverlapDomainBoxList();
        Map<WorkSchemaNode, WorkSchemaNodeFeasibility> nodeNodeCycleFeasibilityMap = new HashMap<>();
        for (NoOverlapDomainBox noOverlapDomainBox : noOverlapDomainBoxList) {
            List<WorkSchemaNodeTaskSource> taskSourceList = buildDataQueries.getTaskSourceList(noOverlapDomainBox);
            List<WorkSchemaNodeFeasibility> list = taskSourceList.stream()
                    .filter(source -> !nodeNodeCycleFeasibilityMap.containsKey(source.getWorkSchemaNode()))
                    .map(source -> source.joinFeasibilityReport(savedReport))
                    .toList();
            list.forEach(feasibility -> nodeNodeCycleFeasibilityMap.put(feasibility.getWorkSchemaNode(), feasibility));
        }
        List<WorkSchemaNodeFeasibility> nodeCycleFeasibilities = savedReport.getNodeCycleFeasibilities();
        nodeCycleFeasibilities.forEach(report -> nodeNodeCycleFeasibilityMap.putIfAbsent(report.getWorkSchemaNode(), report));
        List<WorkSchemaNodeFeasibility> newParentNodeList = new ArrayList<>();

        // make a deque, so we can add new nodes and check if they have parents still waiting to be added.
        Deque<WorkSchemaNodeFeasibility> cycleFeasibilities = new ArrayDeque<>(nodeCycleFeasibilities);
        // Loop until the deque is empty
        while (!cycleFeasibilities.isEmpty()) {
            WorkSchemaNodeFeasibility workSchemaNodeFeasibility = cycleFeasibilities.poll();
            Optional<WorkSchemaNode> first = workSchemaNodeFeasibility.getWorkSchemaNode().getClosureManager().getParents(1).stream().findFirst();
            if (first.isPresent()) {
                WorkSchemaNode parentNode = first.get();
                WorkSchemaNodeFeasibility parentReport = nodeNodeCycleFeasibilityMap.computeIfAbsent(parentNode, k -> {
                    WorkSchemaNodeFeasibility newReport = new WorkSchemaNodeFeasibility(parentNode, savedReport);
                    cycleFeasibilities.addLast(newReport);
                    newParentNodeList.add(newReport);
                    return newReport;
                });
                workSchemaNodeFeasibility.setParent(parentReport);
            }

        }
        Comparator<WorkSchemaNodeFeasibility> childClosureComparator = Comparator.comparingInt(ncf -> ncf.getWorkSchemaNode().getClosuresAsChild().size());

        newParentNodeList.sort(childClosureComparator.reversed());

        for (WorkSchemaNodeFeasibility parentReport : newParentNodeList) {
            WorkSchemaNode workSchemaNode = parentReport.getWorkSchemaNode();
            WorkSchemaNodeTypes resolutionMode = workSchemaNode.getResolutionMode();
            if (!Set.of(WorkSchemaNodeTypes.CAROUSEL_GROUP, WorkSchemaNodeTypes.OPEN).contains(resolutionMode)) throw new IllegalArgumentException(String.format("Unexpected node state: all non-open nodes should resolve to a distinct task source. Found: %s", resolutionMode.name()));
            List<WorkSchemaNodeFeasibility> childReportList = parentReport.getChildren();
            childReportList.stream().map(WorkSchemaNodeFeasibility::getCycleSubspanGroupRequirements)
                    .flatMap(List::stream)
                    .map(CycleSubspanGroupSnapshot::getAllocationArea)
                    .collect(Collectors.groupingBy(IntegerScalarProduct::getDimensionY))
                    .forEach((size, listOfAreas) -> {
                        Integer totalCount = listOfAreas.stream().map(IntegerScalarProduct::getDimensionX).reduce(Integer::sum).orElse(0);
                        new CycleSubspanGroupSnapshot(new IntegerScalarProduct(totalCount, size), parentReport);
                    });
            Integer totalCycleSubspanRequirement = childReportList.stream()
                    .map(WorkSchemaNodeFeasibility::getCycleSubspansRequirement)
                    .reduce(Integer::sum)
                    .orElse(0);
            parentReport.setCycleSubspansRequirement(totalCycleSubspanRequirement);

        }

        return workSchemaNodeFeasibilityRepository.saveAllAndFlush(nodeCycleFeasibilities);
    }

    private void compileAssignmentFeasibilities(List<WorkSchemaNodeFeasibility> nodeCycleFeasibilities, BuildDataQueries buildDataQueries, FeasibilityReport savedReport) {
        Map<WorkSchemaNode, WorkSchemaNodeFeasibility> nodeToFeasibilityMap = nodeCycleFeasibilities.stream().collect(Collectors.toMap(
                WorkSchemaNodeFeasibility::getWorkSchemaNode,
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

                // 1.
                List<WorkSchemaNodeFeasibility> list = buildDataQueries.getTaskSourceList(nextBox).stream()
                        .map(WorkSchemaNodeTaskSource::getWorkSchemaNode)
                        .map(nodeToFeasibilityMap::get)
                        .toList();

                Integer totalCycleSubspanRequirementThisBox = list.stream()
                        .map(WorkSchemaNodeFeasibility::getCycleSubspansRequirement)
                        .reduce(Integer::sum)
                        .orElse(0);

                // 2.
                localCycleSubspanRequirementMap.put(owner, totalCycleSubspanRequirementThisBox);

                List<CycleSubspanGroupSnapshot> groupFeasibilitiesThisBox = list.stream()
                        .map(WorkSchemaNodeFeasibility::getCycleSubspanGroupRequirements)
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

                // 3.
                List<Organization> parentList = owner.getClosuresAsChild().stream().map(OrganizationRelationship::getParent).toList();
                Integer totalCycleSubspanRequirementIncludedInherited = parentList.stream()
                        .map(org -> localCycleSubspanRequirementMap.getOrDefault(org, 0))
                        .reduce(Integer::sum)
                        .orElse(0);

                // 4.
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

    private <T extends LongIdentifiable> void compileClassificationFeasibilities(
            BuildDataQueries buildDataQueries,
            FeasibilityReport savedReport,
            Supplier<ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge>> graphSupplier,
            Supplier<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>> wttToTSupplier,
            Function<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> typeAFunction,
            Function<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> typeBFunction,
            Consumer<Map<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification>> bEntitymapConsumer
    ) {
        @NotNull ClassificationGraph<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> bandwidthGraph = graphSupplier.get();
        Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> classificationSet = wttToTSupplier.get();
        Map<WorkTaskType, Integer> workTaskTypeVolumeMap = buildDataQueries.getWorkTaskTypeVolumeMap();
        Map<Boolean, List<BiPartiteNode<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>>> partitionedNodeMap = bandwidthGraph.vertexSet()
                .stream()
                .collect(Collectors.partitioningBy(BiPartiteNode::isTypeA));
        Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> workTaskTypeEntityMap = partitionedNodeMap.get(true)
                .stream()
                .map(BiPartiteNode::getTypeAReference)
                .collect(Collectors.toMap(
                        Function.identity(),
                        typeAFunction
                ));
        Map<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> bEntityMap = partitionedNodeMap.get(false)
                .stream()
                .map(BiPartiteNode::getTypeBReference)
                .collect(Collectors.toMap(
                        Function.identity(),
                        typeBFunction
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

        bEntitymapConsumer.accept(bEntityMap);

        taskTypeClassificationRepository.saveAllAndFlush(workTaskTypeEntityMap.values());
        taskTypeClassificationRepository.saveAllAndFlush(bEntityMap.values());

        Comparator<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> comparator = Comparator.comparing((workTaskTypeTSetClassification -> {
            TaskTypeClassification taskTypeClassification = workTaskTypeEntityMap.get(workTaskTypeTSetClassification);
            Integer cycleSubspanTotal = taskTypeClassification.getCycleSubspanTotal();
            Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> connectedClassifications = bandwidthGraph.getConnectedClassifications(workTaskTypeTSetClassification);
            Integer connectedCapacity = connectedClassifications.stream()
                    .map(bEntityMap::get)
                    .filter(Objects::nonNull)
                    .map(TaskTypeClassification::getCycleSubspanTotal)
                    .reduce(Integer::sum)
                    .orElse(0);
            return connectedCapacity - cycleSubspanTotal;
        }));

        Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, LinkedHashMap<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>>> graphComponentTraversals = classificationSet.stream().collect(Collectors.toMap(
                Function.identity(),
                classification -> bandwidthGraph.getBreadthFirstConnectedComponent(classification, comparator)
        ));

        Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, TaskTypeFeasibility> feasibilityTraversalMap = createFeasibilityTraversalMap(workTaskTypeEntityMap, graphComponentTraversals, bEntityMap, savedReport);
        taskTypeClassificationFeasibilityRepository.saveAllAndFlush(feasibilityTraversalMap.values());

    }

    private <T extends LongIdentifiable> @NotNull Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, TaskTypeFeasibility> createFeasibilityTraversalMap(Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> wttClassificationMap, Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, LinkedHashMap<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>>> breadthFirstLayerMap, Map<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, TaskTypeClassification> partyClassificationMap, FeasibilityReport feasibilityReport) {

        Map<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>, TaskTypeFeasibility> validationTraversalMap = new HashMap<>();

        for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> rootClassification : wttClassificationMap.keySet()) {
            TaskTypeClassification rootTaskTypeClassification = wttClassificationMap.get(rootClassification);
            TaskTypeFeasibility taskTypeFeasibility = new TaskTypeFeasibility(feasibilityReport, rootTaskTypeClassification);
            validationTraversalMap.put(rootClassification, taskTypeFeasibility);
            LinkedHashMap<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> orderedConnectedComponent = breadthFirstLayerMap.get(rootClassification);
            int currentLayer = 0;
            for (Map.Entry<Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>>, Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> setSetEntry : orderedConnectedComponent.entrySet()) {
                Set<Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>>> key = setSetEntry.getKey();
                BandwidthFeasibilityLayer feasibilityLayerA = new BandwidthFeasibilityLayer(taskTypeFeasibility, currentLayer);
                for (Classification<WorkTaskType, T, Set<WorkTaskTypeResourceRequirement>> classification : key) {
                    TaskTypeClassification taskTypeClassificationItem = wttClassificationMap.get(classification);
                    new BandwidthFeasibilityLayerItem(feasibilityLayerA, taskTypeClassificationItem);
                }
                currentLayer++;

                BandwidthFeasibilityLayer feasibilityLayerB = new BandwidthFeasibilityLayer(taskTypeFeasibility, currentLayer);
                Set<Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> value = setSetEntry.getValue();
                for (Classification<T, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> providerRoleSuitabilityClassification : value) {
                    TaskTypeClassification taskTypeClassification = partyClassificationMap.get(providerRoleSuitabilityClassification);
                    new BandwidthFeasibilityLayerItem(feasibilityLayerB, taskTypeClassification);
                }
                currentLayer++;

            }
        }


        return validationTraversalMap;
    }


}
