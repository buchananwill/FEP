package com.futuredyme.GUI.Interfaces;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

public interface SchedulingAction {
    void setBoxInFocus(TessellationBox<CycleFactory> boxInFocus);

    void updateSchedule(CycleSubSpan period);
}
