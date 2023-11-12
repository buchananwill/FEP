package com.futuredyme.Data.Generic.ServiceScheduling;


import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorker;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectSpecificCounters;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.Person;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Tessellation.CanTessellate;
import jakarta.persistence.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Entity
public class ServiceProductCycle implements CanTessellate<CycleFactory>{

        private static final SubjectSpecificCounters subjectIdentifier = SubjectSpecificCounters.getInstance();;
    public Long getId() {
        return id;
    }

    // TODO Switch this to Long or UUID??
    @Id
    @GeneratedValue
    Long id;
    @Transient
    Integer sessionId;
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "serviceProductCycle", fetch = FetchType.LAZY)
    private Set<ServiceProductCyclePart> serviceProductCycleParts = new HashSet<>();
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "service_product_cycle_enrollments",
            joinColumns = @JoinColumn(name = "service_product_cycle_id"),
            inverseJoinColumns = @JoinColumn(name = "person_id")
    )
    private Set<UserPartyRole> enrolledServiceUserRoles = new HashSet<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private ServiceProductCycleSchema serviceProductCycleSchema;
    private boolean completedStatus = false;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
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
        serviceProductCycle.serviceProductCycleParts = this.serviceProductCycleParts;
        serviceProductCycle.enrolledServiceUserRoles = this.enrolledServiceUserRoles;
        serviceProductCycle.serviceProductCycleSchema = this.serviceProductCycleSchema;
        serviceProductCycle.completedStatus = this.completedStatus;
        return serviceProductCycle;
    }




    public CategoryBandwidthToken getCategoryBandwidthToken() {
        return this.categoryBandwidthRecord;
    }

    public Set<UserPartyRole> getEnrolledServiceUserRoles() {
        return enrolledServiceUserRoles;
    }


    public ServiceProductCycleSchema getCourse() {
        return this.serviceProductCycleSchema;
    }

    public void setCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
    }

    public int getEnrollmentCount() {
        return enrolledServiceUserRoles.size();
    }

    public Stream<CycleSubspan> stream() {
        return serviceProductCycleParts.stream().sorted().map(ServiceProductCyclePart::getCombinedCycleSubSpan).flatMap(CycleSubspanGroup::streamPeriods);
    }

    public int getVacancies() {
        return getPersonCapacity() - enrolledServiceUserRoles.size();
    }

    public int getPersonCapacity() {
        return serviceProductCycleSchema.getMaximumPersonsPerCycle();
    }

    public void removePerson(Person person) {
        enrolledServiceUserRoles.removeIf(role -> role.getPartyAssignedToRole().equals(person));
    }

    public Set<ServiceProductCyclePart> getAllParts() {
        return new TreeSet<>(serviceProductCycleParts);
    }

    public int getNumLessons() {
        return this.serviceProductCycleParts.size();
    }

    public boolean addPart(CycleSubspanGroup cycleSubSpanGroup) {
        Set<CycleSubspan> allPeriodsCurrent = getAllSubspans();
        if (cycleSubSpanGroup.streamPeriods().anyMatch(allPeriodsCurrent::contains)) return false;
        this.serviceProductCycleParts.add(new ServiceProductCyclePart(cycleSubSpanGroup, null));
        return true;
    }

    public Set<CycleSubspan> getAllSubspans() {
        return serviceProductCycleParts.stream().sorted().map(ServiceProductCyclePart::getCombinedCycleSubSpan).flatMap(CycleSubspanGroup::streamPeriods).collect(Collectors.toCollection(TreeSet::new));
    }

    public boolean removeCombinedCycleSubspan(CycleSubspanGroup cycleSubSpanGroup) {
        return this.serviceProductCycleParts.removeIf(part -> part.cycleSubSpanGroup.equals(cycleSubSpanGroup));
    }

    @Override
    public Set<Worker<CycleFactory>> getShape() {
        return getAllSubspans().stream().map(CycleFactoryWorker::new).collect(Collectors.toCollection(TreeSet::new));
    }

    @Override
    public int getSize() {
        return getAllSubspans().size();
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

    public Long getSessionId() {
        Long id = sessionId != null ?
                sessionId
                : -1L;
        id = id < 0 && this.id != null ? this.id : id;

        return id;
    }

    public boolean hasEnrolledUser(UserPartyRole person) {
        return enrolledServiceUserRoles.contains(person);
    }
}
