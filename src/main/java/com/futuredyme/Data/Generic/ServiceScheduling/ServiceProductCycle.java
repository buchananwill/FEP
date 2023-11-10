package com.futuredyme.Data.Generic.ServiceScheduling;


import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorker;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectSpecificCounters;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Scheduling.Models.CombinedCycleSubSpan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubSpan;
import com.futuredyme.Data.Tessellation.CanTessellate;
import jakarta.persistence.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
public class ServiceProductCycle implements CanTessellate<CycleFactory>{

        private static final SubjectSpecificCounters subjectIdentifier = SubjectSpecificCounters.getInstance();;
    public Integer getId() {
        return lessonCycleId;
    }

    // TODO Switch this to Long or UUID??
    @Id
    @GeneratedValue
    Integer lessonCycleId;
    @Transient
    Integer sessionId;
    @ManyToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinTable(
            name = "lessons",
            joinColumns = @JoinColumn(name = "lesson_cycle_id"),
            inverseJoinColumns = @JoinColumn(name = "combined_cycle_timespan_id")
    )
    private Set<CombinedCycleSubSpan> combinedCycleSubspans = new TreeSet<>();
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
            name = "lesson_cycle_enrollments",
            joinColumns = @JoinColumn(name = "lesson_cycle_id"),
            inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private Set<Person> enrolledPersons = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private ServiceProductCycleSchema serviceProductCycleSchema;
    private boolean completedStatus = false;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    private CategoryBandwidthToken categoryBandwidthRecord = null;

    public ServiceProductCycle(ServiceProductCycleSchema serviceProductCycleSchema) {
        if (serviceProductCycleSchema == null) {
            throw new IllegalArgumentException("Course must be provided.");
        }
        this.serviceProductCycleSchema = serviceProductCycleSchema;
        this.sessionId = subjectIdentifier.getNextID(serviceProductCycleSchema.getServiceProductType().getProductCategory());
    }

    public ServiceProductCycle() {
    }

    public void setProviderBandwidth(CategoryBandwidthToken categoryBandwidthToken) {
        this.categoryBandwidthRecord = categoryBandwidthToken;
    }

public ServiceProductCycle shallowCopyThisCycle() {
        ServiceProductCycle serviceProductCycle = new ServiceProductCycle();
        serviceProductCycle.sessionId = subjectIdentifier.getNextID(serviceProductCycleSchema.getServiceProductType().getProductCategory());
        serviceProductCycle.combinedCycleSubspans = this.combinedCycleSubspans;
        serviceProductCycle.enrolledPersons = this.enrolledPersons;
        serviceProductCycle.serviceProductCycleSchema = this.serviceProductCycleSchema;
        serviceProductCycle.completedStatus = this.completedStatus;
        return serviceProductCycle;
    }

    public Set<CombinedCycleSubSpan> getCombinedCycleSubspans() {
        return combinedCycleSubspans;
    }

    public void setCombinedCycleSubspans(Set<CombinedCycleSubSpan> combinedCycleSubSpans) {
        this.combinedCycleSubspans = combinedCycleSubSpans;
    }

    public CategoryBandwidthToken getCategoryBandwidthToken() {
        return this.categoryBandwidthRecord;
    }

    public Set<Person> getEnrolledPersons() {
        return enrolledPersons;
    }

    public void setEnrolledPersons(Set<Person> enrolledPersons) {
        this.enrolledPersons = enrolledPersons;
    }

    public ServiceProductCycleSchema getCourse() {
        return this.serviceProductCycleSchema;
    }

    public void setCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
    }

    public int getEnrollmentCount() {
        return enrolledPersons.size();
    }

    public Stream<CycleSubSpan> stream() {
        return combinedCycleSubspans.stream().flatMap(CombinedCycleSubSpan::streamPeriods);
    }

    public int getVacancies() {
        return getPersonCapacity() - enrolledPersons.size();
    }

    public int getPersonCapacity() {
        return serviceProductCycleSchema.getMaximumPersonsPerCycle();
    }

    public void removePerson(Person person) {
        enrolledPersons.remove(person);
    }

    public Set<CombinedCycleSubSpan> getAllLessons() {
        return new HashSet<>(combinedCycleSubspans);
    }

    public int getNumLessons() {
        return this.combinedCycleSubspans.size();
    }

    public boolean addLesson(CombinedCycleSubSpan combinedCycleSubSpan) {
        Set<CycleSubSpan> allPeriodsCurrent = getAllPeriods();
        if (combinedCycleSubSpan.streamPeriods().anyMatch(allPeriodsCurrent::contains)) return false;
        this.combinedCycleSubspans.add(combinedCycleSubSpan);
        return true;
    }

    public Set<CycleSubSpan> getAllPeriods() {
        return combinedCycleSubspans.stream().flatMap(CombinedCycleSubSpan::streamPeriods).collect(Collectors.toCollection(TreeSet::new));
    }

    public boolean removeLesson(CombinedCycleSubSpan combinedCycleSubSpan) {
        return this.combinedCycleSubspans.remove(combinedCycleSubSpan);
    }

    @Override
    public Set<Worker<CycleFactory>> getShape() {
        return getAllPeriods().stream().map(CycleFactoryWorker::new).collect(Collectors.toCollection(TreeSet::new));
    }

    @Override
    public int getSize() {
        return getAllPeriods().size();
    }

    @Override
    public boolean getCompletedStatus() {
        return this.completedStatus;
    }

    @Override
    public boolean overlaps(CanTessellate<CycleFactory> otherTessellatable) {
        return otherTessellatable.getShape().stream().anyMatch(this.getShape()::contains);
    }

    public void setCompletedStatus(boolean buildStatus) {
        this.completedStatus = buildStatus;
    }

    /**
     *  ID-number based identity
     *  TODO refactor to use CycleFactories as proxy for Cycle until the Cycle is complete.
     */
    @Override
    public int hashCode() {
        return Objects.hash(getSubject(), sessionId);
    }

    public ServiceProductCategory getSubject() {
        return serviceProductCycleSchema.getServiceProductType().getProductCategory();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass())
            return false;
        ServiceProductCycle otherServiceProductCycle = (ServiceProductCycle) obj;
        return getSubject().equals(otherServiceProductCycle.getSubject()) &&
                sessionId.equals(otherServiceProductCycle.sessionId);
    }

    @Override
    public String toString() {

        return "LessonCycle{" + serviceProductCycleSchema + getSessionId();
    }

    public int getSessionId() {
        int id = sessionId != null ?
                sessionId
                : -1;
        id = id < 0 && lessonCycleId != null ? lessonCycleId : id;

        return id;
    }

    public boolean hasPerson(Person person) {
        return enrolledPersons.contains(person);
    }
}
