package com.futuredyme.GUI.Frames;

import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Scheduling.Timetable;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.EducationScheduling.Boxes.TessellationBox;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.GUI.Actions.ConsolePrintPeriodAndSubjects;
import com.futuredyme.GUI.Components.CycleBoxChooser;
import com.futuredyme.GUI.Interfaces.SchedulingAction;
import com.futuredyme.GUI.Panels.CycleBoxJP;
import com.futuredyme.GUI.Panels.PeriodJP;
import com.futuredyme.GUI.Utils.CycleBoxJPFactory;
import com.futuredyme.Utils.StringUtils;

import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.*;
import java.util.List;
import java.util.stream.Collectors;

public class GUITest extends JFrame implements ItemListener {
    private Timetable timetable;

    private CycleBoxChooser boxChooser;

    private Map<PeriodJP, Worker<CycleFactory>> panelToPeriodMap = new HashMap<>();
    private Map<Worker<CycleFactory>, PeriodJP> periodToPanelMap = new HashMap<>();

    private SchedulingAction action = new ConsolePrintPeriodAndSubjects();

    public GUITest(Timetable timetable, List<TessellationBox<Worker<CycleFactory>>> injectedBoxList) {
        List<TessellationBox<Worker<CycleFactory>>> boxList = new ArrayList<>(injectedBoxList);
        Collections.shuffle(boxList);
        this.timetable = timetable;
        Container contentPane = this.getContentPane();
        List<TimetablePeriod> periodsList = timetable.getPeriods();
        this.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));

        boxChooser = new CycleBoxChooser();
        boxList.forEach(boxChooser::addBoxToChooser);
        boxChooser.getBoxChooser().addItemListener(this);

        CycleBoxJPFactory factory = new CycleBoxJPFactory(timetable, action);

        CycleBoxJP cyclePanel = factory.getCycleBoxPanel(panelToPeriodMap, periodToPanelMap);
        JScrollPane scrollPane = new JScrollPane();
        scrollPane.setViewportView(cyclePanel);
        scrollPane.setViewportBorder(new LineBorder(Color.GREEN, 2));
        scrollPane.setBorder(new LineBorder(Color.BLUE, 2));


        this.add(boxChooser.getBoxChooser());
        this.add(scrollPane);

        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        double width = screenSize.width * 0.8;
        double height = screenSize.height * 0.8;

        this.setExtendedState(JFrame.MAXIMIZED_BOTH);


        this.setSize((int) width, (int) height);
        this.setVisible(true);
        this.setDefaultCloseOperation(EXIT_ON_CLOSE);
        sendBoxToPanels(boxChooser.getSelection());

    }

    @Override
    public void itemStateChanged(ItemEvent e) {
        if (e.getStateChange() == ItemEvent.SELECTED &&
        e.getSource() == this.boxChooser.getBoxChooser()) {
            TessellationBox<Worker<CycleFactory>> selection = this.boxChooser.getSelection();
            sendBoxToPanels(selection);

            this.repaint();
        }
    }

    private void sendBoxToPanels(TessellationBox<Worker<CycleFactory>> selection) {
        action.setBoxInFocus(selection);
        Set<Worker<CycleFactory>> allPeriods = new HashSet<>(timetable.getPeriods());
        Set<CanTessellate<Worker<CycleFactory>>> contentsIncludingParents = selection.getContentsIncludingParents();
                contentsIncludingParents.stream().map(canTessellate -> (LessonCycle) canTessellate)
                .forEach(this::sendCycleToPanels);
//        selection.getContents().stream().map(canTessellate -> (LessonCycle) canTessellate).forEach(this::sendCycleToPanels);
        int numberOfCycles =     contentsIncludingParents.size();
        System.out.println("Cycles sent: " + numberOfCycles);
        Set<Worker<CycleFactory>> timetablePeriods = contentsIncludingParents.stream()
                .map(CanTessellate::getShape)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
        allPeriods.removeAll(timetablePeriods);
        if (!allPeriods.isEmpty()) {
            allPeriods.forEach(tPeriod -> this.sendInfoToPanel("", (TimetablePeriod) tPeriod));
        }
    }

    private void sendCycleToPanels(LessonCycle lessonCycle) {
        String subject = lessonCycle.getSubject().subjectName();
        String formattedSubject;
        if (subject.equals("PE") || subject.equals("RS")) {
            formattedSubject = subject;
        } else {
            formattedSubject = StringUtils.toTitleCase(subject);
        }
        lessonCycle.stream().forEach(timetablePeriod -> this.sendInfoToPanel(formattedSubject, timetablePeriod));
    }

    private void sendInfoToPanel(String info, TimetablePeriod timetablePeriod) {
        PeriodJP periodJP = periodToPanelMap.get(timetablePeriod);
        SwingUtilities.invokeLater(() -> periodJP.setInfoText(info));
    }
}
