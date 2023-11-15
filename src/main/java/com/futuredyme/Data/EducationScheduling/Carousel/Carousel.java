package com.futuredyme.Data.EducationScheduling.Carousel;

import com.futuredyme.Data.EducationScheduling.Cycle.Functions.CategoryBandwidthToken;
import com.futuredyme.Data.Generic.ServiceScheduling.Schema.ServiceProductCycleSchema;
import com.futuredyme.Data.Generic.Services.ServiceProductCategory;
import com.futuredyme.Data.Generic.ServiceScheduling.Order.ServiceProductCycleOrderItem;
import com.futuredyme.Sandbox.CoreTypes.InitializeTypes;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;


@Entity
public class Carousel implements Comparable<Carousel> {
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "carousel_course_combinations",
            joinColumns = @JoinColumn(name = "carousel_id"),
            inverseJoinColumns = @JoinColumn(name = "service_product_cycle_schema_id")
    )
    Set<ServiceProductCycleSchema> serviceProductCycleSchemas = new HashSet<>();
    @OneToMany(mappedBy = "assignedCarousel", cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    Set<ServiceProductCycleOrderItem> subscribers = new HashSet<>();
    @Id
    @GeneratedValue
    private Long carouselId;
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

    public Set<ServiceProductCycleOrderItem> getSubscribersPerCourse(ServiceProductCycleSchema serviceProductCycleSchema) {
        return subscribers.stream().filter(elective -> elective.getserviceProductCycleSchema().equals(serviceProductCycleSchema)).filter(ServiceProductCycleOrderItem::isActive).collect(Collectors.toSet());
    }

    public Long getCarouselId() {
        return carouselId;
    }

    public void setCarouselId(Long carouselId) {
        this.carouselId = carouselId;
    }

    public Set<ServiceProductCycleSchema> getCarouselCourses() {
        return serviceProductCycleSchemas;
    }

    public void setCarouselCourses(Set<ServiceProductCycleSchema> carouselCours) {
        this.serviceProductCycleSchemas = carouselCours;
    }

    public Set<ServiceProductCycleOrderItem> getSubscribers() {
        return subscribers;
    }

    public void setSubscribers(Set<ServiceProductCycleOrderItem> subscribers) {
        this.subscribers = subscribers;
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
    }

    public CategoryBandwidthToken getBandwidthPerServiceProductCategory(ServiceProductCategory productCategory) {
        int bandwidthBreakPoint = InitializeTypes.ELECTIVES_TUTOR_GROUP_SIZE;
        List<ServiceProductCycleSchema> cycleSchemas = serviceProductCycleSchemas.stream().filter(serviceProductCycleSchema -> serviceProductCycleSchema.getServiceProductType().getProductCategory().equals(productCategory)).toList();
        int totalBandwidth = 0;
        for (ServiceProductCycleSchema cycleSchema : cycleSchemas) {
            int subscribersThisCycleSchema = getSubscribersPerCourse(cycleSchema).size();
            int localBandwidth = (int) Math.ceil((double) subscribersThisCycleSchema / bandwidthBreakPoint);
            totalBandwidth += localBandwidth;
        }
        return new CategoryBandwidthToken(UUID.randomUUID(), productCategory, this.yearGroupProductCategory, totalBandwidth);
    }

    @Override
    public int compareTo(@NotNull Carousel o) {
        return carouselOrdinal - o.getCarouselOrdinal();
    }
}
