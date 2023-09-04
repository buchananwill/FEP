package com.futuredyme.GUI.Interfaces;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;

public interface SchedulingAction {
    void setBoxInFocus(TessellationBox<TimetablePeriod> boxInFocus);

    void updateSchedule(TimetablePeriod period);
}
