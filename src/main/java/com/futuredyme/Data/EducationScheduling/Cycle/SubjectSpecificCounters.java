package com.futuredyme.Data.EducationScheduling.Cycle;
import com.futuredyme.Data.Education.AcademicSubject;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class SubjectSpecificCounters {
    private final ConcurrentHashMap<AcademicSubject, AtomicInteger> cycleCounterMap;

    private final ConcurrentHashMap<AcademicSubject, AtomicInteger> lessonTimeCounterMap;

    public SubjectSpecificCounters() {
        cycleCounterMap = new ConcurrentHashMap<>();
        lessonTimeCounterMap = new ConcurrentHashMap<>();
    }

    public int getNextID(AcademicSubject subject) {
        this.cycleCounterMap.putIfAbsent(subject, new AtomicInteger(0));
        return this.cycleCounterMap.get(subject).incrementAndGet();
    }


}
