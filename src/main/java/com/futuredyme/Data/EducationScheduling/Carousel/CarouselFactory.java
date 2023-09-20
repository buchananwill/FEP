package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.EducationScheduling.Boxes.AbstractCycleBox;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleAllocationCalculator;
import com.futuredyme.Data.EducationScheduling.Cycle.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycle;
import com.futuredyme.Data.EducationScheduling.Cycle.LessonCycleRegistry;
import com.futuredyme.Data.EducationScheduling.School.ResourceMonitor;
import com.futuredyme.Data.HungarianAuction.Elements.EntryToken;
import com.futuredyme.Data.HungarianAuction.Elements.TaskRequest;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.People.Person;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Tessellation.AlertLevel;
import com.futuredyme.Data.Tessellation.Observer;

import java.util.*;
import java.util.stream.Collectors;

// TODO Handle the case where no students have selected a certain elective.
public class CarouselFactory extends CycleFactory implements ResourceMonitor<CycleFactory> {

    public static final AcademicSubject CAROUSEL = new AcademicSubject("Carousel");

    private final Set<CycleFactory> cycleFactories;
    private final Map<EntryToken<CycleFactory>, Map<CycleFactory, EntryToken<CycleFactory>>> carouselTokenFactoryTokenMapMap = new HashMap<>();

    public Set<LessonCycle> getFinishedCycles() {
        return new HashSet<>(finishedCycles);
    }

    private final Set<Observer> observers = new HashSet<>();

    private final Set<LessonCycle> finishedCycles = new HashSet<>();

    public CarouselFactory(Course carouselCourse, Set<CycleFactory> cycleFactories, LessonCycleRegistry cyclesRegistry, TimetableQuery queryEngine) {
        super(carouselCourse, cyclesRegistry, queryEngine);
        this.cycleFactories = cycleFactories;

    }

    @Override
    public int getRemainingFeasibleWorkers(List<WorkerGrouping<CycleFactory>> availableGroupings, int tokenSize) {
        return super.getRemainingFeasibleWorkers(availableGroupings, tokenSize);
    }

    @Override
    public int getTaskBandwidth() {
        return super.getTaskBandwidth();
    }

    @Override
    public CycleFactory setBoxToConstrainCycle(AbstractCycleBox<? extends Person> boxToConstrainCycle) {
        super.setBoxToConstrainCycle(boxToConstrainCycle);
        for (CycleFactory factory : cycleFactories) {
            factory.setBoxToConstrainCycle(boxToConstrainCycle);
            factory.setResourceMonitor(this);
        }
        return this;
    }

    @Override
    public void setAllocationCostCalculator(CycleAllocationCalculator allocationCalculator) {
        super.setAllocationCostCalculator(allocationCalculator);
        cycleFactories.forEach(cycleFactory -> cycleFactory.setAllocationCostCalculator(allocationCalculator));
    }

    @Override
    public double offerFee(LessonTime lessonTime) {
        List<Double> list = new ArrayList<>();

        if (pendingAllocationTokens.size() != 1) throw new IllegalStateException(
                "Cannot deduce correct factories to poll while multiple allocations are running.");
        EntryToken<CycleFactory> cycleFactoryEntryToken = pendingAllocationTokens.get(0);

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(cycleFactoryEntryToken).keySet();

        for (CycleFactory cycleFactory : cycleFactories) {
            Double offerFee = cycleFactory.offerFee(lessonTime);
            list.add(offerFee);
        }
        if (list.stream().anyMatch(aDouble -> aDouble.isInfinite())) {
            return Double.POSITIVE_INFINITY;
        }
        return list.stream().reduce(Double::sum).map(aDouble -> aDouble / list.size()).orElse(0D);
    }

    @Override
    public void receiveWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping, EntryToken<CycleFactory> carouselEntryToken) {
        super.receiveWorkerGrouping(workerGrouping, carouselEntryToken);

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(carouselEntryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
                    EntryToken<CycleFactory> cycleFactoryEntryToken = retrieveEntryToken(carouselEntryToken, cycleFactory);
                    cycleFactory.receiveWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
                }
        );
    }

    private EntryToken<CycleFactory> retrieveEntryToken(EntryToken<CycleFactory> carouselEntryToken, CycleFactory cycleFactory) {
        return carouselTokenFactoryTokenMapMap.get(carouselEntryToken).get(cycleFactory);
    }

    @Override
    public void recallWorkerGrouping(WorkerGrouping<CycleFactory> workerGrouping, EntryToken<CycleFactory> entryToken) {
        super.recallWorkerGrouping(workerGrouping, entryToken);

        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(entryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
            EntryToken<CycleFactory> cycleFactoryEntryToken = retrieveEntryToken(entryToken, cycleFactory);
            cycleFactory.recallWorkerGrouping(workerGrouping, cycleFactoryEntryToken);
        });
    }

    @Override
    public void rebateToken(EntryToken<CycleFactory> carouselEntryToken) {
        Set<CycleFactory> cycleFactories = carouselTokenFactoryTokenMapMap.get(carouselEntryToken).keySet();

        cycleFactories.forEach(cycleFactory -> {
            EntryToken<CycleFactory> cycleFactoryEntryToken = retrieveEntryToken(carouselEntryToken, cycleFactory);
            cycleFactory.rebateToken(cycleFactoryEntryToken);
        });
        carouselTokenFactoryTokenMapMap.remove(carouselEntryToken);
        super.rebateToken(carouselEntryToken);
    }

    @Override
    public LessonCycle build() {

        if (this.lessonCycle.isIncomplete()) {
            finishedCycles.addAll(buildCarouselCycles());
        }

        return super.build();
    }

    public List<LessonCycle> buildCarouselCycles() {
        return cycleFactories.stream().map(CycleFactory::build).toList();
    }

    public CycleFactory getFactory(Course course) {
        return cycleFactories.stream().filter(cycleFactory -> cycleFactory.getCourse().equals(course)).findFirst().orElseThrow();
    }

    @Override
    public void yellowAlertResourceLimit(AlertLevel<CycleFactory> alertLevel) {
        System.out.println("I know mate." + this + alertLevel.getAlertOwner());
    }

    @Override
    public void redAlertResourceLimit(CycleFactory consumer, WorkerGrouping<CycleFactory> resource) {
        System.out.println("I know mate." + this + consumer);
    }

    @Override
    public Map<CycleFactory, AlertLevel<CycleFactory>> getAlertLevels() {
        return null;
    }

    @Override
    public void addObserver(Observer o) {
        observers.add(o);
    }

    @Override
    public void removeObserver(Observer o) {
        observers.remove(o);
    }

    @Override
    public void notifyFullStack() {
        observers.forEach(Observer::update);
    }

    @Override
    public void update() {
        super.update();
        notifyFullStack();
    }

    @Override
    public TaskRequest<CycleFactory> getLargestUnallocatedTask() {
        TaskRequest<CycleFactory> task = super.getLargestUnallocatedTask();
        EntryToken<CycleFactory> entryToken = task.getEntryToken();
        recordMatchingCycleFactoryTokens(entryToken);
        return task;
    }

    private void recordMatchingCycleFactoryTokens(EntryToken<CycleFactory> entryToken) {
        int sizeOfThisToken = entryToken.size();
        int tokensHeldOfThisSize = this.countTokensOfSize(sizeOfThisToken);

        Map<CycleFactory, EntryToken<CycleFactory>> entryTokenCycleFactoryMap =
                cycleFactories.stream().filter(
                                cycleFactory -> cycleFactory.hasTokensOfSize(sizeOfThisToken)
                        )
                        .filter(cycleFactory -> cycleFactory.countTokensOfSize(sizeOfThisToken)==tokensHeldOfThisSize)
                        .collect(Collectors.toMap(
                                cycleFactory -> cycleFactory,
                                CycleFactory::getLargestUnallocatedTask
                        ))
                        .entrySet().stream().collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> entry.getValue().getEntryToken()
                        ));
        carouselTokenFactoryTokenMapMap.put(entryToken, entryTokenCycleFactoryMap);
    }

    @Override
    public boolean hasTokensOfSize(int tokenSize) {
        return cycleFactories.stream().anyMatch(cycleFactory -> cycleFactory.hasTokensOfSize(tokenSize));
    }

    @Override
    public int getMaxUnallocatedTokenSize() {
        boolean seen = false;
        Integer best = null;
        for (CycleFactory cycleFactory : cycleFactories) {
            Integer maxUnallocatedTokenSize = cycleFactory.getMaxUnallocatedTokenSize();
            if (!seen || maxUnallocatedTokenSize.compareTo(best) > 0) {
                seen = true;
                best = maxUnallocatedTokenSize;
            }
        }
        return seen ? best : 0;
    }

    @Override
    public int countTokensOfSize(int tokenSize) {
        return cycleFactories.stream()
                .map(cycleFactory -> cycleFactory.countTokensOfSize(tokenSize))
                .max(Comparator.naturalOrder())
                .orElse(0);
    }

    @Override
    public TaskRequest<CycleFactory> getTaskOfSize(int size) {
        if (!this.hasTokensOfSize(size))
            throw new IllegalArgumentException("No tokens of this size: " + size);
        TaskRequest<CycleFactory> taskOfSize = super.getTaskOfSize(size);
        EntryToken<CycleFactory> entryToken = taskOfSize.getEntryToken();
        recordMatchingCycleFactoryTokens(entryToken);
        return taskOfSize;
    }
}
