package com.futuredyme.DomainData.EducationScheduling.Boxes;

import com.futuredyme.GenericData.PhysicalEntities.Roles.ServicePartyRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeLevel;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<ServicePartyRole, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(UserPartyRole person);

    List<MultiLayerCycleBox> getFormGroupBoxes(KnowledgeLevel knowledgeLevel);

    @Nullable MultiLayerCycleBox getYearGroupBox(KnowledgeLevel serviceProductGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(KnowledgeLevel knowledgeLevel);
}
