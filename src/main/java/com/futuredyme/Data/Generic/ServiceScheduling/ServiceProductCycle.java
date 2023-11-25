package com.futuredyme.Data.Generic.ServiceScheduling;


import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactory;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CycleFactoryWorker;
import com.futuredyme.Data.EducationScheduling.Cycle.Functions.KnowledgeDomainBandwidthToken;
import com.futuredyme.Data.Generic.PhysicalEntities.Party.PartyProxy;
import com.futuredyme.Data.Generic.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ProviderPartyRole;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.Data.Generic.PhysicalEntities.Roles.UserPartyRole;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspan;
import com.futuredyme.Data.Generic.Scheduling.Models.CycleSubspanGroup;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.HungarianAuction.Elements.Worker;
import com.futuredyme.Data.Tessellation.CanTessellate;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@NamedEntityGraph(
        name = "serviceProductCycle.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "schedule", subgraph = "schedule.subgraph"),
                @NamedAttributeNode(value = "serviceProductCycleSchema", subgraph = "serviceProductCycleSchema.subgraph")

        },
        subgraphs = {
                @NamedSubgraph(
                        name = "schedule.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductCycleSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "serviceProductType", subgraph = "serviceProductType.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name")
                        }
                ),
        }
)
@Entity
public class ServiceProductCycle implements CanTessellate<CycleFactory>{


    @Id
    UUID id;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "schedule_id", nullable = false)
    private Schedule schedule;
    @OneToOne(cascade = {CascadeType.ALL})
    private PartyProxy partyProxy = new PartyProxy();

    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "serviceProductCycle", fetch = FetchType.LAZY)
    private Set<ServiceProduct> serviceProducts = new HashSet<>();
    @OneToMany(mappedBy = "serviceProductCycle")
    private List<ServiceProductCycleEnrollment> serviceProductCycleEnrollments = new ArrayList<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private ServiceProductCycleSchema serviceProductCycleSchema;
    private boolean completedStatus = false;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private KnowledgeDomainBandwidthToken categoryBandwidthRecord = null;
    @OneToOne(cascade = {CascadeType.ALL})
    private ProviderPartyRole providerPartyRoleProxy;

    public Schedule getScheduleVersion() {
        return schedule;
    }

    public ServiceProductCycle(ServiceProductCycleSchema serviceProductCycleSchema) {
        if (serviceProductCycleSchema == null) {
            throw new IllegalArgumentException("Course must be provided.");
        }
        this.serviceProductCycleSchema = serviceProductCycleSchema;
        this.id = UUID.randomUUID();
        this.partyProxy.setDateOfBirth(LocalDate.now());
        this.partyProxy.setName("Proxy " + serviceProductCycleSchema.getServiceProductType().getName());
        providerPartyRoleProxy = new ProviderPartyRole(serviceProductCycleSchema.getServiceProductType().getKnowledgeDomain(), partyProxy).setName("Provider " + partyProxy.getName());
        providerPartyRoleProxy.getServiceCompetencies().add(new ServiceCompetency(providerPartyRoleProxy, serviceProductCycleSchema.getKnowledgeLevel()));
    }

    protected ServiceProductCycle() {
        // for Hibernate
    }

    public PartyProxy getPartyProxy() {
        return partyProxy;
    }

    protected void setPartyProxy(PartyProxy partyProxy) {
        this.partyProxy = partyProxy;
    }

    public ProviderPartyRole getProviderPartyRoleProxy() {
        return providerPartyRoleProxy;
    }

    protected void setProviderPartyRoleProxy(ProviderPartyRole providerPartyRoleProxy) {
        this.providerPartyRoleProxy = providerPartyRoleProxy;
    }

    public void setScheduleVersion(Schedule schedule) {
        if (this.schedule != null) {
            this.schedule.getServiceProductCycles().remove(this);
        }
        this.schedule = schedule;
        Set<ServiceProduct> updatedServiceProducts = new HashSet<>();
        serviceProducts.forEach(serviceProduct -> {
            serviceProduct.setScheduleVersion(schedule);
            updatedServiceProducts.add(serviceProduct);
        });
        this.setServiceProducts(updatedServiceProducts);
    }

    private void setServiceProducts(Set<ServiceProduct> serviceProducts) {
        this.serviceProducts = serviceProducts;
    }

    public void setProviderBandwidth(KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken) {
        this.categoryBandwidthRecord = knowledgeDomainBandwidthToken;
    }

    /**
     * Currently copies all the data - should it leave behind the relationships?
     * */
    public ServiceProductCycle shallowCopyThisCycle() {
        ServiceProductCycle serviceProductCycle = new ServiceProductCycle(this.serviceProductCycleSchema);
        serviceProductCycle.serviceProducts = this.serviceProducts;
        serviceProductCycle.serviceProductCycleEnrollments = this.serviceProductCycleEnrollments;
        serviceProductCycle.completedStatus = this.completedStatus;
        return serviceProductCycle;
    }

    public ServiceProductCycle deepCopyThisCycle() {
        ServiceProductCycle copiedCycle = new ServiceProductCycle(this.serviceProductCycleSchema);
        this.serviceProducts.stream()
                .map(serviceProduct -> new ServiceProduct(serviceProduct.getCycleSubSpanGroup(), copiedCycle.providerPartyRoleProxy, copiedCycle))
                .forEach(copiedCycle.serviceProducts::add);
        copiedCycle.setScheduleVersion(this.schedule);
        copiedCycle.categoryBandwidthRecord = this.categoryBandwidthRecord;
        copiedCycle.completedStatus = this.completedStatus;
        return copiedCycle;
    }

    public KnowledgeDomainBandwidthToken getDomainBandwidthToken() {
        return this.categoryBandwidthRecord;
    }

    public List<ServiceProductCycleEnrollment> getServiceProductCycleEnrollments() {
        return serviceProductCycleEnrollments;
    }

    public ServiceProductCycleSchema getServiceProductCycleSchema() {
        return this.serviceProductCycleSchema;
    }

    public void setCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        this.serviceProductCycleSchema = serviceProductCycleSchema;
    }

    public Stream<CycleSubspan> stream() {
        return serviceProducts.stream().sorted().map(ServiceProduct::getCycleSubspanGroup).flatMap(CycleSubspanGroup::streamPeriods);
    }

    public Set<ServiceProduct> getAllProducts() {
        return new TreeSet<>(serviceProducts);
    }

    public boolean addProduct(CycleSubspanGroup cycleSubSpanGroup) {
        Set<CycleSubspan> allPeriodsCurrent = getAllSubspans();
        if (cycleSubSpanGroup.streamPeriods().anyMatch(allPeriodsCurrent::contains)) return false;
        this.serviceProducts.add(new ServiceProduct(cycleSubSpanGroup, providerPartyRoleProxy, this));
        return true;
    }

    public Set<CycleSubspan> getAllSubspans() {
        return serviceProducts.stream().sorted().map(ServiceProduct::getCycleSubspanGroup).flatMap(CycleSubspanGroup::streamPeriods).collect(Collectors.toCollection(TreeSet::new));
    }

    public boolean removeProduct(CycleSubspanGroup cycleSubSpanGroup) {
        return this.serviceProducts.removeIf(product -> product.getCycleSubspanGroup().equals(cycleSubSpanGroup));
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

    public KnowledgeDomain getSubject() {
        return serviceProductCycleSchema.getServiceProductType().getKnowledgeDomain();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCycle that)) return false;
        return Objects.equals(id, that.getId());
    }

    public UUID getId() {
        return id;
    }

    @Override
    public String toString() {

        return "LessonCycle{" + serviceProductCycleSchema + getId();
    }

    public boolean hasEnrolledUser(UserPartyRole person) {
        return serviceProductCycleEnrollments.stream().anyMatch(serviceProductCycleEnrollment -> serviceProductCycleEnrollment.getUserPartyRole().equals(person));
    }


    public void addServiceUser(UserPartyRole serviceUser) {
        serviceProducts.stream()
                .map(ServiceProduct::getProviderPartyRole)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(serviceProductCycleSchema.getServiceProductType(), providerPartyRole, serviceUser));
        this.serviceProductCycleEnrollments.add(new ServiceProductCycleEnrollment(serviceUser, this, LocalDate.now()));
    }
}
