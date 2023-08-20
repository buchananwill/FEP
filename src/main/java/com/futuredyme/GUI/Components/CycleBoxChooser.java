package com.futuredyme.GUI.Components;

import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.Boxes.TessellationBox;
import com.futuredyme.Main;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class CycleBoxChooser {
    private JComboBox<String> boxChooser = new JComboBox<>();
    private Map<String,TessellationBox<TimetablePeriod>> stringLessonCycleBoxMap = new HashMap<>();

    public void addBoxToChooser(TessellationBox<TimetablePeriod> box){
        stringLessonCycleBoxMap.put(box.toString(), box);
        boxChooser.addItem(box.toString());

        Dimension chooserSize = new Dimension(120, 60);
        boxChooser.setPreferredSize(chooserSize);
        boxChooser.setMaximumSize(chooserSize);
        boxChooser.setMinimumSize(chooserSize);
    }

    public JComboBox<String> getBoxChooser(){
        return boxChooser;
    }

    public TessellationBox<TimetablePeriod> getSelection() {
        String selection = (String) boxChooser.getSelectedItem();
        return stringLessonCycleBoxMap.get(selection);
    }
}
