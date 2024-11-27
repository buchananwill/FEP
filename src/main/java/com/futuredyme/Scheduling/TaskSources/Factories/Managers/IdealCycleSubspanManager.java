package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Entities.Time.CycleSubspan;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class IdealCycleSubspanManager {
    static private final ConcurrentHashMap<KnowledgeDomain, AtomicInteger> knowledgeDomainLessonCounterMap = new ConcurrentHashMap<>();

    private final Deque<Integer> idealCycleSubspanIndexDeque = new ArrayDeque<>();
    private final Deque<Integer> assignedIdealCycleSubspansIndexDeque = new ArrayDeque<>();
    protected final TimetableQuery timetableQuery;

    public IdealCycleSubspanManager(TimetableQuery timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public void add(Integer cycleSubspan) {
        idealCycleSubspanIndexDeque.add(cycleSubspan);
    }

    public void acquireIdealCycleSubspans(List<Integer> lessonAllocationTokens, KnowledgeDomain knowledgeDomain) {

        AtomicInteger atomicInteger = knowledgeDomainLessonCounterMap.computeIfAbsent(knowledgeDomain, k -> new AtomicInteger());
        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            this.add(timetableQuery.getIdealPeriod(atomicInteger.getAndIncrement()));
        }
    }

    public Integer peekIdealPeriod() {
        return idealCycleSubspanIndexDeque.peek();
    }

    public void decrementIdealPeriods() {
        if (idealCycleSubspanIndexDeque.isEmpty())
            throw new IllegalStateException("Cannot decrement - no more ideal periods." + this);
        Integer cycleSubSpan = idealCycleSubspanIndexDeque.poll();
        assignedIdealCycleSubspansIndexDeque.push(cycleSubSpan);
    }

    public void incrementIdealPeriod() {
        if (assignedIdealCycleSubspansIndexDeque.isEmpty())
            throw new IllegalStateException("Cannot increment - no more ideal periods." + this);
        Integer cycleSubSpan = assignedIdealCycleSubspansIndexDeque.poll();
        idealCycleSubspanIndexDeque.push(cycleSubSpan);
    }


}
