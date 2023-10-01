package com.futuredyme.GUI.Actions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.Scheduling.CycleDivision;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

public class DummyAction implements SchedulingAction {
    @Override
    public void setBoxInFocus(TessellationBox<CycleFactory> boxInFocus) {

    }

    @Override
    public void updateSchedule(CycleDivision period) {
        System.out.println("Doing dummy action to " + period);
    }
}
