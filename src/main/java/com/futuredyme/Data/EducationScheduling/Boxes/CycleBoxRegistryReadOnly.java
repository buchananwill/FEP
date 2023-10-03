package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Party.Individual.Person;
import com.futuredyme.Data.Party.Individual.Student;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<? extends Person, SingleLayerCycleBox> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<TessellationBox<Worker<CycleFactory>>> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox getStudentBox(Student student);

    List<MultiLayerCycleBox> getFormGroupBoxes(YearGroup yearGroup);

    @Nullable MultiLayerCycleBox getYearGroupBox(YearGroup yearGroup);

    List<MultiLayerCycleBox> getIntersectingBoxes(YearGroup yearGroup);
}
