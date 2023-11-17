package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<UserPartyRole, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(UserPartyRole person);

    List<MultiLayerCycleBox> getFormGroupBoxes(ServiceCategory serviceProductGroup);

    @Nullable MultiLayerCycleBox getYearGroupBox(ServiceCategory serviceProductGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(ServiceCategory serviceProductGroup);
}
