package com.futuredyme.GUI.Actions;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorker;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

public class ConsolePrintPeriodAndSubjects implements SchedulingAction {

    private TessellationBox<CycleFactory> boxInFocus;

    @Override
    public void setBoxInFocus(TessellationBox<CycleFactory> boxInFocus) {
        this.boxInFocus = boxInFocus;
    }

    @Override
    public void updateSchedule(CycleSubSpan period) {
        System.out.println("Subjects in " + boxInFocus +
                " at " +
                period +
                ": ");

        ServiceProductCycle ownerOf = (ServiceProductCycle) boxInFocus.getEmployerOf(new CycleFactoryWorker(period));
        if (ownerOf!=null)
            System.out.println(ownerOf.getSubject());
        else System.out.println("Not assigned at this level or higher.");

    }
}
