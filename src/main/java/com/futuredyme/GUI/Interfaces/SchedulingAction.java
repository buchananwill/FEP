package com.futuredyme.GUI.Interfaces;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

public interface SchedulingAction {
    void setBoxInFocus(TessellationBox<Worker<CycleFactory>> boxInFocus);

    void updateSchedule(TimetablePeriod period);
}
