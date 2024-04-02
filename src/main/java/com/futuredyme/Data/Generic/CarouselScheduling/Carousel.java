package com.futuredyme.Data.Generic.CarouselScheduling;

import com.futuredyme.Data.Generic.Scheduling.Series.Project.WorkTaskTypeBandwidthToken;
import com.futuredyme.Data.Generic.Interfaces.Nameable;
import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Sandbox.CoreTypes.AcademicConstants;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;
import org.jetbrains.annotations.NotNull;

import java.util.*;
import java.util.stream.Collectors;


@Entity
@Table(name = "carousel")
@NamedQueries({
        @NamedQuery(name = "Carousel.findByIdSetOrderByCarouselOrdinalAsc", query = "select c from Carousel c where c.id in :idSet order by c.carouselOrdinal")
})

@NamedEntityGraph(
        name = "graph.carouselWithAssociatedOptions",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "carouselOrdinal"),
                @NamedAttributeNode(value = "knowledgeLevel"),
                @NamedAttributeNode(value = "carouselOptions", subgraph = "subgraph.carouselOptions")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "subgraph.carouselOptions",
                        attributeNodes = {
                                @NamedAttributeNode(value = "id"),
                                @NamedAttributeNode(value = "carousel"),
                                @NamedAttributeNode(value = "workProjectSeriesSchema"),
                        }
                )
        }
)
@Audited
public class Carousel implements Comparable<Carousel>, Nameable {

    @Id
    private UUID id;
    private String name;

    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST})
    @JoinColumn(name = "work_project_series_schema_id")
    private WorkProjectSeriesSchema workProjectSeriesSchema;
    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.LAZY, mappedBy = "carousel", orphanRemoval = true)
    Set<CarouselOption> carouselOptions = new HashSet<>();

    /** Carousel Ordinal is one-indexed
     * */
    @Column(name = "carousel_ordinal")
    private Integer carouselOrdinal;

    @ManyToOne(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, optional = false)
    @JoinColumn(name = "carousel_group_id", nullable = false)
    private CarouselGroup carouselGroup;

    /**
     * What is this doing here?? Doesn't contribute necessarily to the entity.
     * */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "knowledge_level_id")
    @NotAudited
    private KnowledgeLevel knowledgeLevel;

    protected Carousel() {
    }

    public Carousel(CarouselGroup carouselGroup) {
        this.id = UUID.randomUUID();
        carouselGroup.getCarousels().add(this);
        this.carouselGroup = carouselGroup;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Carousel carousel)) return false;
        return Objects.equals(id, carousel.getId());
    }

    public Set<WorkProjectSeriesSchema> getCarouselCourses() {
        return carouselOptions.stream().map(CarouselOption::getServiceProductCycleSchema).collect(Collectors.toSet());
    }

    public Set<CarouselOrderItem> getSubscribers() {
        return carouselOptions.stream().map(CarouselOption::getSubscribers).flatMap(Set::stream).collect(Collectors.toSet());
    }

    public WorkTaskTypeBandwidthToken getBandwidthPerKnowledgeDomain(KnowledgeDomain knowledgeDomain) {
        int bandwidthBreakPoint = AcademicConstants.ELECTIVES_TUTOR_GROUP_SIZE;
        List<WorkProjectSeriesSchema> cycleSchemas = carouselOptions.stream().map(CarouselOption::getServiceProductCycleSchema).filter(serviceProductSeriesSchema -> serviceProductSeriesSchema.getWorkTaskType().getKnowledgeDomain().equals(knowledgeDomain)).toList();
        int totalBandwidth = 0;
        for (WorkProjectSeriesSchema cycleSchema : cycleSchemas) {
            int subscribersThisCycleSchema = getSubscribersByCourse(cycleSchema).size();
            int localBandwidth = (int) Math.ceil((double) subscribersThisCycleSchema / bandwidthBreakPoint);
            totalBandwidth += localBandwidth;
        }
        return new WorkTaskTypeBandwidthToken(UUID.randomUUID(), totalBandwidth, workProjectSeriesSchema.getWorkTaskType());
    }

    public Set<CarouselOrderItem> getSubscribersByCourse(WorkProjectSeriesSchema workProjectSeriesSchema) {
        return carouselOptions.stream()
                .filter(carouselOption -> carouselOption.getServiceProductCycleSchema().equals(workProjectSeriesSchema))
                .flatMap(carouselOption -> carouselOption.getSubscribers().stream().filter(CarouselOrderItem::isActive))
                .collect(Collectors.toSet());
    }

    @Override
    public int compareTo(@NotNull Carousel o) {
        if (this.equals(o)) return 0;
        if (this.knowledgeLevel.equals(o.knowledgeLevel))
            return carouselOrdinal - o.getCarouselOrdinal();
        else return knowledgeLevel.getId().compareTo(o.getKnowledgeLevel().getId());
    }

    public Integer getCarouselOrdinal() {
        return carouselOrdinal;
    }

    public KnowledgeLevel getKnowledgeLevel() {
        return knowledgeLevel;
    }

    private void setKnowledgeLevel(KnowledgeLevel knowledgeLevel) {
        this.knowledgeLevel = knowledgeLevel;
    }

    public UUID getId() {
        return id;
    }

    public void setCarouselOrdinal(Integer carouselOrdinal) {
        this.carouselOrdinal = carouselOrdinal;
        setName(buildName(carouselOrdinal, getCarouselGroup()));
    }

    public void addAll(List<WorkProjectSeriesSchema> list) {
        Set<CarouselOption> carouselOptions1 = carouselOptions;
        for (WorkProjectSeriesSchema schema : list) {
            CarouselOption carouselOption = new CarouselOption(this, schema);
            carouselOptions1.add(carouselOption);
        }
    }

    public CarouselOption getOption(WorkTaskType workTaskType) {
        for (CarouselOption carouselOption : carouselOptions) {
            WorkProjectSeriesSchema serviceProductCycleSchema = carouselOption.getServiceProductCycleSchema();
            if (serviceProductCycleSchema== null) {
                    System.out.println("about to error");
                    throw new NullPointerException();
            }
            if (serviceProductCycleSchema.getWorkTaskType().equals(workTaskType)) {
                return Optional.of(carouselOption).get();
            }
        }
        return Optional.<CarouselOption>empty().orElseThrow();
    }

    public void copyToCarouselGroup(CarouselGroup carouselGroup) {
        Carousel copiedCarousel = new Carousel();
        copiedCarousel.setCarouselGroup(carouselGroup);
        copiedCarousel.setCarouselOrdinal(this.getCarouselOrdinal());
        copiedCarousel.setName(buildName(carouselOrdinal, carouselGroup));
        copiedCarousel.setWorkProjectSeriesSchema(workProjectSeriesSchema.shallowCopy());
        copiedCarousel.getWorkProjectSeriesSchema().setName(String.format("Carousel Schema for %s", copiedCarousel.getName()));
        this.getOptions().forEach(carouselOption -> carouselOption.copyToCarousel(copiedCarousel));


    }

    private String buildName(Integer carouselOrdinal, CarouselGroup carouselGroup1) {
        return String.format("%s - %s", carouselGroup1.getName(), carouselOrdinal);
    }

    public WorkProjectSeriesSchema getWorkProjectSeriesSchema() {
        return workProjectSeriesSchema;
    }

    public void setWorkProjectSeriesSchema(WorkProjectSeriesSchema workProjectSeriesSchema) {
        this.workProjectSeriesSchema = workProjectSeriesSchema;
//        workProjectSeriesSchema.setName(workProjectSeriesSchema.getName() + " " + carouselOrdinal);
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public void setName(String name) {
        this.name = name;
    }

    public Set<CarouselOption> getOptions() {
        return carouselOptions;
    }

    public CarouselGroup getCarouselGroup() {
        return carouselGroup;
    }

    public void setCarouselGroup(CarouselGroup carouselGroup) {
        if (this.carouselGroup != null) {
            this.carouselGroup.getCarousels().remove(this);
        }
        this.carouselGroup = carouselGroup;
        carouselGroup.getCarousels().add(this);

    }
}
