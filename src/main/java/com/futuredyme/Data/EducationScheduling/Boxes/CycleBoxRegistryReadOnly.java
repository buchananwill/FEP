package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Specific.Education.AcademicLevel;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<? extends Person, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<AbstractCycleBox> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getPersonBox(Person person);

    List<MultiLayerCycleBox> getFormGroupBoxes(AcademicLevel academicLevel);

    @Nullable MultiLayerCycleBox getYearGroupBox(AcademicLevel academicLevel);

    List<MultiLayerCycleBox> getIntersectingBoxes(AcademicLevel academicLevel);
}
