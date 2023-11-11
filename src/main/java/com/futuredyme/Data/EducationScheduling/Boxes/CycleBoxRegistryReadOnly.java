package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<UserPartyRole, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(UserPartyRole person);

    List<MultiLayerCycleBox> getFormGroupBoxes(ServiceProductCategory serviceProductGroup);

    @Nullable MultiLayerCycleBox getYearGroupBox(ServiceProductCategory serviceProductGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(ServiceProductCategory serviceProductGroup);
}
