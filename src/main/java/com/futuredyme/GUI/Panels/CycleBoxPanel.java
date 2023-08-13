package com.futuredyme.GUI.Panels;

import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

import javax.swing.*;
import java.awt.*;

public class CycleBoxPanel extends JPanel {
    private final SchedulingAction action;
    public CycleBoxPanel(Timetable timetable, SchedulingAction action) {
        this.action = action;

        for (int i = 0; i < 6; i++) {
        PeriodPanel testPeriodPanel = new PeriodPanel(timetable.getPeriods().get(i), this.action);
        Dimension periodPanelSize = new Dimension(200, 100);
        testPeriodPanel.setDimension(periodPanelSize, (i%3+1));
        this.add(testPeriodPanel);

        }

    }
}
