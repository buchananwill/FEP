package com.futuredyme.Scheduling.TaskSources.Factories.Managers;

import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.Cache.TimetableQueryInterface;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class IdealCycleSubspanManager {


    private final Deque<Integer> idealCycleSubspanIndexDeque = new ArrayDeque<>();
    private final Deque<Integer> assignedIdealCycleSubspansIndexDeque = new ArrayDeque<>();
    protected final TimetableQueryInterface timetableQuery;

    public IdealCycleSubspanManager(TimetableQueryInterface timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public void add(Integer cycleSubspan) {
        idealCycleSubspanIndexDeque.add(cycleSubspan);
    }

    public void acquireIdealCycleSubspans(List<Integer> lessonAllocationTokens) {


        for (int idealLessonIndex = 0; idealLessonIndex < lessonAllocationTokens.size(); idealLessonIndex++) {
            this.add(timetableQuery.getNextIdealCycleSubspan());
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
