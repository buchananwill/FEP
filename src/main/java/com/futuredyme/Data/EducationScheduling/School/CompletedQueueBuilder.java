package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.EducationScheduling.Boxes.CycleBoxCache;
import com.futuredyme.Data.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryRegistryReadOnly;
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
            academicLevelFactories.stream().map(CycleFactory::build).forEach(academicLevelBox::add);
        }

        List<MultiLayerCycleBox> intersectingBoxList = cycleBoxCache.getIntersectingBoxes(serviceProductGroup);
        buildFactoryList(intersectingBoxList);

        List<MultiLayerCycleBox> formGroupBoxes = cycleBoxCache.getFormGroupBoxes(serviceProductGroup);
        buildFactoryList(formGroupBoxes);

    }

    private void buildFactoryList(List<MultiLayerCycleBox> multiLayerBoxList) {
        if (!multiLayerBoxList.isEmpty()) {
            for (MultiLayerCycleBox multiLayerCycleBox : multiLayerBoxList
            ) {
                List<? extends CycleFactory> intersectingFactories = cycleFactoryRegistry.getFactories(multiLayerCycleBox);

                if (intersectingFactories.isEmpty()) continue;
                intersectingFactories.stream().map(CycleFactory::build).forEach(multiLayerCycleBox::add);
            }
        }
    }

}
