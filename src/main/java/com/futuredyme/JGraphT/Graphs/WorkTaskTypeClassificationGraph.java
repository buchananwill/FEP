package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;

/**
 * This graph has no explicit requirement for it to only contain a single ProviderRoleType,
 * HOWEVER it implicitly only allows a WorkTaskType to be given a single classification.
 * This means that a WorkTaskType with multiple ProviderRoleType requirements would NOT be able to fully represent its identity.
 * IDEA: We flip the requirement so that it is OneToMany Requirement:WTT, and add "RequirementItem".
 * Now, Many WorkTaskTypes will share the same Requirement, and the requirementItem references a providerRoleType.
 * The Classification now references a single Requirement, which then contains zero or more ProviderRoleTypes.
 * 1. Replace the code checking singleton equality with Set.contains() for assessing requirement connectivity.
 * 2. Classification holds a set of RoleType references.
 * 3. Requirement is remodelled to persist this data.
 * */
public class WorkTaskTypeClassificationGraph extends BiPartiteGraph<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification, DefaultWeightedEdge> {

    private final Map<WorkTaskType, WorkTaskTypeBandwidthClassification> wttToClassificationMap = new HashMap<>();
    private final Map<Party, ProviderRoleSuitabilityClassification> partyToClassificationMap = new HashMap<>();
    private final BiMap<
            Map<WorkTaskType, Integer>, // TaskRequest dependent bandwidth map
            LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>>, // Connected Component Layer Map
            LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, List<Integer>> // Output: concurrencyDeltaAndLimitMap.
            > concurrencyDeltaAndLimitQueryCache = new HashBiMap<>();
    private final Map<WorkTaskTypeBandwidthClassification, LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>>> connectedComponentLayerMap = new HashMap<>();

    public WorkTaskTypeClassificationGraph(Class<? extends DefaultWeightedEdge> edgeClass) {
        super(edgeClass);
    }

    public WorkTaskTypeClassificationGraph() {
        super(DefaultWeightedEdge.class);
    }

    @Override
    public boolean addVertex(BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> node) {
        if (node.isTypeA()) {
            node.getTypeAReference().getSetOfT().forEach(wtt -> wttToClassificationMap.put(wtt, node.getTypeAReference()));
        } else {
            ProviderRoleSuitabilityClassification typeBReference = node.getTypeBReference();
            typeBReference.getSetOfT().forEach(party -> partyToClassificationMap.put(party, typeBReference));
        }
        return super.addVertex(node);
    }

    public WorkTaskTypeBandwidthClassification getClassification(WorkTaskType workTaskType) {
        return wttToClassificationMap.get(workTaskType);
    }
    public ProviderRoleSuitabilityClassification getClassification(Party workTaskType) {
        return partyToClassificationMap.get(workTaskType);
    }

    public int getClassificationBandwidth(WorkTaskType workTaskType) {
        return getClassification(workTaskType).getBandwidthOfU();
    }

    public LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> getBreadthFirstConnectedComponent(WorkTaskType workTaskType) {
        WorkTaskTypeBandwidthClassification classification = getClassification(workTaskType);
        if (classification == null) return new LinkedHashMap<>();
        return getBreadthFirstConnectedComponent(classification);
    }

    public LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> getBreadthFirstConnectedComponent(WorkTaskTypeBandwidthClassification classification) {
        BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> node = getaToNodeMap().get(classification);
        if (node == null) return new LinkedHashMap<>();
        return connectedComponentLayerMap.computeIfAbsent(classification, k -> computeConnectedComponentLayersWithRootAs(node));
    }


    public LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, List<Integer>> computeConcurrencyDeltaAndLimitMap(WorkTaskType workTaskTypeThisRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> breadthFirstConnectedComponent = getBreadthFirstConnectedComponent(workTaskTypeThisRequest);
        if (concurrencyDeltaAndLimitQueryCache.containsKey(workTaskTypeBandwidthMap, breadthFirstConnectedComponent)) {
            return concurrencyDeltaAndLimitQueryCache.get(workTaskTypeBandwidthMap, breadthFirstConnectedComponent);
        }

        LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, List<Integer>> concurrencyDeltaAndLimitMap = new LinkedHashMap<>();

        int currentDelta = 0;
        int currentLimit = 0;
        for (Map.Entry<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> setSetEntry : breadthFirstConnectedComponent.entrySet()) {
            Set<WorkTaskTypeBandwidthClassification> key = setSetEntry.getKey();
            Set<ProviderRoleSuitabilityClassification> value = setSetEntry.getValue();
            for (WorkTaskTypeBandwidthClassification classification : key) {
                Set<WorkTaskType> setOfT = classification.getSetOfT();
                for (WorkTaskType workTaskType : setOfT) {
                    Integer orDefault = workTaskTypeBandwidthMap.getOrDefault(workTaskType, 0);
                    currentDelta += orDefault;
                }
            }
            for (ProviderRoleSuitabilityClassification providerRoleSuitabilityClassification : value) {
                Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                currentLimit += setOfT.size();
            }
            concurrencyDeltaAndLimitMap.put(key, List.of(currentDelta, currentLimit));
        }

        concurrencyDeltaAndLimitQueryCache.put(workTaskTypeBandwidthMap, breadthFirstConnectedComponent, concurrencyDeltaAndLimitMap);

        return concurrencyDeltaAndLimitMap;
    }
}
