package com.futuredyme.GUI.Actions;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

public class DummyAction implements SchedulingAction {
    @Override
    public void setBoxInFocus(TessellationBox<TimetablePeriod> boxInFocus) {

    }

    @Override
    public void updateSchedule(TimetablePeriod period) {
        System.out.println("Doing dummy action to " + period);
    }
}
