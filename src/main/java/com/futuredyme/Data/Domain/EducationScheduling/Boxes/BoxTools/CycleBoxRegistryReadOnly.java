package com.futuredyme.Data.Domain.EducationScheduling.Boxes.BoxTools;

import com.futuredyme.Data.Domain.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.MultiLayerCycleBox;
import com.futuredyme.Data.Domain.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.Generic.Roles.PartyRole;
import com.futuredyme.Data.Generic.Roles.UserRole;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<PartyRole, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(UserRole person);

    List<MultiLayerCycleBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel);

    @Nullable MultiLayerCycleBox getYearGroupBox(KnowledgeLevel serviceProductGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(KnowledgeLevel knowledgeLevel);
}
