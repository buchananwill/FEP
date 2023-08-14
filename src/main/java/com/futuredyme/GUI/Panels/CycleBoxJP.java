package com.futuredyme.GUI.Panels;

import com.futuredyme.Data.Scheduling.TimetablePeriod;

import javax.swing.*;
import java.util.List;

/**
 * Top level nesting for displaying cycles, with:
 * 1. WideJP
 * 2. TallJP
 * 3. PeriodJP
 * comprising the lower nesting levels.
 * */
public class CycleBoxJP extends JPanel {

    public CycleBoxJP(List<WideJP> wideJPList) {
        wideJPList.forEach(this::add);


        }

    }

