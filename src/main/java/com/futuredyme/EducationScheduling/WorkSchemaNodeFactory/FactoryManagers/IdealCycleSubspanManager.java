package com.futuredyme.EducationScheduling.WorkSchemaNodeFactory.FactoryManagers;

import com.futuredyme.EducationScheduling.Cache.TimetableQuery;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class IdealCycleSubspanManager {
    static private final ConcurrentHashMap<KnowledgeDomain, AtomicInteger> knowledgeDomainLessonCounterMap = new ConcurrentHashMap<>();

    private final Deque<CycleSubspan> idealCycleSubspans = new ArrayDeque<>();
    private final Deque<CycleSubspan> assignedIdealCycleSubspans = new ArrayDeque<>();
    protected final TimetableQuery timetableQuery;

    public IdealCycleSubspanManager(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public void add(CycleSubspan cycleSubspan) {
        idealCycleSubspans.add(cycleSubspan);
    }

    public void acquireIdealCycleSubspans(List<Integer> lessonAllocationTokens, KnowledgeDomain knowledgeDomain) {

        AtomicInteger atomicInteger = knowledgeDomainLessonCounterMap.computeIfAbsent(knowledgeDomain, k -> new AtomicInteger());
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            this.add(timetableQuery.getIdealPeriod(atomicInteger.getAndIncrement()));
        }
    }

    public CycleSubspan peekIdealPeriod() {
        return idealCycleSubspans.peek();
    }

    public void decrementIdealPeriods() {
        if (idealCycleSubspans.isEmpty())
            throw new IllegalStateException("Cannot decrement - no more ideal periods." + this);
        CycleSubspan cycleSubSpan = idealCycleSubspans.poll();
        assignedIdealCycleSubspans.push(cycleSubSpan);
    }

    public void incrementIdealPeriod() {
        if (assignedIdealCycleSubspans.isEmpty())
            throw new IllegalStateException("Cannot increment - no more ideal periods." + this);
        CycleSubspan cycleSubSpan = assignedIdealCycleSubspans.poll();
        idealCycleSubspans.push(cycleSubSpan);
    }


}
