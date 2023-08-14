package com.futuredyme.GUI.Components;

import com.futuredyme.Data.EducationScheduling.Boxes.LessonCycleBox;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Main;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class CycleBoxChooser {
    private JComboBox<String> boxChooser = new JComboBox<>();
    private Map<String, LessonCycleBox<Person>> stringLessonCycleBoxMap = new HashMap<>();

    public void addBoxToChooser(LessonCycleBox<Person> box){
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

    public LessonCycleBox<Person> getSelection() {
        String selection = (String) boxChooser.getSelectedItem();
        LessonCycleBox selectedBox = stringLessonCycleBoxMap.get(selection);
        return selectedBox;
    }
}
