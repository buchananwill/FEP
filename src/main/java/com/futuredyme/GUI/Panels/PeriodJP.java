package com.futuredyme.GUI.Panels;

import com.futuredyme.Data.Scheduling.Models.CycleTimeSpan;
import com.futuredyme.GUI.Components.StandardLabel;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

import javax.swing.*;
import java.awt.*;

public class PeriodJP extends JPanel {
    private static final int PADDING_VALUE = 10;
    private CycleTimeSpan cycleTimeSpan;
    private StandardLabel startTime = new StandardLabel();

    private InfoText infoPane;

    private JButton actionButton = new JButton();

    public PeriodJP(CycleTimeSpan cycleTimeSpan, SchedulingAction action) {
//        this.setLayout(new BoxLayout(this, BoxLayout.PAGE_AXIS));
        this.setLayout(new BorderLayout());

        this.cycleTimeSpan = cycleTimeSpan;

        infoPane = new InfoText();

        startTime.setText(cycleTimeSpan.getStartTime().toString());

        actionButton.addActionListener(actionEvent -> action.updateSchedule(cycleTimeSpan));


        this.add(startTime, BorderLayout.NORTH);
        this.add(actionButton, BorderLayout.CENTER);

    }

    public void setDimension(Dimension desiredDimension) {
        this.setMaximumSize(desiredDimension);
        this.setMinimumSize(desiredDimension);
        this.setPreferredSize(desiredDimension);
//        setButtonDimensions(desiredDimension);
    }

    public void setInfoText(String infoText) {
        this.infoPane.setInfoText(infoText);
        actionButton.setText(infoText);
    }

    private void setButtonDimensions(Dimension desiredDimension) {
        int buttonWidth = desiredDimension.width - PADDING_VALUE;
        int buttonHeight = desiredDimension.height - PADDING_VALUE;
        Dimension dimension = new Dimension(buttonWidth, buttonHeight);
        actionButton.setMaximumSize(dimension);
        actionButton.setMinimumSize(dimension);
        actionButton.setPreferredSize(dimension);
    }
}
