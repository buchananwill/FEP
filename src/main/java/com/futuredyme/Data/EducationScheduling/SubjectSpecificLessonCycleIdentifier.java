package com.futuredyme.Data.EducationScheduling;
import com.futuredyme.Data.Education.AcademicSubject;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class SubjectSpecificLessonCycleIdentifier {
    private final ConcurrentHashMap<AcademicSubject, AtomicInteger> counterMap;

    public SubjectSpecificLessonCycleIdentifier() {
        this.counterMap = new ConcurrentHashMap<>();
    }

    public int getNextID(AcademicSubject subject) {
        this.counterMap.putIfAbsent(subject, new AtomicInteger(0));
        return this.counterMap.get(subject).incrementAndGet();
    }
}
