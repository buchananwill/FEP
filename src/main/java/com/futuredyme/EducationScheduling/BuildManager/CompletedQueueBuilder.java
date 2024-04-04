package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.List;

public class CompletedQueueBuilder {
    private final CycleBoxCache cycleBoxCache;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistry;

    public CompletedQueueBuilder(CycleBoxCache cycleBoxCache, CycleFactoryRegistryReadOnly cycleFactoryRegistry) {
        this.cycleBoxCache = cycleBoxCache;
        this.cycleFactoryRegistry = cycleFactoryRegistry;
    }

    public List<WorkProjectSeries> buildCompletedCyclesFromHierarchy(KnowledgeLevel knowledgeLevel) {
        List<MultiLayerCycleBox> allBoxes = cycleBoxCache.getAllBoxes();
        List<MultiLayerCycleBox> list = allBoxes.stream().filter(box -> box.getOwner().getName().contains(knowledgeLevel.getLevelOrdinal().toString())).toList();
        return list.stream().map(cycleFactoryRegistry::getFactories).flatMap(List::stream).map(CycleFactory::build).toList();
//        buildFactoryList(list);
    }

}
