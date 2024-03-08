package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools.CycleBoxCache;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleFactoryRegistryReadOnly;
import com.futuredyme.Data.Domain.EducationScheduling.Cycle.CycleTessellatable;
import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;

import java.util.List;

public class CompletedQueueBuilder {
    private final CycleBoxCache cycleBoxCache;
    private final CycleFactoryRegistryReadOnly cycleFactoryRegistry;

    public CompletedQueueBuilder(CycleBoxCache cycleBoxCache, CycleFactoryRegistryReadOnly cycleFactoryRegistry) {
        this.cycleBoxCache = cycleBoxCache;
        this.cycleFactoryRegistry = cycleFactoryRegistry;
    }

    public void buildCompletedCycles(KnowledgeLevel serviceProductGroup) {

        MultiLayerCycleBox academicLevelBox = cycleBoxCache.getYearGroupBox(serviceProductGroup);
        List<? extends CycleFactory> academicLevelFactories = cycleFactoryRegistry.getFactories(academicLevelBox);

        if (academicLevelBox != null && !academicLevelFactories.isEmpty()) {
            academicLevelFactories.stream().map(CycleFactory::build).map(CycleTessellatable::new).forEach(academicLevelBox::add);
        }

        List<MultiLayerCycleBox> intersectingBoxList = cycleBoxCache.getIntersectingBoxes(serviceProductGroup);
        buildFactoryList(intersectingBoxList);

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxCache.getFormGroupBoxes(serviceProductGroup);
        buildFactoryList(formGroupBoxes);

    }

    public List<WorkProjectSeries> buildCompletedCyclesFromHierarchy(KnowledgeLevel knowledgeLevel) {
        List<MultiLayerCycleBox> allBoxes = cycleBoxCache.getAllBoxes();
        List<MultiLayerCycleBox> list = allBoxes.stream().filter(box -> box.getOwner().getName().contains(knowledgeLevel.getLevelOrdinal().toString())).toList();
        return list.stream().map(cycleFactoryRegistry::getFactories).flatMap(List::stream).map(CycleFactory::build).toList();
//        buildFactoryList(list);
    }

    private void buildFactoryList(List<MultiLayerCycleBox> multiLayerBoxList) {
        if (!multiLayerBoxList.isEmpty()) {
            for (MultiLayerCycleBox multiLayerCycleBox : multiLayerBoxList
            ) {
                List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistry.getFactories(multiLayerCycleBox);

                if (intersectingFactories.isEmpty()) continue;
                intersectingFactories.stream().map(CycleFactory::build).map(CycleTessellatable::new).forEach(multiLayerCycleBox::add);
            }
        }
    }

}
