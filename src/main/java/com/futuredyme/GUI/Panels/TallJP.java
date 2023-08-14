package com.futuredyme.GUI.Panels;

import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.GUI.Config.Colors;
import com.futuredyme.GUI.Interfaces.SchedulingAction;

import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.border.StrokeBorder;
import java.awt.*;
import java.util.List;
/**
 * Nests inside WideJP
 * */
public class TallJP extends JPanel {
    private int colorCounter = 0;

    public TallJP(List<PeriodJP> periodsToDisplay) {

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        periodsToDisplay.forEach(this::addPeriodJP);
        this.setBorder(new LineBorder(Color.black, 1));

    }

    private void addPeriodJP(PeriodJP periodJP) {
        int nextColor = this.colorCounter++;
        Dimension periodPanelSize = new Dimension(120, 60);
        periodJP.setBackground(Colors.getColor(nextColor));
        periodJP.setDimension(periodPanelSize);
        this.add(periodJP);
    }
}
