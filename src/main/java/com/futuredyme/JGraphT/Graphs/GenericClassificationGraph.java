package com.futuredyme.JGraphT.Graphs;

import com.futuredyme.DataStructures.BiMap;
import com.futuredyme.DataStructures.HashBiMap;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.BandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;

import java.util.*;

/**
 * This graph has no explicit requirement for it to only contain a single ProviderRoleType,
 * HOWEVER it implicitly only allows a TypeA to be given a single classification.
 * This means that a TypeA with multiple ProviderRoleType requirements would NOT be able to fully represent its identity.
 * IDEA: We flip the requirement so that it is OneToMany Requirement:WTT, and add "RequirementItem".
 * Now, Many TypeAs will share the same Requirement, and the requirementItem references a providerRoleType.
 * The Classification now references a single Requirement, which then contains zero or more ProviderRoleTypes.
 * 1. Replace the code checking singleton equality with Set.contains() for assessing requirement connectivity.
 * 2. Classification holds a set of RoleType references.
 * 3. Requirement is remodelled to persist this data.
 * */
public class GenericClassificationGraph<TypeA extends LongIdentifiable, TypeB extends LongIdentifiable, Reference> extends BiPartiteGraph<BandwidthClassification<TypeA, TypeB, Reference>, BandwidthClassification<TypeB, TypeA, Reference>, DefaultWeightedEdge> implements BandwidthClassificationGraph<TypeA, TypeB, Reference, DefaultWeightedEdge> {

    private final Map<TypeA, BandwidthClassification<TypeA, TypeB, Reference>> wttToClassificationMap = new HashMap<>();
    private final Map<TypeB, BandwidthClassification<TypeB, TypeA, Reference>> TypeBToClassificationMap = new HashMap<>();
    private final BiMap<
            Map<TypeA, Integer>, // TaskRequest dependent bandwidth map
            LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>>, // Connected Component Layer Map
            LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, List<Integer>> // Output: concurrencyDeltaAndLimitMap.
            > concurrencyDeltaAndLimitQueryCache = new HashBiMap<>();
    private final Map<BandwidthClassification<TypeA, TypeB, Reference>, LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>>> connectedComponentLayerMap = new HashMap<>();

    public GenericClassificationGraph(Class<? extends DefaultWeightedEdge> edgeClass) {
        super(edgeClass);
    }

    public GenericClassificationGraph() {
        super(DefaultWeightedEdge.class);
    }

    @Override
    public boolean addVertex(BiPartiteNode<BandwidthClassification<TypeA, TypeB, Reference>, BandwidthClassification<TypeB, TypeA, Reference>> node) {
        if (node.isTypeA()) {
            node.getTypeAReference().getSetOfT().forEach(wtt -> wttToClassificationMap.put(wtt, node.getTypeAReference()));
        } else {
            BandwidthClassification<TypeB, TypeA, Reference> typeBReference = node.getTypeBReference();
            typeBReference.getSetOfT().forEach(TypeB -> TypeBToClassificationMap.put(TypeB, typeBReference));
        }
        return super.addVertex(node);
    }

    @Override
    public BandwidthClassification<TypeA, TypeB, Reference> getClassificationA(TypeA TypeA) {
        return wttToClassificationMap.get(TypeA);
    }
    @Override
    public BandwidthClassification<TypeB, TypeA, Reference> getClassificationB(TypeB TypeB) {
        return TypeBToClassificationMap.get(TypeB);
    }

    public int getClassificationBandwidth(TypeA TypeA) {
        return getClassificationA(TypeA).getBandwidthOfU();
    }

    public LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> getBreadthFirstConnectedComponent(TypeA TypeA) {
        BandwidthClassification<TypeA, TypeB, Reference> classification = getClassificationA(TypeA);
        if (classification == null) return new LinkedHashMap<>();
        return getBreadthFirstConnectedComponent(classification);
    }

    public LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>>
    getBreadthFirstConnectedComponent(BandwidthClassification<TypeA, TypeB, Reference> classification) {
        BiPartiteNode<BandwidthClassification<TypeA, TypeB, Reference>, BandwidthClassification<TypeB, TypeA, Reference>> node = getaToNodeMap().get(classification);
        if (node == null) return new LinkedHashMap<>();
        return connectedComponentLayerMap.computeIfAbsent(classification, k -> computeConnectedComponentLayersWithRootAs(node));
    }


    public LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, List<Integer>> computeConcurrencyDeltaAndLimitMap(TypeA TypeAThisRequest, Map<TypeA, Integer> TypeABandwidthMap) {
        LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> breadthFirstConnectedComponent = getBreadthFirstConnectedComponent(TypeAThisRequest);
        if (concurrencyDeltaAndLimitQueryCache.containsKey(TypeABandwidthMap, breadthFirstConnectedComponent)) {
            return concurrencyDeltaAndLimitQueryCache.get(TypeABandwidthMap, breadthFirstConnectedComponent);
        }

        LinkedHashMap<Set<BandwidthClassification<TypeA, TypeB, Reference>>, List<Integer>> concurrencyDeltaAndLimitMap = new LinkedHashMap<>();

        int currentDelta = 0;
        int currentLimit = 0;
        for (Map.Entry<Set<BandwidthClassification<TypeA, TypeB, Reference>>, Set<BandwidthClassification<TypeB, TypeA, Reference>>> setSetEntry : breadthFirstConnectedComponent.entrySet()) {
            Set<BandwidthClassification<TypeA, TypeB, Reference>> key = setSetEntry.getKey();
            Set<BandwidthClassification<TypeB, TypeA, Reference>> value = setSetEntry.getValue();
            for (BandwidthClassification<TypeA, TypeB, Reference> classification : key) {
                Set<TypeA> setOfT = classification.getSetOfT();
                for (TypeA TypeA : setOfT) {
                    Integer orDefault = TypeABandwidthMap.getOrDefault(TypeA, 0);
                    currentDelta += orDefault;
                }
            }
            for (BandwidthClassification<TypeB, TypeA, Reference> providerRoleSuitabilityClassification : value) {
                Set<TypeB> setOfT = providerRoleSuitabilityClassification.getSetOfT();
                currentLimit += setOfT.size();
            }
            concurrencyDeltaAndLimitMap.put(key, List.of(currentDelta, currentLimit));
        }

        concurrencyDeltaAndLimitQueryCache.put(TypeABandwidthMap, breadthFirstConnectedComponent, concurrencyDeltaAndLimitMap);

        return concurrencyDeltaAndLimitMap;
    }
}
