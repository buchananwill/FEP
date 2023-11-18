package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;


@Entity
@NamedQueries({
        @NamedQuery(name = "Carousel.findByIdSetOrderByCarouselOrdinalAsc", query = "select c from Carousel c where c.id in :idSet order by c.carouselOrdinal")
})

@NamedEntityGraph(
        name = "graph.carouselWithAssociatedOptions",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "carouselOrdinal"),
                @NamedAttributeNode(value = "yearGroupProductCategory"),
                @NamedAttributeNode(value = "carouselOptions", subgraph = "subgraph.carouselOptions")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.carouselOptions",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "serviceProductCycleSchema"),
                        }
                )
        }
)

public class Carousel implements Comparable<Carousel>, Nameable {
    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY, mappedBy = "carousel")
    Set<CarouselOption> carouselOptions = new HashSet<>();

    @Id
    private UUID id;
    private String name;
    private Integer carouselOrdinal;
    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceCategory yearGroupProductCategory;
    protected Carousel() {
    }

    public Carousel(ServiceCategory serviceCategory) {
        this.setYearGroupProductCategory(serviceCategory);
        this.id = UUID.randomUUID();
    }

    public ServiceCategory getYearGroupProductCategory() {
        return yearGroupProductCategory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carousel carousel)) return false;
        return Objects.equals(id, carousel.getId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    private void setYearGroupProductCategory(ServiceCategory serviceProductGroup) {
        this.yearGroupProductCategory = serviceProductGroup;
    }

    public UUID getId() {
        return id;
    }

    public Set<ServiceProductCycleSchema> getCarouselCourses() {
        return carouselOptions.stream().map(CarouselOption::getServiceProductCycleSchema).collect(Collectors.toSet());
    }

    public Set<ServiceProductCycleOrderItem> getSubscribers() {
        return carouselOptions.stream().map(CarouselOption::getSubscribers).flatMap(Set::stream).collect(Collectors.toSet());
    }

    public CategoryBandwidthToken getBandwidthPerServiceProductCategory(ServiceCategory productCategory) {
        int bandwidthBreakPoint = InitializeTypes.ELECTIVES_TUTOR_GROUP_SIZE;
        List<ServiceProductCycleSchema> cycleSchemas = carouselOptions.stream().map(CarouselOption::getServiceProductCycleSchema).filter(serviceProductCycleSchema -> serviceProductCycleSchema.getServiceProductType().getServiceCategory().equals(productCategory)).toList();
        int totalBandwidth = 0;
        for (ServiceProductCycleSchema cycleSchema : cycleSchemas) {
            int subscribersThisCycleSchema = getSubscribersByCourse(cycleSchema).size();
            int localBandwidth = (int) Math.ceil((double) subscribersThisCycleSchema / bandwidthBreakPoint);
            totalBandwidth += localBandwidth;
        }
        return new CategoryBandwidthToken(UUID.randomUUID(), productCategory, this.yearGroupProductCategory, totalBandwidth);
    }

    public Set<ServiceProductCycleOrderItem> getSubscribersByCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        return carouselOptions.stream()
                .filter(carouselOption -> carouselOption.getServiceProductCycleSchema().equals(serviceProductCycleSchema))
                .flatMap(carouselOption -> carouselOption.getSubscribers().stream().filter(ServiceProductCycleOrderItem::isActive))
                .collect(Collectors.toSet());
    }

    @Override
    public int compareTo(@NotNull Carousel o) {
        if (this.equals(o)) return 0;
        if (this.yearGroupProductCategory.equals(o.yearGroupProductCategory))
            return carouselOrdinal - o.getCarouselOrdinal();
        else return yearGroupProductCategory.getId().compareTo(o.getYearGroupProductCategory().getId());
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
    }

    @Override
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addAll(List<ServiceProductCycleSchema> list) {
        Set<CarouselOption> carouselOptions1 = carouselOptions;
        for (ServiceProductCycleSchema schema : list) {
            CarouselOption carouselOption = new CarouselOption(this, schema);
            carouselOptions1.add(carouselOption);
        }
    }

    public CarouselOption getOption(ServiceProductType serviceProductType) {
        return carouselOptions.stream().filter(carouselOption -> carouselOption.getServiceProductCycleSchema().getServiceProductType().equals(serviceProductType)).findFirst().orElseThrow();
    }

    public Set<CarouselOption> getOptions() {
        return carouselOptions;
    }
}
