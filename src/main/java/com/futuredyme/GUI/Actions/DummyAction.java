package com.futuredyme.GUI.Actions;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

public class DummyAction implements SchedulingAction {
    @Override
    public void setBoxInFocus(TessellationBox<CycleFactory> boxInFocus) {

    }

    @Override
    public void updateSchedule(CycleSubSpan period) {
        System.out.println("Doing dummy action to " + period);
    }
}
