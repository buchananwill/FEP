package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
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
public class WorkTaskTypeClassificationGraph_ extends BiPartiteGraph<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>, DefaultWeightedEdge> implements BandwidthClassificationGraph<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>, DefaultWeightedEdge> {

    private final Map<WorkTaskType, BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> wttToClassificationMap = new HashMap<>();
    private final Map<Party, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> partyToClassificationMap = new HashMap<>();
    private final BiMap<
            Map<WorkTaskType, Integer>, // TaskRequest dependent bandwidth map
            LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>>, // Connected Component Layer Map
            LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> // Output: concurrencyDeltaAndLimitMap.
            > concurrencyDeltaAndLimitQueryCache = new HashBiMap<>();
    private final Map<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>>> connectedComponentLayerMap = new HashMap<>();

    public WorkTaskTypeClassificationGraph_(Class<? extends DefaultWeightedEdge> edgeClass) {
        super(edgeClass);
    }

    public WorkTaskTypeClassificationGraph_() {
        super(DefaultWeightedEdge.class);
    }

    @Override
    public boolean addVertex(BiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> node) {
        if (node.isTypeA()) {
            node.getTypeAReference().getSetOfT().forEach(wtt -> wttToClassificationMap.put(wtt, node.getTypeAReference()));
        } else {
            BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> typeBReference = node.getTypeBReference();
            typeBReference.getSetOfT().forEach(party -> partyToClassificationMap.put(party, typeBReference));
        }
        return super.addVertex(node);
    }

    public BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> getClassification(WorkTaskType workTaskType) {
        return wttToClassificationMap.get(workTaskType);
    }
    public BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> getClassification(Party party) {
        return partyToClassificationMap.get(party);
    }

    public int getClassificationBandwidth(WorkTaskType workTaskType) {
        return getClassification(workTaskType).getBandwidthOfU();
    }

    public LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> getBreadthFirstConnectedComponent(WorkTaskType workTaskType) {
        BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification = getClassification(workTaskType);
        if (classification == null) return new LinkedHashMap<>();
        return getBreadthFirstConnectedComponent(classification);
    }

    public LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>>
    getBreadthFirstConnectedComponent(BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification) {
        BiPartiteNode<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>, BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> node = getaToNodeMap().get(classification);
        if (node == null) return new LinkedHashMap<>();
        return connectedComponentLayerMap.computeIfAbsent(classification, k -> computeConnectedComponentLayersWithRootAs(node));
    }


    public LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> computeConcurrencyDeltaAndLimitMap(WorkTaskType workTaskTypeThisRequest, Map<WorkTaskType, Integer> workTaskTypeBandwidthMap) {
        LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> breadthFirstConnectedComponent = getBreadthFirstConnectedComponent(workTaskTypeThisRequest);
        if (concurrencyDeltaAndLimitQueryCache.containsKey(workTaskTypeBandwidthMap, breadthFirstConnectedComponent)) {
            return concurrencyDeltaAndLimitQueryCache.get(workTaskTypeBandwidthMap, breadthFirstConnectedComponent);
        }

        LinkedHashMap<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, List<Integer>> concurrencyDeltaAndLimitMap = new LinkedHashMap<>();

        int currentDelta = 0;
        int currentLimit = 0;
        for (Map.Entry<Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>>, Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>>> setSetEntry : breadthFirstConnectedComponent.entrySet()) {
            Set<BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>>> key = setSetEntry.getKey();
            Set<BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>>> value = setSetEntry.getValue();
            for (BandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> classification : key) {
                Set<WorkTaskType> setOfT = classification.getSetOfT();
                for (WorkTaskType workTaskType : setOfT) {
                    Integer orDefault = workTaskTypeBandwidthMap.getOrDefault(workTaskType, 0);
                    currentDelta += orDefault;
                }
            }
            for (BandwidthClassification<Party, WorkTaskType, Set<WorkTaskTypeResourceRequirement>> providerRoleSuitabilityClassification : value) {
                Set<Party> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                currentLimit += setOfT.size();
            }
            concurrencyDeltaAndLimitMap.put(key, List.of(currentDelta, currentLimit));
        }

        concurrencyDeltaAndLimitQueryCache.put(workTaskTypeBandwidthMap, breadthFirstConnectedComponent, concurrencyDeltaAndLimitMap);

        return concurrencyDeltaAndLimitMap;
    }
}
