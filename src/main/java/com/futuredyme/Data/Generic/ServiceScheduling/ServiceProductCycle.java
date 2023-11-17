package com.futuredyme.Data.Generic.ServiceScheduling;


import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorker;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Services.ServiceProduct;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.SubjectSpecificCounters;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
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
    public UUID getId() {
        return id;
    }

    // TODO Switch this to Long or UUID??
    @Id
    UUID id;

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "serviceProductCycle", fetch = FetchType.LAZY)
    private Set<ServiceProductCyclePart> serviceProductCycleParts = new HashSet<>();

    @OneToMany
    private Set<PartyRoleRelationship> serviceProviderToUserRelationships;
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
        this.id = UUID.randomUUID();
    }

    protected ServiceProductCycle() {
    }

    public void setProviderBandwidth(CategoryBandwidthToken categoryBandwidthToken) {
        this.categoryBandwidthRecord = categoryBandwidthToken;
    }

    /**
     * Currently copies all the data - should it leave behind the relationships?
     * */
public ServiceProductCycle shallowCopyThisCycle() {
        ServiceProductCycle serviceProductCycle = new ServiceProductCycle(this.serviceProductCycleSchema);
        serviceProductCycle.serviceProductCycleParts = this.serviceProductCycleParts;
        serviceProductCycle.serviceProviderToUserRelationships = this.serviceProviderToUserRelationships;
        serviceProductCycle.completedStatus = this.completedStatus;
        return serviceProductCycle;
    }




    public CategoryBandwidthToken getCategoryBandwidthToken() {
        return this.categoryBandwidthRecord;
    }

    public Set<PartyRoleRelationship> getServiceProviderToUserRelationships() {
        return serviceProviderToUserRelationships;
    }


    public ServiceProductCycleSchema getCourse() {
        return this.serviceProductCycleSchema;
    }

    public void setCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
    }

    public Stream<CycleSubspan> stream() {
        return serviceProductCycleParts.stream().sorted().map(ServiceProductCyclePart::getCycleSubpanGroup).flatMap(CycleSubspanGroup::streamPeriods);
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
        return serviceProductCycleParts.stream().sorted().map(ServiceProductCyclePart::getCycleSubpanGroup).flatMap(CycleSubspanGroup::streamPeriods).collect(Collectors.toCollection(TreeSet::new));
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



    public ServiceCategory getSubject() {
        return serviceProductCycleSchema.getServiceProductType().getServiceCategory();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycle that)) return false;
        return Objects.equals(id, that.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {

        return "LessonCycle{" + serviceProductCycleSchema + getId();
    }

    public boolean hasEnrolledUser(UserPartyRole person) {
        return serviceProviderToUserRelationships.contains(person);
    }


    public void addServiceUser(UserPartyRole serviceUser) {
        serviceProductCycleParts.stream()
                .map(ServiceProductCyclePart::getServiceProduct)
                .map(ServiceProduct::getServiceProductProvider)
                .distinct()
                .map(providerPartyRole -> new PartyRoleRelationship(serviceProductCycleSchema.getServiceProductType(), providerPartyRole, serviceUser))
                .forEach(this.serviceProviderToUserRelationships::add);
    }
}
