package com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.jgrapht.traverse.BreadthFirstIterator;

import java.util.*;

public class WorkTaskTypeClassificationGraph extends BiPartiteGraph<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification, DefaultWeightedEdge> {

    private final Map<WorkTaskType, WorkTaskTypeBandwidthClassification> wttToClassificationMap = new HashMap<>();
    private final Map<Party, ProviderRoleSuitabilityClassification> partyToClassificationMap = new HashMap<>();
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

    public LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> getOrderedConnectedComponent(WorkTaskType workTaskType) {
        WorkTaskTypeBandwidthClassification classification = getClassification(workTaskType);
        BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> node = getaToNodeMap().get(classification);
        return connectedComponentLayerMap.computeIfAbsent(classification, k -> computeComponentLayersWithRootAs(node));
    }

    private LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> computeComponentLayersWithRootAs(BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> node) {
        boolean currentType = node.isTypeA();
        int currentDepth = 0;
        Set<WorkTaskTypeBandwidthClassification> leftSet = new HashSet<>();
        Set<ProviderRoleSuitabilityClassification> rightSet = new HashSet<>();
        if (!currentType) throw new IllegalArgumentException("Must start at WorkTaskType classification node.");
        BreadthFirstIterator<BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification>, DefaultWeightedEdge> iterator = new BreadthFirstIterator<>(this);
        LinkedHashMap<Set<WorkTaskTypeBandwidthClassification>, Set<ProviderRoleSuitabilityClassification>> responseMap = new LinkedHashMap<>();

        while (iterator.hasNext()) {
            BiPartiteNode<WorkTaskTypeBandwidthClassification, ProviderRoleSuitabilityClassification> next = iterator.next();
            int nextDepth = iterator.getDepth(next);
            if (nextDepth != currentDepth && nextDepth % 2 == 0) {
                responseMap.put(leftSet, rightSet);
                leftSet = new HashSet<>();
                rightSet = new HashSet<>();
            }
            if (nextDepth % 2 == 0) {
                leftSet.add(next.getTypeAReference());
            } else {
                rightSet.add(next.getTypeBReference());
            }
        }
        if (!responseMap.containsKey(leftSet)) responseMap.put(leftSet, rightSet);
        return responseMap;
    }


}
