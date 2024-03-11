package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.futuredyme.Sandbox.CoreTypes.KnowledgeDomainLimitReference;
import jakarta.annotation.PostConstruct;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@Profile("multiThreadBuild")
public class MultiThreadBuildManager {

    private static final Logger logger = LoggerFactory.getLogger(MultiThreadBuildManager.class);

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    public static final int FALLBACK_VALUE = 30;
    private final ApplicationContext applicationContext;

    private final ThreadPoolTaskExecutor taskExecutor;

    private final AtomicInteger taskCounter = new AtomicInteger(0);

    ;
    private final Map<String, Integer> initialLimitMap;

    private final Map<String, Integer> targetLimitMap;

    private final int trivialMaxLoops;


    public MultiThreadBuildManager(ApplicationContext applicationContext, ThreadPoolTaskExecutor taskExecutor, KnowledgeDomainLimitReference knowledgeDomainLimitReference) {

        this.applicationContext = applicationContext;
        this.taskExecutor = taskExecutor;
        taskExecutor.setApplicationContext(applicationContext);

//        taskExecutor.setAcceptTasksAfterContextClose(true);
        initialLimitMap = knowledgeDomainLimitReference.getInitialLimitMap();
        targetLimitMap = knowledgeDomainLimitReference.getTargetLimitMap();
        initializeBestLimitMap();

        trivialMaxLoops = initialLimitMap.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void initializeBestLimitMap() {
        for (String initialLimitKey : initialLimitMap.keySet()) {
            bestLimitMap.put(initialLimitKey, new AtomicInteger(initialLimitMap.get(initialLimitKey)));
        }
    }

    private final Map<String, AtomicInteger> bestLimitMap = new ConcurrentHashMap<>();
    private Function<String, BandwidthLimitFromKnowledgeDomainStringMap> getCurrentLimitKeyMapper() {
        return (String key) -> {
            Map<String, Integer> stringIntegerMap = bestLimitMap.entrySet().stream().collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> entry.getKey().equals(key) ? entry.getValue().get() : initialLimitMap.get(entry.getKey())
            ));
            return new BandwidthLimitFromKnowledgeDomainStringMap(stringIntegerMap, FALLBACK_VALUE);
        };
    }

    private String bestLimitMapToJson() {
        Map<String, Integer> stringIntegerMap = bestLimitMap.entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey,
                entry -> entry.getValue().get()
        ));
        return mapToJsonPretty(stringIntegerMap);
    }

    public static String mapToJsonPretty(Map<String, Integer> map) {
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.enable(SerializationFeature.INDENT_OUTPUT); // Enable pretty printing
        try {
            return objectMapper.writeValueAsString(map);
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @PostConstruct
    public void buildTimetableFromDatabase() {


        // Submit your tasks
        List<CompletableFuture<Boolean>> completableFutures = new ArrayList<>();

        Deque<String> parameterDeque = new ArrayDeque<>(initialLimitMap.keySet());

        for (int i = 0; i < trivialMaxLoops; i++) {
            if (parameterDeque.isEmpty()) continue;
            String currentParameterFocus = parameterDeque.pollFirst();
            BuildTimetableFromDatabase buildTimetableFromDatabase = applicationContext.getBean(BuildTimetableFromDatabase.class);
            Function<String, BandwidthLimitFromKnowledgeDomainStringMap> currentLimitSupplier = getCurrentLimitKeyMapper();
            CompletableFuture<Boolean> booleanCompletableFuture = taskExecutor.submitCompletable(() -> tightenThisParameter(currentParameterFocus, buildTimetableFromDatabase, currentLimitSupplier));
            completableFutures.add(booleanCompletableFuture);
            parameterDeque.addLast(currentParameterFocus);
        }


        completableFutures.forEach(future -> future.thenAcceptAsync(result -> {
            logger.info(String.format("Result of schedule build attempt: %s", result));
            if (result) {
                logger.info(bestLimitMapToJson());
            }
        }));


    }

    @NotNull
    private Boolean tightenThisParameter(String currentParameterFocus, BuildTimetableFromDatabase buildTimetableFromDatabase, Function<String, BandwidthLimitFromKnowledgeDomainStringMap> currentLimitSupplier) {
        AtomicInteger atomicInteger = bestLimitMap.get(currentParameterFocus);
        int parameterFocusInt = atomicInteger.get();
        if (parameterFocusInt < targetLimitMap.get(currentParameterFocus)) {
            int targetValueReached = atomicInteger.incrementAndGet();
            logger.info(String.format("%s reached target concurrency limit of: %s", currentParameterFocus, targetValueReached));
            return false;
        } else {
            buildTimetableFromDatabase.setWorkProjectSeriesSchemaBandwidthLimitSource(currentLimitSupplier.apply(currentParameterFocus));
            Boolean outcome = buildTimetableFromDatabase.buildTimetableFromDatabase();
            if (outcome) {
                atomicInteger.set(parameterFocusInt-1);
            } else {
                logger.info("");
            }
            return outcome;

        }
    }


}
