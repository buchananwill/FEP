package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Data.Generic.Services.ServiceProductType;
import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Entity
public class Carousel implements Comparable<Carousel>, Nameable {
    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY, mappedBy = "carousel")
    Set<CarouselOption> carouselOptions = new HashSet<>();

    @Id
    @GeneratedValue
    private Long carouselId;
    private String name;
    private Integer carouselOrdinal;
    @ManyToOne(fetch = FetchType.LAZY)
    private ServiceProductCategory yearGroupProductCategory;
    public Carousel() {
    }

    public ServiceProductCategory getYearGroupProductCategory() {
        return yearGroupProductCategory;
    }

    public void setYearGroupProductCategory(ServiceProductCategory serviceProductGroup) {
        this.yearGroupProductCategory = serviceProductGroup;
    }

    public Long getCarouselId() {
        return carouselId;
    }

    public Set<ServiceProductCycleSchema> getCarouselCourses() {
        return carouselOptions.stream().map(CarouselOption::getServiceProductCycleSchema).collect(Collectors.toSet());
    }

    public Set<ServiceProductCycleOrderItem> getSubscribers() {
        return carouselOptions.stream().map(CarouselOption::getSubscribers).flatMap(Set::stream).collect(Collectors.toSet());
    }

    public CategoryBandwidthToken getBandwidthPerServiceProductCategory(ServiceProductCategory productCategory) {
        int bandwidthBreakPoint = InitializeTypes.ELECTIVES_TUTOR_GROUP_SIZE;
        List<ServiceProductCycleSchema> cycleSchemas = carouselOptions.stream().map(CarouselOption::getServiceProductCycleSchema).filter(serviceProductCycleSchema -> serviceProductCycleSchema.getServiceProductType().getProductCategory().equals(productCategory)).toList();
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
        return carouselOrdinal - o.getCarouselOrdinal();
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
}
