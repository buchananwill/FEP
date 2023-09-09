package com.futuredyme.GUI.Actions;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

import java.util.List;

public class ConsolePrintPeriodAndSubjects implements SchedulingAction {

    private TessellationBox<Worker<CycleFactory>> boxInFocus;

    @Override
    public void setBoxInFocus(TessellationBox<Worker<CycleFactory>> boxInFocus) {
        this.boxInFocus = boxInFocus;
    }

    @Override
    public void updateSchedule(TimetablePeriod period) {
        System.out.println("Subjects in " + boxInFocus +
                " at " +
                period +
                ": ");

        LessonCycle ownerOf = (LessonCycle) boxInFocus.getOwnerOf(period);
        if (ownerOf!=null)
            System.out.println(ownerOf.getSubject());
        else System.out.println("Not assigned at this level or higher.");

    }
}
