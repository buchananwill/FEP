package com.futuredyme.Data.EducationScheduling.Boxes;

public interface SchedulingNode {
    boolean setParent(MultiLayerCycleBox pMultiLayerCycleBox);

    void clearParent();

    MultiLayerCycleBox getParent();
}
