package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.People.Student;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Sandbox.YearGroup;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface CycleBoxRegistryReadOnly {
    Map<? extends Person, SingleLayerCycleBox<? extends Person>> getPersonBoxesMap();

    boolean containsAll(@NotNull Collection<TessellationBox<Worker<CycleFactory>>> tessellationBoxCollection);

    @Nullable SingleLayerCycleBox<Student> getStudentBox(Student student);

    List<MultiLayerCycleBox<Student>> getFormGroupBoxes(YearGroup yearGroup);

    @Nullable MultiLayerCycleBox<Student> getYearGroupBox(YearGroup yearGroup);

    List<MultiLayerCycleBox<Student>> getIntersectingBoxes(YearGroup yearGroup);
}
