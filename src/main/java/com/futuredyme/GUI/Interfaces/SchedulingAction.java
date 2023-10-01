package com.futuredyme.GUI.Interfaces;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Scheduling.CycleDivision;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

public interface SchedulingAction {
    void setBoxInFocus(TessellationBox<CycleFactory> boxInFocus);

    void updateSchedule(CycleDivision period);
}
