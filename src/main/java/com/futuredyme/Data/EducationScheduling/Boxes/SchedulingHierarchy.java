package com.futuredyme.Data.EducationScheduling.Boxes;

import com.futuredyme.Data.People.Person;

public interface SchedulingHierarchy {
    boolean setParent(MultiLayerCycleBox<? extends Person> pMultiLayerCycleBox);

    void clearParent();

    MultiLayerCycleBox<? extends Person> getParent();
}
