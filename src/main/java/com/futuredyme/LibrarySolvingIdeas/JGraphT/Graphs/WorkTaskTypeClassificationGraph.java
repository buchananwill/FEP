package com.futuredyme.LibrarySolvingIdeas.JGraphT.Graphs;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.LibrarySolvingIdeas.JGraphT.Nodes.BiPartiteNode;
import com.futuredyme.Scheduling.DataAnalysis.ProviderRoleSuitabilityClassification;
import com.futuredyme.Scheduling.DataAnalysis.WorkTaskTypeBandwidthClassification;
import org.jgrapht.graph.DefaultWeightedEdge;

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


}
