package com.futuredyme.Data.EducationScheduling;

import com.futuredyme.Data.Auction.Buyer;
import com.futuredyme.Data.Auction.Lot;
import com.futuredyme.Data.Education.Course;
import com.futuredyme.Data.Education.AcademicSubject;
import com.futuredyme.Data.Registry.SubjectConcurrency;
import com.futuredyme.Data.Scheduling.TimetableQuery;
import com.futuredyme.Data.Interface.Student;
import com.futuredyme.Data.Interface.Teacher;
import com.futuredyme.Data.Scheduling.LessonTime;
import com.futuredyme.Data.Scheduling.TimetablePeriod;
import com.futuredyme.Data.Tessellation.CanTessellate;
import com.futuredyme.Data.Auction.BidQueue;
import com.futuredyme.Data.Auction.Biddable;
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

    private void setCapacity(int capacity) {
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

    public static class Builder implements Buyer<LessonTime> {

        Map<LessonTime, Set<LessonCycle>> exclusionCache = new HashMap<>();

        private String buildLog = "";
        private final Course course;
        private final LessonCycle lessonCycle;
        private final List<Integer> auctionTokens = new LinkedList<>();
        private TimetableQuery timetableQuery;
        private final SubjectConcurrency concurrencyQuery;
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

        private Set<Biddable<LessonTime>> feasibleLessons;

        private TimetablePeriod idealPeriod; // Changes in every round of the auction.

        public Builder(Course course, SubjectConcurrency concurrencyQuery, TimetableQuery queryEngine) {
            this.course = course;
            addToLog(course.toString());
            this.concurrencyQuery = concurrencyQuery;
            this.timetableQuery = queryEngine;
            this.lessonCycle = new LessonCycle(course);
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

        public Builder setTimetableQuery(TimetableQuery timetableQuery) {
            this.timetableQuery = timetableQuery;
            return this;
        }

        public Builder setCapacity(int capacity) {
            this.lessonCycle.setCapacity(capacity);
            return this;
        }

        private int nextSeed() {
            int seedToReturn = this.currentSeed;
            this.currentSeed = Collatz.next(this.currentSeed);
            return seedToReturn;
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

        private void updateFeasibleLessons(Set<Biddable<LessonTime>> availableLessons) {

            feasibleLessons = availableLessons.stream()
            .filter(pElement ->
                            pElement.getElement().streamPeriods().allMatch(this::proximityFilter))
            .collect(Collectors.toSet());

        }

        public TimetablePeriod getIdealPeriod(){
            return idealPeriod;
        }

       /**
        *  The current algorithm used by the token entry auction Buyer interface.
        * **/
        @Override
        public BidQueue<LessonTime> assessValues(Lot<LessonTime> inventory) {
            BidQueue<LessonTime> exclusionWeightedQueue = new BidQueue<>(
                    this
            );
            updateFeasibleLessons(inventory.getForSaleElements());
            addToLog("Number of feasible lessons: " + feasibleLessons.size());
            if (feasibleLessons.size()==0) {
//                System.out.println("No feasible periods remaining!");
                return exclusionWeightedQueue;}

            if (feasibleLessons.size()==1) {
//                System.out.println("Only one feasible period remaining!");
                feasibleLessons.forEach(
                        lessonTimeBiddable -> {
                            lessonTimeBiddable.modifyValueSum(this, Double.NEGATIVE_INFINITY);
                            exclusionWeightedQueue.offer(lessonTimeBiddable);
                        }
                );
                return exclusionWeightedQueue;
            }
            ;


            // Measure phase and then modify via exclusion increase.
            // Assess elements for exclusion.
            feasibleLessons.forEach(biddable -> {
                resetValue(biddable);
                phaseFromIdealPeriod(biddable);
                modifyValueWithExclusionIncrease(biddable);
                avoidTakingTheLastPeriodOnThatDay(biddable, inventory);
                exclusionWeightedQueue.offer(biddable);
            });



//            addToLog("Final bid queue: " + exclusionWeightedQueue);
            return exclusionWeightedQueue;
        }

        private void avoidTakingTheLastPeriodOnThatDay(Biddable<LessonTime> biddable, Lot<LessonTime> inventory) {
            int cycleDay = biddable.getElement().getCycleDay();
            long numberOfBiddablesLeftThatDay = inventory.getForSaleElements()
                    .stream()
                    .filter(availableBiddable -> availableBiddable.getElement().getCycleDay()==cycleDay)
                    .count();
            if (numberOfBiddablesLeftThatDay == 1) biddable.modifyValueSum(this, 1000);
        }

        private void resetValue(Biddable<LessonTime> lessonTimeBiddable) {
            lessonTimeBiddable.resetValueSum(this);
            lessonTimeBiddable.resetValueProduct(this);
        }

        private void modifyValueWithExclusionIncrease(Biddable<LessonTime> lessonTimeBiddable) {
            LessonTime prospectiveLessonTime = lessonTimeBiddable.getElement();
//            int increase = concurrencyQuery.getExclusionIncrease(lessonCycle, lessonTimeBiddable.getElement());

            Set<LessonCycle> prospectiveExclusions = concurrencyQuery.getExclusions(
                    this.lessonCycle.getSubject(),
                    prospectiveLessonTime
            );

            prospectiveExclusions.removeAll(getExistingExclusions());
            int increase = prospectiveExclusions.size();
            lessonTimeBiddable.modifyValueSum(this, increase);
        }

        private Collection<LessonCycle> getExistingExclusions() {
            return exclusionCache.values().stream().flatMap(Set::stream).collect(Collectors.toSet());
        }

        private void phaseFromIdealPeriod(Biddable<LessonTime> lessonTimeBiddable) {
            double phaseDifference = timetableQuery.getPhaseDifference(
                    lessonTimeBiddable.getElement().getTimetablePeriods().get(0),
                    idealPeriod);

            lessonTimeBiddable.modifyValueSum(this, phaseDifference);
        }




        @Override
        public boolean joinAuction(int tokenSize, Lot<LessonTime> inventory) {
            for (int token = 0; token < auctionTokens.size(); token++) {
                int currentToken = auctionTokens.get(token);
                if (currentToken==tokenSize) {
                    auctionTokens.remove(Integer.valueOf(currentToken));
                    auctionEntryCounter++;
                    return true;
                }
            }
            return false;
        }

        @Override
        public void receivePurchase(LessonTime purchase) {
            lessonCycle.addLesson(purchase);
            exclusionCache.put(
                    purchase,
                    concurrencyQuery.getExclusions(this.lessonCycle.getSubject(), purchase)
            );

            rotateSeed(1);
            addToLog("Lesson purchased: " + purchase);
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

//            Remove any other tokens of this size currenttly held.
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
        public int checkFeasibilityCount(Lot<LessonTime> inventory, int tokenSize) {
            int lessonsNeededTotal = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
            int lessonsPurchasedThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
            int remainingLessonsNeeded = lessonsNeededTotal - lessonsPurchasedThisSize;
            if (remainingLessonsNeeded > 0) {
                updateFeasibleLessons(inventory.getForSaleElements());
                return feasibleLessons.size() - remainingLessonsNeeded;
            }
            else return 1;
        }

        @Override
        public List<Biddable<LessonTime>> getEssentialBiddables() {
            return new ArrayList<>(feasibleLessons);
        }

        @Override
        public void recallPurchase(LessonTime element) {
            lessonCycle.removeLesson(element);
            exclusionCache.remove(element);
            rotateSeed(1);
//            auctionTokens.add(tokenSize);
        }

        @Override
        public boolean hasEnoughBiddablesOfSize(int tokenSize) {
            int lessonsAllocatedThisSize = (int) lessonCycle.getAllLessons().stream().filter(lessonTime -> lessonTime.streamPeriods().count() == tokenSize).count();
            int lessonsNeeded;
                lessonsNeeded = (int) course.getLessonsTokens().stream().filter(integer -> integer.equals(tokenSize)).count();
            return lessonsNeeded == lessonsAllocatedThisSize;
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
                int time1concurrency = concurrencyQuery.getMaxConcurrency(lessonCycle.getSubject(), time1);
                int time2concurrency = concurrencyQuery.getMaxConcurrency(lessonCycle.getSubject(), time2);
                return time1concurrency-time2concurrency;
            };
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Builder builder)) return false;
            return Objects.equals(lessonCycle, builder.lessonCycle);
        }

        @Override
        public int hashCode() {
            return Objects.hash(lessonCycle);
        }
    }
}
