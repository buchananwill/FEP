package com.futuredyme.GUI.Panels;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

import javax.swing.*;
import java.awt.*;

import static com.futuredyme.GUI.Config.Colors.pastelRed;

public class PeriodPanel extends JPanel {
    private TimetablePeriod timetablePeriod;
    private JLabel dimensionConstraintType = new JLabel();
    private static final Dimension periodPanelSize = new Dimension(200, 100);

    public PeriodPanel(TimetablePeriod timetablePeriod, SchedulingAction action) {
        this.timetablePeriod = timetablePeriod;
        this.setBackground(pastelRed);

        JLabel startTime = new JLabel(timetablePeriod.getStartTime().toString());

        this.add(startTime);
        this.add(dimensionConstraintType);
    }

    public void setDimension(Dimension desiredDimension, int method) {
        switch (method){
            case 1 -> {
                this.setMaximumSize(desiredDimension);
                this.setMinimumSize(desiredDimension);
                this.setPreferredSize(desiredDimension);
                this.setBackground(Color.red);
                this.dimensionConstraintType.setText("Max, Min & Pref Size");
            }
            case 2 -> {
                this.setMinimumSize(desiredDimension);
                this.setBackground(Color.BLUE);
                this.dimensionConstraintType.setText("Minimum Size");
            }
            case 3 -> {
                this.setPreferredSize(desiredDimension);
                this.setBackground(Color.green);
                this.dimensionConstraintType.setText("Preferred Size");
            }
            default -> throw new IllegalArgumentException("Method not valid");
        }
//        this.setSize(desiredDimension);
    }
}
