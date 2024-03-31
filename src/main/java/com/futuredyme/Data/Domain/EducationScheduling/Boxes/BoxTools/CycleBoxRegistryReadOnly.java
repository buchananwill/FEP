package com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Generic.Roles.Party.UserRole.UserRole;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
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
