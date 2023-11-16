package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<UserPartyRole, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(UserPartyRole person);

    List<MultiLayerCycleBox> getFormGroupBoxes(ServiceProductType serviceProductGroup);

    @Nullable MultiLayerCycleBox getYearGroupBox(ServiceProductType serviceProductGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(ServiceProductType serviceProductGroup);
}
