package com.futuredyme.Data.EducationScheduling.Cycle.Functions;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductCategory;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicInteger;

public class SubjectSpecificCounters {
    private static final SubjectSpecificCounters INSTANCE = new SubjectSpecificCounters();
    private final ConcurrentHashMap<ServiceProductCategory, AtomicInteger> cycleCounterMap;
    private final ConcurrentHashMap<ServiceProductCategory, AtomicInteger> lessonTimeCounterMap;

    // New map to store locks for each AcademicSubject
    private final ConcurrentHashMap<ServiceProductCategory, Lock> lockMap;

    private SubjectSpecificCounters() {
        cycleCounterMap = new ConcurrentHashMap<>();
        lessonTimeCounterMap = new ConcurrentHashMap<>();
        lockMap = new ConcurrentHashMap<>();
    }

    public static SubjectSpecificCounters getInstance() {
        return INSTANCE;
    }

    public int getNextID(ServiceProductCategory subject) {
        this.cycleCounterMap.putIfAbsent(subject, new AtomicInteger(0));
        return this.cycleCounterMap.get(subject).incrementAndGet();
    }

    public List<Integer> allocateNextSubjectSeeds(ServiceProductCategory subject, int requiredAllocation) {
        // Get the lock for the given subject, or create a new one if it doesn't exist
        Lock lock = lockMap.computeIfAbsent(subject, k-> new ReentrantLock());

        List<Integer> seedList = new ArrayList<>();

        try {
            // Acquire the lock
            lock.lock();
            this.lessonTimeCounterMap.putIfAbsent(subject, new AtomicInteger(0));

        while(seedList.size() < requiredAllocation) {
            seedList.add(this.lessonTimeCounterMap.get(subject).incrementAndGet());
        }
        } finally {
            // Release the lock
            lock.unlock();
        }
        return seedList;
    }
}
