package com.futuredyme.Scheduling.DataAnalysis;

import com.futuredyme.Entities.Party.Party;
import com.futuredyme.Entities.Scheduling.Work.Type.ResourceRequirementItem;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeResourceRequirement;
import com.futuredyme.JGraphT.Graphs.WorkTaskTypeToPartyClassificationGraph;

import java.util.*;
import java.util.stream.Collectors;


public class WorkTaskTypeBandwidthClassification extends AbstractBandwidthClassification<WorkTaskType, Party, Set<WorkTaskTypeResourceRequirement>> implements WorkTaskTypeToPartyClassificationGraph.WTTP {
    private final Set<WorkTaskType> setOfT;
    private Map.Entry<Map<ResourceRequirementItem, Set<Party>>, Set<WorkTaskType>> classificationEntry;
    private final Set<Party> setOfU;
    private final WorkTaskTypeResourceRequirement classificationReference;

    public WorkTaskTypeBandwidthClassification(Set<WorkTaskType> tSet, Set<Party> uSet) {
        this.setOfT = tSet;
        this.setOfU = uSet;
        this.classificationReference = tSet.stream().map(WorkTaskType::getWorkTaskTypeResourceRequirement).findFirst().orElseThrow();
    }

    public WorkTaskTypeBandwidthClassification(Map.Entry<Map<ResourceRequirementItem, Set<Party>>, Set<WorkTaskType>> classificationEntry) {
        this.setOfT = Set.copyOf(classificationEntry.getValue());
        this.classificationEntry = classificationEntry;
        List<WorkTaskTypeResourceRequirement> list = classificationEntry.getKey().keySet()
                .stream()
                .map(ResourceRequirementItem::getWorkTaskTypeResourceRequirement)
                .toList();
        if (list.size() != 1) throw new IllegalArgumentException("WorkTaskTypes must form a classification in reference to a single WorkTaskTypeResourceRequirement. Found: " + list.size());
        classificationReference = list.get(0);
        setOfU = classificationEntry.getKey().values().stream()
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
    }

    public Set<WorkTaskType> getSetOfT() {
        return setOfT;
    }

    @Override
    public Set<WorkTaskTypeResourceRequirement> getClassificationReference() {
        return Set.of(classificationReference);
    }

    public Set<Party> getSetOfU() {
        return setOfU;
    }




}
