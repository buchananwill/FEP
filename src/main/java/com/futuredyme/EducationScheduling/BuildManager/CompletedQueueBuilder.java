package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;
import com.futuredyme.EducationScheduling.Cycle.AbstractSchemaNodeFactory;
import com.futuredyme.EducationScheduling.Cycle.WorkProjectSeriesFactory;
import com.futuredyme.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.EducationScheduling.Cycle.WorkSchemaNodeTaskSource;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;

import java.util.List;
import java.util.Objects;

public class CompletedQueueBuilder {
    private final CycleBoxCache cycleBoxCache;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistry;

    public CompletedQueueBuilder(CycleBoxCache cycleBoxCache, CycleFactoryRegistryReadOnly cycleFactoryRegistry) {
        this.cycleBoxCache = cycleBoxCache;
        this.cycleFactoryRegistry = cycleFactoryRegistry;
    }

    public List<WorkProjectSeries> buildCompletedCyclesFromHierarchy(KnowledgeLevel knowledgeLevel) {
        List<NoOverlapDomainBox> allBoxes = cycleBoxCache.getAllBoxes();
        List<NoOverlapDomainBox> list = allBoxes.stream().filter(box -> box.getOwner().getName().contains(knowledgeLevel.getLevelOrdinal().toString())).toList();
        return list.stream().map(cycleFactoryRegistry::getFactories).flatMap(List::stream)
                .map(source -> {
                    if (source instanceof AbstractSchemaNodeFactory concreteDescendant) return concreteDescendant;
                    else return null;
                })
                .filter(Objects::nonNull)
                .map(AbstractSchemaNodeFactory::build)
                .flatMap(List::stream)
                .toList();
    }

}
