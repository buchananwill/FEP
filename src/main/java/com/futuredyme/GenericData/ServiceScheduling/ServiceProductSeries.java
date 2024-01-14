package com.futuredyme.GenericData.ServiceScheduling;


import com.futuredyme.DomainData.EducationScheduling.Cycle.KnowledgeDomainBandwidthToken;
import com.futuredyme.GenericData.Calendar.Schedule;
import com.futuredyme.GenericData.PhysicalEntities.Party.PartyProxy;
import com.futuredyme.GenericData.PhysicalEntities.RoleRelationships.PartyRoleRelationship;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ProviderRole;
import com.futuredyme.GenericData.PhysicalEntities.Roles.ServiceCompetency;
import com.futuredyme.GenericData.PhysicalEntities.Roles.UserRole;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspan;
import com.futuredyme.GenericData.Timetables.Models.CycleSubspanGroup;
import com.futuredyme.GenericData.ServiceScheduling.Schema.ServiceProductSeriesSchema;
import com.futuredyme.GenericData.Services.ProductTypeAttributes.KnowledgeDomain;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.time.LocalDate;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@NamedEntityGraph(
        name = ServiceProductSeries.GRAPH,
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "serviceProductSeriesSchema", subgraph = "serviceProductSeriesSchema.subgraph"),
                @NamedAttributeNode(value = "knowledgeDomainBandwidthToken", subgraph = "categoryBandwidthRecord.subgraph")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceProductSeriesSchema.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "serviceProductType", subgraph = "serviceProductType.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceProductType.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "knowledgeDomain", subgraph = "knowledgeDomain.subgraph"),
                                @NamedAttributeNode(value = "knowledgeLevel", subgraph = "knowledgeLevel.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeDomain.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.subgraph")
                        }
                ),
                @NamedSubgraph(
                        name = "knowledgeLevel.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "levelOrdinal")
                        }
                ),
                @NamedSubgraph(
                        name = "categoryBandwidthRecord.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "value")
                        }
                ),
                @NamedSubgraph(
                        name = "serviceCategory.subgraph",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "name")
                        }
                )
        }
)
@Entity
@Table(
        name = "service_product_cycle"
)
public class ServiceProductSeries {

    public static final String GRAPH = "serviceProductSeries.graph";

    @Id
    UUID id;

    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    private PartyProxy partyProxy = new PartyProxy();
    @OneToMany(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, mappedBy = "serviceProductSeries", fetch = FetchType.LAZY)
    private Set<ServiceProduct> serviceProducts = new HashSet<>();
    @OneToMany(mappedBy = "serviceProductSeries", fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<ServiceProductSeriesEnrollment> serviceProductSeriesEnrollments = new ArrayList<>();
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private ServiceProductSeriesSchema serviceProductSeriesSchema;
    private boolean completedStatus = false;
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    private KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken;
    @OneToOne(cascade = {CascadeType.ALL}, fetch = FetchType.LAZY)
    private ProviderRole providerRoleProxy;

    public ServiceProductSeries(ServiceProductSeriesSchema serviceProductSeriesSchema) {
        if (serviceProductSeriesSchema == null) {
            throw new IllegalArgumentException("Schema must be provided.");
        }
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
        this.id = UUID.randomUUID();
        this.partyProxy.setDateOfBirth(LocalDate.now());
        this.partyProxy.setName("Proxy " + serviceProductSeriesSchema.getServiceProductType().getName());
        providerRoleProxy = new ProviderRole(serviceProductSeriesSchema.getServiceProductType().getKnowledgeDomain(), partyProxy).setName("Provider " + partyProxy.getName());
        ServiceCompetency serviceCompetency = new ServiceCompetency(providerRoleProxy);
        serviceCompetency.setServiceProductType(serviceProductSeriesSchema.getServiceProductType());
        providerRoleProxy.getServiceCompetencies().add(serviceCompetency);
    }
    protected ServiceProductSeries() {
        // for Hibernate
    }

    /**
     * Returns a new TreeSet containing the current service products. Cannot be used to modify the ServiceProductSeries.
     * */
    public Set<ServiceProduct> getServiceProducts() {
        return new TreeSet<>(serviceProducts);
    }

    private void setServiceProducts(Set<ServiceProduct> serviceProducts) {
        this.serviceProducts = serviceProducts;
    }

    public PartyProxy getPartyProxy() {
        return partyProxy;
    }

    protected void setPartyProxy(PartyProxy partyProxy) {
        this.partyProxy = partyProxy;
    }

    public ProviderRole getProviderPartyRoleProxy() {
        return providerRoleProxy;
    }

    protected void setProviderPartyRoleProxy(ProviderRole providerRoleProxy) {
        this.providerRoleProxy = providerRoleProxy;
    }

    /**
     * Currently copies all the data - should it leave behind the relationships?
     * */
    public ServiceProductSeries shallowCopyThisCycle() {
        ServiceProductSeries serviceProductSeries = new ServiceProductSeries(this.serviceProductSeriesSchema);
        serviceProductSeries.serviceProducts = this.serviceProducts;
        serviceProductSeries.serviceProductSeriesEnrollments = this.serviceProductSeriesEnrollments;
        serviceProductSeries.completedStatus = this.completedStatus;
        return serviceProductSeries;
    }

    public ServiceProductSeries deepCopyThisCycle() {
        ServiceProductSeries copiedCycle = new ServiceProductSeries(this.getServiceProductCycleSchema());
        this.serviceProducts.stream()
                .map(copyServiceProduct(copiedCycle))
                .forEach(copiedCycle.getServiceProducts()::add);
        copiedCycle.setKnowledgeDomainBandwidthToken(this.getKnowledgeDomainBandwidthToken());
        copiedCycle.setCompletedStatus(this.completedStatus);
        return copiedCycle;
    }

    @NotNull
    private static Function<ServiceProduct, ServiceProduct> copyServiceProduct(ServiceProductSeries copiedCycle) {
        return serviceProduct -> {
            ServiceProduct copiedServiceProduct = new ServiceProduct(serviceProduct.getCycleSubSpanGroup(), copiedCycle.providerRoleProxy, copiedCycle);
            copiedServiceProduct.setSchedule(serviceProduct.getSchedule());
            return copiedServiceProduct;
        };
    }

    public ServiceProductSeriesSchema getServiceProductCycleSchema() {
        return this.serviceProductSeriesSchema;
    }

    protected void setServiceProductCycleSchema(ServiceProductSeriesSchema serviceProductSeriesSchema) {
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
    }

    public List<Schedule> getScheduleList() {
        return serviceProducts.stream().map(ServiceProduct::getSchedule).toList();
    }

    public void setScheduleAllProducts(Schedule schedule) {

        if (!serviceProducts.isEmpty()){
            Set<ServiceProduct> updatedServiceProducts = new HashSet<>();
            serviceProducts.forEach(serviceProduct -> {
                serviceProduct.setSchedule(schedule);
                updatedServiceProducts.add(serviceProduct);
            });
            this.setServiceProducts(updatedServiceProducts);
        }
    }

    public KnowledgeDomainBandwidthToken getKnowledgeDomainBandwidthToken() {
        return this.knowledgeDomainBandwidthToken;
    }

    public void setKnowledgeDomainBandwidthToken(KnowledgeDomainBandwidthToken knowledgeDomainBandwidthToken) {
        this.knowledgeDomainBandwidthToken = knowledgeDomainBandwidthToken;
    }

    public List<ServiceProductSeriesEnrollment> getServiceProductCycleEnrollments() {
        return serviceProductSeriesEnrollments;
    }

    protected void setServiceProductCycleEnrollments(List<ServiceProductSeriesEnrollment> serviceProductSeriesEnrollments) {
        this.serviceProductSeriesEnrollments = serviceProductSeriesEnrollments;
    }

    public void setCourse(ServiceProductSeriesSchema serviceProductSeriesSchema) {
        this.serviceProductSeriesSchema = serviceProductSeriesSchema;
    }

    public Stream<CycleSubspan> stream() {
        return serviceProducts.stream().sorted().map(ServiceProduct::getCycleSubspanGroup).flatMap(CycleSubspanGroup::streamPeriods);
    }

    public boolean addProduct(CycleSubspanGroup cycleSubSpanGroup) {
        Set<CycleSubspan> allPeriodsCurrent = getAllCycleSubspans();
        if (cycleSubSpanGroup.streamPeriods().anyMatch(allPeriodsCurrent::contains)) return false;
        this.serviceProducts.add(new ServiceProduct(cycleSubSpanGroup, providerRoleProxy, this));
        return true;
    }

    public void addProduct(ServiceProduct serviceProduct) {
        this.serviceProducts.add(serviceProduct);
    }

    public Set<CycleSubspan> getAllCycleSubspans() {
        return serviceProducts.stream().sorted()
                .map(ServiceProduct::getCycleSubspans)
                .flatMap(Set::stream)
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public boolean removeProduct(CycleSubspanGroup cycleSubSpanGroup) {
        return this.serviceProducts.removeIf(product -> product.getCycleSubspanGroup().equals(cycleSubSpanGroup));
    }


    public int getSize() {
        return getAllCycleSubspans().size();
    }


    public boolean getCompletedStatus() {
        return this.completedStatus;
    }


    public void setCompletedStatus(boolean buildStatus) {
        this.completedStatus = buildStatus;
    }

    public KnowledgeDomain getSubject() {
        return serviceProductSeriesSchema.getServiceProductType().getKnowledgeDomain();
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductSeries that)) return false;
        return Objects.equals(id, that.getId());
    }

    public UUID getId() {
        return id;
    }

    protected void setId(UUID id) {
        this.id = id;
    }

    @Override
    public String toString() {

        return "LessonCycle{" + serviceProductSeriesSchema + getId();
    }

    public boolean hasEnrolledUser(UserRole person) {
        return serviceProductSeriesEnrollments.stream().anyMatch(serviceProductSeriesEnrollment -> serviceProductSeriesEnrollment.getUserPartyRole().equals(person));
    }

    public void addServiceUser(UserRole serviceUser) {
        serviceProducts.stream()
                .map(ServiceProduct::getProviderPartyRole)
                .distinct()
                .forEach(providerPartyRole -> new PartyRoleRelationship(serviceProductSeriesSchema.getServiceProductType(), providerPartyRole, serviceUser));
        this.serviceProductSeriesEnrollments.add(new ServiceProductSeriesEnrollment(serviceUser, this, LocalDate.now()));
    }
}
