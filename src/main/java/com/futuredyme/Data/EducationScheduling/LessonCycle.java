package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.HungarianAuction.TaskOffering;
import com.futuredyme.Data.HungarianAuction.TaskSource;
import com.futuredyme.Data.HungarianAuction.Worker;
import com.futuredyme.Data.HungarianAuction.WorkerPool;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Registry.LessonCycles;
import com.futuredyme.Data.Registry.SubjectConcurrency;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Interface.Student;
import com.futuredyme.Data.Interface.Teacher;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Utils.Collatz;

import java.time.Duration;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.futuredyme.Data.Scheduling.Timetable.SECONDS_IN_A_DAY;

public class LessonCycle implements CanTessellate<TimetablePeriod> {
    private final Course course;
    private Teacher teacher;
    private final Set<LessonTime> lessonTimes = new HashSet<>();

    private Set<TimetablePeriod> allPeriods = new HashSet<>();

    private final Set<Student> enrolledStudents = new HashSet<>();

    private int capacity = 0;

    private final int id;
    private static final SubjectSpecificLessonCycleIdentifier subjectIdentifier = new SubjectSpecificLessonCycleIdentifier();


    public LessonCycle(Course course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must be provided.");
        }
        this.course = course;
        this.id = subjectIdentifier.getNextID(course.getCurriculum().academicSubject());
    }

    public int getCapacity() {
        return this.capacity;
    }
    public int getVacancies() {

        return this.capacity - enrolledStudents.size();
    }
    public Set<Student> getEnrolledStudents() {
        return new HashSet<>(enrolledStudents);
    }

    public Course getCourse() {
        return this.course;
    }

    public int getEnrollmentCount() {
        return enrolledStudents.size();
    }

    public List<TimetablePeriod> getPeriodsList() {
    List<TimetablePeriod> timetablePeriodList = new ArrayList<>(allPeriods);
    timetablePeriodList.sort(Comparator.naturalOrder());
        return timetablePeriodList;

    }

    public Stream<TimetablePeriod> stream() {
        return allPeriods.stream();
    }

    public void enrollStudent(Student student) {
        if (enrolledStudents.size() == this.capacity) {
            throw new IllegalArgumentException("Enrollment not possible - lesson cycle is at capacity.");
        }
        enrolledStudents.add(student);
    }

    public void removeStudent(Student student) {
        enrolledStudents.remove(student);
    }


    public long getStartTime() {
        if (this.lessonTimes.isEmpty()) {
            throw new IllegalArgumentException("Cannot get start time of empty lesson cycle.");
        }
        TimetablePeriod firstPeriod = getPeriodsList().get(0);
        int startTimeSeconds = firstPeriod.getStartTime().toSecondOfDay();
        int daysToSeconds = (firstPeriod.cycleDay()-1) * SECONDS_IN_A_DAY;
        return (long) startTimeSeconds + daysToSeconds;

    }

    public long getEndTime() {
        if (this.lessonTimes.isEmpty()) {
            throw new IllegalArgumentException("Cannot get start time of empty lesson cycle.");
        }

        TimetablePeriod lastPeriod = getPeriodsList().get(getPeriodsList().size()-1);
        int endTimeSeconds = lastPeriod.getEndTime().toSecondOfDay();
        int daysToSeconds = (lastPeriod.cycleDay()-1) * SECONDS_IN_A_DAY;
        return (long) endTimeSeconds + daysToSeconds;

    }

    public Duration getTotalDuration() {
        Duration totalDuration = Duration.ZERO;
        for (LessonTime eachLessonTime : this.lessonTimes) {
            totalDuration = totalDuration.plus(eachLessonTime.getTotalDuration());
        }
        return totalDuration;
    }

    public void getTimeEnclosure() {
        // Implementation required
    }

    public Set<LessonTime> getAllLessons() {
        return new HashSet<>(lessonTimes);
    }

    public int getNumLessons() {
        return this.lessonTimes.size();
    }

    private void addLesson(LessonTime lessonTime) {
        this.lessonTimes.add(lessonTime);
        this.allPeriods = new HashSet<>(
                lessonTimes.stream()
                        .flatMap(LessonTime::streamPeriods)
                        .toList());
    }

    private void removeLesson(LessonTime lessonTime) {
        this.lessonTimes.remove(lessonTime);
        Set<TimetablePeriod> updatedPeriods = new HashSet<>(allPeriods);
        lessonTime.getTimetablePeriods().forEach(updatedPeriods::remove);
        this.allPeriods = updatedPeriods;
    }

    public void setCapacity(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Invalid capacity - cannot be negative.");
        }
        this.capacity = capacity;
    }



    @Override
    public String toString() {
        return "LessonCycle{" + course +
                ", capacity=" + capacity +
                '}';
    }

    public AcademicSubject getSubject() {
        return course.getCurriculum().academicSubject();
    }

    public int getNumPeriods() {
        return allPeriods.size();
    }

    @Override
    public Set<TimetablePeriod> getShape() {
        return new HashSet<>(allPeriods);
    }

    @Override
    public int getSize() {
        return getNumPeriods();
    }

    @Override
    public int hashCode() {
        return Objects.hash(getSubject(), id);
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        LessonCycle otherLessonCycle = (LessonCycle) obj;
        return getSubject().equals(otherLessonCycle.getSubject()) &&
                id == otherLessonCycle.id;
    }

    public static class Factory implements TaskSource<LessonCycle.Factory> {

        private final LessonCycles cyclesRegistry;

        private LevelCycleBox boxToContainCycle;
        Map<LessonTime, Set<LessonCycle>> exclusionCache = new HashMap<>();

        private String buildLog = "";
        private final Course course;
        private final LessonCycle lessonCycle;
        private final List<Integer> auctionTokens = new LinkedList<>();
        private TimetableQuery timetableQuery;
        private SubjectConcurrency registrySnapshot;
        private int auctionEntryCounter = 0 ;
        private int logCounter = 0;

        public void setMinInterLessonDelta(Duration minInterLessonDelta) {
            this.minInterLessonDelta = minInterLessonDelta;
        }

        public Duration getMinInterLessonDelta() {
            return minInterLessonDelta;
        }

        private Duration minInterLessonDelta;
        private int currentSeed;

        private Set<LessonTime> feasibleLessons;

        private TimetablePeriod idealPeriod; // Changes in every round of the auction.

        public Factory(Course course, LessonCycles cyclesRegistry, TimetableQuery queryEngine) {
            this.course = course;
            this.cyclesRegistry = cyclesRegistry;
            addToLog(course.toString());
            this.timetableQuery = queryEngine;
            this.lessonCycle = new LessonCycle(course);
            cyclesRegistry.add(this.lessonCycle);
            registrySnapshot = cyclesRegistry.getRegistrySnapshot();
            this.minInterLessonDelta = Duration.ofHours(12);

            // Initialise seed and rotate to dis-align cycles in the same subject.
            this.currentSeed = Collatz.PRINCIPAL_SEED;
            addToLog("Starting seed: " + this.currentSeed);
            rotateSeed((lessonCycle.id-1));
            addToLog("Lesson Cycle ID: " + lessonCycle.id);
            setRequiredLessons();

        }

        private void addToLog(String string) {
            logCounter++;
            buildLog = buildLog.concat("Log #" + logCounter + " -- " + string + "\n");
        }

        private void setRequiredLessons() {
            List<Integer> lessonsTokens = course.getLessonsTokens();

            auctionTokens.addAll(lessonsTokens);

            if (auctionTokens.size() == 0) {
                throw new IllegalArgumentException("Required lessons must be at least 1");
            }

            int totalAuctionTokenValue = auctionTokens.stream().mapToInt(Integer::intValue).sum();
            if (totalAuctionTokenValue != course.getPeriodsPerCycle())
                throw new IllegalStateException("Not enough tokens were generated to begin with!");

            addToLog("Auction tokens: " + auctionTokens);
            addToLog("Total periods needed: " + auctionTokens.stream().mapToInt(Integer::intValue).sum());

        }

        public void rotateSeed(int numberOfTimes) {
//            addToLog("Number of rotations: " + numberOfTimes);
            for (int rotation = 0; rotation < numberOfTimes; rotation++) {
            this.currentSeed++;
            if (currentSeed > 1000) currentSeed = 0;
            }
            idealPeriod = timetableQuery.getIdealPeriod(currentSeed);

//            addToLog("Current seed " + currentSeed + " gives phase " + currentPhase + " and ideal period: " + idealPeriod);
        }

        private void checkPreBuildParameters() {
            if (this.auctionTokens.size() == 0) {
                throw new IllegalArgumentException("No period requirement established. Duration of lesson cycle would be 0");
            }
            if (this.timetableQuery == null) {
                throw new IllegalArgumentException("No timetable set - LessonCycle requires timetable context for generation.");
            }
        }

        private boolean proximityFilter(TimetablePeriod candidatePeriod) {
            for (TimetablePeriod allocatedPeriod : lessonCycle.allPeriods
                 ) {
                if (timetableQuery.proximityViolation(allocatedPeriod, candidatePeriod, minInterLessonDelta))
                    return false;
            }
            return true;
        }

        private void updateFeasibleLessons(Set<LessonTime> availableLessons) {

            feasibleLessons = availableLessons.stream()
            .filter(lessonTime ->
                            lessonTime.streamPeriods().allMatch(this::proximityFilter))
            .collect(Collectors.toSet());

        }

        public TimetablePeriod getIdealPeriod(){
            return idealPeriod;
        }

       /**
        *  The current algorithm used by the token entry auction Buyer interface.
        * **/

        private double avoidTakingTheLastPeriodOnThatDay(LessonTime lessonTime, Set<LessonTime> availableLessons) {
            int cycleDay = lessonTime.getCycleDay();
            long numberOfWorkersLeftThatDay = availableLessons
                    .stream()
                    .filter(availableWorker -> availableWorker.getCycleDay()==cycleDay)
                    .count();
            if (numberOfWorkersLeftThatDay == 1) return 1000;
            return 0;
        }

        private LessonTime castToLessonTime(Worker<Factory> factoryWorker) {
            if (factoryWorker instanceof LessonTime)
                return (LessonTime) factoryWorker;
            throw new IllegalArgumentException("Cannot handle workers not of type LessonTime");
        }

        private int modifyValueWithExclusionIncrease(LessonTime prospectiveLessonTime) {

//            int increase = concurrencyQuery.getExclusionIncrease(lessonCycle, lessonTimeBiddable.getElement());

            Set<LessonCycle> prospectiveExclusions = registrySnapshot.getExclusions(
                    this.lessonCycle.getSubject(),
                    prospectiveLessonTime
            );

            prospectiveExclusions.removeAll(getExistingExclusions());
            return prospectiveExclusions.size();
        }

        private Collection<LessonCycle> getExistingExclusions() {
            return exclusionCache.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        }

        private double phaseFromIdealPeriod(LessonTime lessonTime) {

            return timetableQuery.getPhaseDifference(
                    lessonTime.getTimetablePeriods().get(0),
                    idealPeriod);
        }




        @Override
        public boolean joinAuction(int tokenSize, WorkerPool<Factory> inventory) {
            for (int token = 0; token < auctionTokens.size(); token++) {
                int currentToken = auctionTokens.get(token);
                if (currentToken==tokenSize) {
                    auctionTokens.remove(Integer.valueOf(currentToken));
                    auctionEntryCounter++;
                    registrySnapshot = cyclesRegistry.getRegistrySnapshot();
                    return true;
                }
            }
            return false;
        }

        @Override
        public void receiveWorker(Worker<Factory> worker) {
            LessonTime lessonTime = this.castToLessonTime(worker);
            lessonCycle.addLesson(lessonTime);
            exclusionCache.put(
                    lessonTime,
                    registrySnapshot.getExclusions(this.lessonCycle.getSubject(), lessonTime)
            );

            rotateSeed(1);
            addToLog("Lesson purchased: " + worker);
//            addToLog("Next ideal period: " + idealPeriod);
        }

        @Override
        public List<Integer> getRemainingTokens() {
            return new LinkedList<>(auctionTokens);
        }

        @Override
        public void resetTokens(int tokenSize) {
//            Get the original quota of tokens this size.
            List<Integer> list = course.getLessonsTokens().stream().filter(integer -> integer == tokenSize).toList();

//            Remove any other tokens of this size currently held.
            auctionTokens.removeIf(integer -> integer==tokenSize);

//            Restore the original quota.
            auctionTokens.addAll(list);

            addToLog("Tokens reset: " + tokenSize);
        }

        @Override
        public boolean hasTokensOfSize(int tokenSize) {
            return auctionTokens.stream().anyMatch(integer -> integer.equals(tokenSize));
        }

        @Override
        public int checkFeasibilityCount(WorkerPool<Factory> workerPool, int tokenSize) {
            int lessonsNeededTotal = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
            int lessonsPurchasedThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
            int remainingLessonsNeeded = lessonsNeededTotal - lessonsPurchasedThisSize;
            if (remainingLessonsNeeded > 0) {
                Set<LessonTime> lessonTimeSet = workerPool.getAvailableWorkers()
                                .stream()
                                        .map(this::castToLessonTime)
                                                .collect(Collectors.toSet());
                updateFeasibleLessons(lessonTimeSet);
                return feasibleLessons.size() - remainingLessonsNeeded;
            }
            else return 1;
        }

        @Override
        public List<Worker<Factory>> getEssentialWorkers() {
            return new ArrayList<>(feasibleLessons);
        }

        @Override
        public void recallWorker(Worker<Factory> worker) {
            LessonTime lessonTime = this.castToLessonTime(worker);
            lessonCycle.removeLesson(lessonTime);
            exclusionCache.remove(lessonTime);
            rotateSeed(1);
//            auctionTokens.add(tokenSize);
        }

        @Override
        public boolean hasEnoughWorkersOfSize(int tokenSize) {
            int lessonsAllocatedThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
            int lessonsNeeded;
                lessonsNeeded = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
            return lessonsNeeded == lessonsAllocatedThisSize;
        }

        @Override
        public TaskOffering<Factory> getTask() {
            LessonCycle.Factory factoryTask = this;
            return new TaskOffering<>(factoryTask);
        }


        public LessonCycle build() {
            addToLog("Number of periods in this cycle: " + lessonCycle.stream().count());
            if (course.getPeriodsPerCycle() != lessonCycle.allPeriods.size())
                throw new IllegalStateException(
                        "Cannot build " +
                                this.lessonCycle +
                                " insufficient periods have been allocated."
                );
////            System.out.println(buildLog);

            return this.lessonCycle;
        }

        public List<TimetablePeriod> getAllocatedPeriods() {
            return lessonCycle.getPeriodsList();
        }

        private Comparator<LessonTime> sortConcurrency() {
            return (LessonTime time1, LessonTime time2) -> {
                int time1concurrency = registrySnapshot.getMaxConcurrency(lessonCycle.getSubject(), time1);
                int time2concurrency = registrySnapshot.getMaxConcurrency(lessonCycle.getSubject(), time2);
                return time1concurrency-time2concurrency;
            };
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Factory factory)) return false;
            return Objects.equals(lessonCycle, factory.lessonCycle);
        }

        @Override
        public int hashCode() {
            return Objects.hash(lessonCycle);
        }

        public LevelCycleBox getBoxToContainCycle() {
            return boxToContainCycle;
        }

        public void setBoxToContainCycle(LevelCycleBox boxToContainCycle) {
            this.boxToContainCycle = boxToContainCycle;
        }


        public double offerFee(LessonTime lessonTime) {

            if (!feasibleLessons.contains(lessonTime)) return Double.POSITIVE_INFINITY;

            double fee = 0;

            fee += phaseFromIdealPeriod(lessonTime);
            fee += modifyValueWithExclusionIncrease(lessonTime);
            fee += avoidTakingTheLastPeriodOnThatDay(lessonTime, this.feasibleLessons);

            return fee;
        }
    }
}
