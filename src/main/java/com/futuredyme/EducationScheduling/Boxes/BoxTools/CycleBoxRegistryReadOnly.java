package com.futuredyme.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Entities.Roles.Party.UserRole.UserRole;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;

public interface CycleBoxRegistryReadOnly {


    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(UserRole person);

    List<MultiLayerCycleBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel);

    @Nullable MultiLayerCycleBox getYearGroupBox(KnowledgeLevel serviceProductGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(KnowledgeLevel knowledgeLevel);
}
