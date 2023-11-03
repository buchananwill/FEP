package com.futuredyme.GUI.Frames;

import com.futuredyme.Data.EducationScheduling.Boxes.SingleLayerCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.Generic.ServiceScheduling.ServiceProductCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.Data.ServiceProductCycleCache;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorker;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Scheduling.Models.Cycle;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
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
    private Cycle cycle;
    private final ServiceProductCycleCache cycleRegistry;

    private CycleBoxChooser boxChooser;

    private Map<PeriodJP, Worker<CycleFactory>> panelToPeriodMap = new HashMap<>();
    private Map<Worker<CycleFactory>, PeriodJP> periodToPanelMap = new HashMap<>();

    private SchedulingAction action = new ConsolePrintPeriodAndSubjects();

    public GUITest(Cycle cycle, List<SingleLayerCycleBox> injectedBoxList, ServiceProductCycleCache cycleRegistry) {
        this.cycleRegistry = cycleRegistry;
        List<SingleLayerCycleBox> boxList = new ArrayList<>(injectedBoxList);
        Collections.sort(boxList);
        this.cycle = cycle;
        Container contentPane = this.getContentPane();
        List<CycleSubSpan> periodsList = cycle.getCycleSubSpans();
        this.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));

        boxChooser = new CycleBoxChooser();
        boxList.forEach(boxChooser::addBoxToChooser);
        boxChooser.getBoxChooser().addItemListener(this);

        CycleBoxJPFactory factory = new CycleBoxJPFactory(cycle, action);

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
            SingleLayerCycleBox selection = this.boxChooser.getSelection();
            sendBoxToPanels(selection);

            this.repaint();
        }
    }

    private void sendBoxToPanels(SingleLayerCycleBox selection) {
        action.setBoxInFocus(selection);
        Set<Worker<CycleFactory>> allPeriods = new TreeSet<>(cycle.getCycleSubSpans().stream().map(CycleFactoryWorker::new).toList());
        Person owner = selection.getOwner();
        List<ServiceProductCycle> cyclesForPerson = cycleRegistry.getCyclesForPerson(owner);
//        Set<CanTessellate<CycleFactory>> contentsIncludingParents = selection.getContents();
                cyclesForPerson
                .forEach(this::sendCycleToPanels);
//        selection.getContents().stream().map(canTessellate -> (LessonCycle) canTessellate).forEach(this::sendCycleToPanels);
        int numberOfCycles =     cyclesForPerson.size();
        System.out.println("Cycles sent: " + numberOfCycles);
        Set<Worker<CycleFactory>> timetablePeriods = cyclesForPerson.stream()
                .map(CanTessellate::getShape)
                .flatMap(Set::stream)
                .collect(Collectors.toSet());
        allPeriods.removeAll(timetablePeriods);
        if (!allPeriods.isEmpty()) {
            allPeriods.forEach(tPeriod -> this.sendInfoToPanel(" ", ((CycleFactoryWorker) tPeriod).getCycleSubSpan()));
        }
    }

    private void sendCycleToPanels(ServiceProductCycle serviceProductCycle) {
        String subject = serviceProductCycle.getSubject().getName();
        String formattedSubject;
        if (subject.equals("PE") || subject.equals("RS")) {
            formattedSubject = subject;
        } else if (subject.equals("Carousel")){
            return;
        }
        else {
            formattedSubject = StringUtils.toTitleCase(subject);
        }
        serviceProductCycle.stream().forEach(timetablePeriod -> this.sendInfoToPanel(formattedSubject, timetablePeriod));
    }

    private void sendInfoToPanel(String info, CycleSubSpan cycleSubSpan) {
        PeriodJP periodJP = periodToPanelMap.get(cycleSubSpan);
        SwingUtilities.invokeLater(() -> periodJP.setInfoText(info));
    }
}
