package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Profile("multiThreadBuild")
public class MultiThreadBuildManager {

    private static final Logger logger = LoggerFactory.getLogger(MultiThreadBuildManager.class);

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    private final ApplicationContext applicationContext;

    private final ThreadPoolTaskExecutor taskExecutor;

    private final AtomicInteger taskCounter = new AtomicInteger(0);

    public MultiThreadBuildManager(ApplicationContext applicationContext, ThreadPoolTaskExecutor taskExecutor) {

        this.applicationContext = applicationContext;
        this.taskExecutor = taskExecutor;
        taskExecutor.setApplicationContext(applicationContext);
//        taskExecutor.setAcceptTasksAfterContextClose(true);
    }



    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @PostConstruct
    public void buildTimetableFromDatabase() {


        // Submit your tasks
        List<CompletableFuture<Boolean>> completableFutures = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            BuildTimetableFromDatabase buildTimetableFromDatabase = applicationContext.getBean(BuildTimetableFromDatabase.class);
            CompletableFuture<Boolean> booleanCompletableFuture = taskExecutor.submitCompletable(buildTimetableFromDatabase::buildTimetableFromDatabase);
            completableFutures.add(booleanCompletableFuture);
        }


        List<CompletableFuture<Boolean>> list = completableFutures.stream().map(future -> future.thenApplyAsync(result -> {
            if (result) {
                int get = taskCounter.incrementAndGet();
                if (get < 5) {
//                        BuildTimetableFromDatabase buildTimetableFromDatabase = applicationContext.getBean(BuildTimetableFromDatabase.class);
//                        return buildTimetableFromDatabase.buildTimetableFromDatabase();
                    System.out.println(get + "is current count.");
                    return true;
                } else return true;
            } else return false;
        })).toList();


    }





}
