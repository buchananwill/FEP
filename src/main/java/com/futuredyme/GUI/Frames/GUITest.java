package com.futuredyme.GUI.Frames;

import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.GUI.Actions.DummyAction;
import com.futuredyme.GUI.Interfaces.SchedulingAction;
import com.futuredyme.GUI.Panels.CycleBoxPanel;

import javax.swing.*;
import java.awt.*;

public class GUITest extends JFrame {
    private Timetable timetable;

    private SchedulingAction action = new DummyAction();

    public GUITest(Timetable timetable) {
        this.timetable = timetable;
        Container contentPane = this.getContentPane();
        this.setLayout(new BoxLayout(contentPane, BoxLayout.X_AXIS));
        CycleBoxPanel cycleBoxPanel1 = new CycleBoxPanel(timetable, action);
        this.add(cycleBoxPanel1);
        CycleBoxPanel cycleBoxPanel2 = new CycleBoxPanel(timetable, action);
        cycleBoxPanel2.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        Dimension panelSize = new Dimension(200, 300);
        cycleBoxPanel2.setPreferredSize(panelSize);
        cycleBoxPanel2.setMaximumSize(panelSize);
        cycleBoxPanel2.setMinimumSize(panelSize);
        cycleBoxPanel2.setSize(panelSize);

        this.add(cycleBoxPanel2);
        CycleBoxPanel cycleBoxPanel3 = new CycleBoxPanel(timetable, action);
        this.add(cycleBoxPanel3);

        cycleBoxPanel1.setLayout(new BoxLayout(cycleBoxPanel1, BoxLayout.Y_AXIS));

        this.setVisible(true);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        this.pack();
    }
}
