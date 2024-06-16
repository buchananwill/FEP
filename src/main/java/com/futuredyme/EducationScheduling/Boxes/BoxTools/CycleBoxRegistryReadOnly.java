package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapCycleBox;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public interface CycleBoxRegistryReadOnly {


    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    List<NoOverlapCycleBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel);

    @Nullable NoOverlapCycleBox getYearGroupBox(KnowledgeLevel serviceProductGroup);

    List<NoOverlapCycleBox> getIntersectingBoxes(KnowledgeLevel knowledgeLevel);
}
