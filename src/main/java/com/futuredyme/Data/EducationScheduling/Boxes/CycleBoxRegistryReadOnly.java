package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.Education.AcademicLevel;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Party.Type.Person;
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
