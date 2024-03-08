package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import jakarta.annotation.PostConstruct;
import org.hibernate.SessionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Profile("multiThreadBuild")
public class MultiThreadBuild {

    private static final Logger logger = LoggerFactory.getLogger(MultiThreadBuild.class);

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    private static final int DIFFICULT_ALLOCATION_COUNT_LIMIT = 10;
    private static final int EASY_ALLOCATION_THRESHOLD = 50;

    private final SessionFactory sessionFactory;

    public MultiThreadBuild(SessionFactory sessionFactory) {
        this.sessionFactory = sessionFactory;

    }



    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @PostConstruct
    public void buildTimetableFromDatabase() {
        ExecutorService executor = Executors.newFixedThreadPool(4); // n is the number of threads
// Submit your tasks
        for (int i = 0; i < 1; i++) {

        executor.submit(this::run);
        }

// Initiates an orderly shutdown in which previously submitted tasks are executed, but no new tasks will be accepted.
        executor.shutdown();

// Wait for existing tasks to terminate
        try {
            if (!executor.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS)) {
                executor.shutdownNow(); // Cancel currently executing tasks
                // Wait a while for tasks to respond to being cancelled
                if (!executor.awaitTermination(Long.MAX_VALUE, TimeUnit.SECONDS)) {
                    System.err.println("Executor did not terminate");
                }
            }
        } catch (InterruptedException ie) {
            // (Re-)Cancel if current thread also interrupted
            executor.shutdownNow();
            // Preserve interrupt status
            Thread.currentThread().interrupt();
        }



    }

    public void run() {
        BuildTimetableFromDatabase buildTimetableFromDatabase = new BuildTimetableFromDatabase(sessionFactory);
        buildTimetableFromDatabase.buildTimetableFromDatabase();
    }

}
