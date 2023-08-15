package com.futuredyme.GUI.Panels;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.GUI.Components.StandardLabel;
import com.futuredyme.GUI.Interfaces.SchedulingAction;
import com.futuredyme.Utils.StringUtils;

import javax.swing.*;
import java.awt.*;

public class PeriodJP extends JPanel {
    private TimetablePeriod timetablePeriod;
    private StandardLabel dimensionConstraintType = new StandardLabel();
    private StandardLabel startTime = new StandardLabel();

    private InfoText infoPane;

    public PeriodJP(TimetablePeriod timetablePeriod, SchedulingAction action) {
        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        this.timetablePeriod = timetablePeriod;

        infoPane = new InfoText();

        startTime.setText(timetablePeriod.getStartTime().toString());

        this.add(startTime);
        this.add(infoPane);
        this.add(dimensionConstraintType);
    }

    public void setDimension(Dimension desiredDimension) {
                this.setMaximumSize(desiredDimension);
                this.setMinimumSize(desiredDimension);
                this.setPreferredSize(desiredDimension);
        this.add(dimensionConstraintType);
    }

    public void setInfoText(String infoText) {
        this.infoPane.setInfoText(infoText);
    }
}
