package com.futuredyme.GUI.Components;

import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.People.Student;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

public class CycleBoxChooser {
    private JComboBox<String> boxChooser = new JComboBox<>();
    private Map<String, SingleLayerCycleBox<Student>> stringLessonCycleBoxMap = new HashMap<>();

    public void addBoxToChooser(SingleLayerCycleBox<Student> box){
        stringLessonCycleBoxMap.put(box.toString(), box);
        boxChooser.addItem(box.toString());

        Dimension chooserSize = new Dimension(300, 60);
        boxChooser.setPreferredSize(chooserSize);
        boxChooser.setMaximumSize(chooserSize);
        boxChooser.setMinimumSize(chooserSize);
    }

    public JComboBox<String> getBoxChooser(){
        return boxChooser;
    }

    public SingleLayerCycleBox<Student> getSelection() {
        String selection = (String) boxChooser.getSelectedItem();
        return stringLessonCycleBoxMap.get(selection);
    }
}
