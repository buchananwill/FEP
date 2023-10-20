package com.futuredyme.Data.EducationScheduling.Cycle.Functions;
import com.futuredyme.Data.Generic.ConceptualEntities.ServiceProductBasis;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicInteger;

public class SubjectSpecificCounters {
    private static final SubjectSpecificCounters INSTANCE = new SubjectSpecificCounters();
    private final ConcurrentHashMap<ServiceProductBasis, AtomicInteger> cycleCounterMap;
    private final ConcurrentHashMap<ServiceProductBasis, AtomicInteger> lessonTimeCounterMap;

    // New map to store locks for each AcademicSubject
    private final ConcurrentHashMap<ServiceProductBasis, Lock> lockMap;

    private SubjectSpecificCounters() {
        cycleCounterMap = new ConcurrentHashMap<>();
        lessonTimeCounterMap = new ConcurrentHashMap<>();
        lockMap = new ConcurrentHashMap<>();
    }

    public static SubjectSpecificCounters getInstance() {
        return INSTANCE;
    }

    public int getNextID(ServiceProductBasis subject) {
        this.cycleCounterMap.putIfAbsent(subject, new AtomicInteger(0));
        return this.cycleCounterMap.get(subject).incrementAndGet();
    }

    public List<Integer> allocateNextSubjectSeeds(ServiceProductBasis subject, int requiredAllocation) {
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
