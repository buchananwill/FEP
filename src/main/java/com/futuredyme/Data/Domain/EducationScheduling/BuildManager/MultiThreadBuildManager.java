package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.futuredyme.Algorithms.HungarianAuction.Combinatorials.BinSearchCombAdvanced;
import com.futuredyme.Sandbox.CoreTypes.KnowledgeDomainLimitReference;
import jakarta.annotation.PostConstruct;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationContext;
import org.springframework.context.SmartLifecycle;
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
public class MultiThreadBuildManager implements SmartLifecycle {

    public static final Set<Integer> INCLUDE_THESE_YEAR_GROUPS = Set.of(7, 8, 9, 10, 11, 12, 13);
    public static final int FALLBACK_VALUE = 30;
    private static final Logger logger = LoggerFactory.getLogger(MultiThreadBuildManager.class);
    private final ApplicationContext applicationContext;
    private final ThreadPoolTaskExecutor taskExecutor;
    private final AtomicInteger taskCounter = new AtomicInteger(0);
    private final Map<String, Integer> initialLimitMap;
    private final Map<String, Integer> targetLimitMap;
    private final ConcurrentHashMap<String, Boolean> targetReachedMap = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Boolean> searchCompleteMap = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<String, Boolean> searchActiveMap = new ConcurrentHashMap<>();

    private final ConcurrentHashMap<Set<String>, Boolean> parameterCombinationOutcomeMap = new ConcurrentHashMap<>();
    private final int meaningfulMaxLoops;
    private final Map<String, AtomicInteger> bestLimitMap = new ConcurrentHashMap<>();
    private volatile boolean isRunning = false;
    private volatile boolean combinatorialReady = false;

    private final AtomicInteger combinationCounter = new AtomicInteger(0);

    public MultiThreadBuildManager(ApplicationContext applicationContext, ThreadPoolTaskExecutor taskExecutor, KnowledgeDomainLimitReference knowledgeDomainLimitReference) {

        this.applicationContext = applicationContext;
        this.taskExecutor = taskExecutor;
        taskExecutor.setApplicationContext(applicationContext);

//        taskExecutor.setAcceptTasksAfterContextClose(true);
        initialLimitMap = knowledgeDomainLimitReference.getInitialLimitMap();
        targetLimitMap = knowledgeDomainLimitReference.getInitialLimitMap();
//        targetLimitMap = knowledgeDomainLimitReference.getTargetLimitMap();
        initializeBestLimitMap();

        meaningfulMaxLoops = initialLimitMap.values().stream().mapToInt(Integer::intValue).sum();
    }

    private void initializeBestLimitMap() {
        for (String initialLimitKey : initialLimitMap.keySet()) {
            bestLimitMap.put(initialLimitKey, new AtomicInteger(initialLimitMap.get(initialLimitKey)));
        }
        for (String subjectKey : targetLimitMap.keySet()) {
            targetReachedMap.put(subjectKey, false);
            searchCompleteMap.put(subjectKey, false);
        }
    }

    /**
     * Allocation can now be completed based on static data, persisted from a previous session. <br>
     * Course, the Cycle, and Persons can all now be separately initialised, before finally building the schedule.
     */
    @PostConstruct
    public void compileBuildMetaQueue() {


        // Submit your tasks
        List<CompletableFuture<Void>> completableFutures = new ArrayList<>();

        Deque<String> parameterDeque = new ArrayDeque<>(initialLimitMap.keySet());

        HashMap<String, Integer> tasksSubmitted = new HashMap<>();

        for (int i = 0; i < meaningfulMaxLoops; i++) {
            if (!parameterDeque.isEmpty()) {
                String currentParameterFocus = parameterDeque.pollFirst();
                Function<String, BandwidthLimitFromKnowledgeDomainStringMap> currentLimitSupplier = getCurrentLimitKeyMapper();
                CompletableFuture<Void> booleanCompletableFuture = taskExecutor.submitCompletable(() -> manageParameter(currentParameterFocus, applicationContext));
                completableFutures.add(booleanCompletableFuture);
            }
        }

        CompletableFuture<Void> voidCompletableFuture = CompletableFuture.allOf(completableFutures.toArray(new CompletableFuture[0]));

        CompletableFuture<String> stringCompletableFuture = voidCompletableFuture.thenApplyAsync(outcome -> launchParameterCombinator(taskExecutor, applicationContext));
        stringCompletableFuture.thenAcceptAsync(logger::info);

//        List<CompletableFuture<Void>> list = completableFutures.stream().map(future -> future.thenAccept(result -> {
//            if (searchCompleteMap.values().stream().allMatch(Boolean::booleanValue)) {
//                combinatorialReady = true;
//            } else {
//                long remainingSearches = searchCompleteMap.values().stream().filter(bool -> !bool).count();
//                logger.info(String.format("Completed but not last. %s remaining.", remainingSearches));
//            }
//        })).toList();



    }

    private Function<String, BandwidthLimitFromKnowledgeDomainStringMap> getCurrentLimitKeyMapper() {
        return (String key) -> {
            Map<String, Integer> stringIntegerMap = bestLimitMap.entrySet().stream().collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> entry.getKey().equals(key) ? entry.getValue().get() : initialLimitMap.get(entry.getKey())
            ));
            return new BandwidthLimitFromKnowledgeDomainStringMap(stringIntegerMap, FALLBACK_VALUE);
        };
    }

    private void manageParameter(String parameterKey, ApplicationContext context) {
        BuildTimetableFromDatabase buildTimetableFromDatabase = context.getBean(BuildTimetableFromDatabase.class);
        Function<String, BandwidthLimitFromKnowledgeDomainStringMap> currentLimitSupplier = getCurrentLimitKeyMapper();
        boolean continueTighteningParameter = true;
        while (continueTighteningParameter) {
            if (!targetReachedMap.computeIfAbsent(parameterKey, k -> false)) {
                Boolean parameterActive = searchActiveMap.computeIfAbsent(parameterKey, k -> false);
                if (!parameterActive) {
                    continueTighteningParameter = tightenParameter(parameterKey, buildTimetableFromDatabase, currentLimitSupplier);
                    searchActiveMap.put(parameterKey, false);
                }
            }
        }
        searchCompleteMap.put(parameterKey, true);

    }

    /**
     * Boolean value represents whether to continue tighten
     */
    @NotNull
    private Boolean tightenParameter(String currentParameterFocus, BuildTimetableFromDatabase buildTimetableFromDatabase, Function<String, BandwidthLimitFromKnowledgeDomainStringMap> currentLimitSupplier) {
        searchActiveMap.put(currentParameterFocus, true);
        Boolean continueTighteningParameter = false;
        AtomicInteger atomicInteger = bestLimitMap.get(currentParameterFocus);
        int parameterFocusInt = atomicInteger.get();
        if (parameterFocusInt < targetLimitMap.get(currentParameterFocus)) {
            int targetValueReached = atomicInteger.incrementAndGet();
            logger.info(String.format("%s reached target concurrency limit of: %s", currentParameterFocus, targetValueReached));
            targetReachedMap.put(currentParameterFocus, true);
            return continueTighteningParameter;
        } else {
            logger.info(String.format("%s continuing search with target: %s", currentParameterFocus, parameterFocusInt));
            buildTimetableFromDatabase.setWorkProjectSeriesSchemaBandwidthLimitSource(currentLimitSupplier.apply(currentParameterFocus));
            continueTighteningParameter = buildTimetableFromDatabase.buildTimetableFromDatabase();
            if (continueTighteningParameter) {
                atomicInteger.set(parameterFocusInt - 1);
            } else {
                logger.info(String.format("Search stopped for %s due to failed build with target: %s", currentParameterFocus, parameterFocusInt));
            }
            return continueTighteningParameter;

        }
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

    private String launchParameterCombinator(ThreadPoolTaskExecutor executor, ApplicationContext context) {
        logger.info("Ready to combine successful hyper-parameters...");
        Set<String> successfulParameters = new HashSet<>(bestLimitMap.keySet());
        BinSearchCombAdvanced<String> stringBinSearchCombAdvanced = new BinSearchCombAdvanced<>(successfulParameters);
        List<CompletableFuture<Void>> completableFutures = new ArrayList<>();
        while (stringBinSearchCombAdvanced.hasNext()) {
            combinationCounter.incrementAndGet();
            BuildTimetableFromDatabase bean = context.getBean(BuildTimetableFromDatabase.class);
            Set<String> next = stringBinSearchCombAdvanced.next();
            Map<String, Integer> stringIntegerMap = initialLimitMap.entrySet().stream().collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> {
                        if (next.contains(entry.getKey())) return bestLimitMap.get(entry.getKey()).get();
                        else return entry.getValue();
                    }
            ));
            bean.setWorkProjectSeriesSchemaBandwidthLimitSource(new BandwidthLimitFromKnowledgeDomainStringMap(stringIntegerMap, 30));
            CompletableFuture<Boolean> booleanCompletableFuture = executor.submitCompletable(bean::buildTimetableFromDatabase);
            CompletableFuture<Void> voidCompletableFuture = booleanCompletableFuture.thenAccept(outcome -> {
                parameterCombinationOutcomeMap.put(next, outcome);
                int remainingCombinations = combinationCounter.decrementAndGet();
                if (remainingCombinations == 0) {
                    logger.info("All combinations tested");
                    Map<Boolean, List<Boolean>> collect = parameterCombinationOutcomeMap.values().stream().collect(Collectors.partitioningBy(Boolean::booleanValue));
                    logger.info(String.format("Successful combinations: %s, Failed combinations: %s", collect.get(true), collect.get(false)));
                }
            });
            completableFutures.add(voidCompletableFuture);
        }
        return String.format("Awaiting %s combinations.", completableFutures.size());


    }

    @Override
    public void start() {
        isRunning = true;
    }

    @Override
    public void stop() {
        isRunning = false;
    }

    @Override
    public boolean isRunning() {
        return isRunning;
    }

    @Override
    public void stop(@NotNull Runnable runnable) {
        taskExecutor.shutdown();
        isRunning = false;
        runnable.run();
    }


}
