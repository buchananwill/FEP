package com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.CarouselScheduling.CarouselGroup;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.Bundle.WorkSeriesSchemaBundle;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.ServiceCategory.ServiceCategory;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.*;


@Entity
@NamedEntityGraph(
        name = "KnowledgeLevel.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.WithName"),
                @NamedAttributeNode(value = "levelOrdinal")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategory.WithName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
@Table(name = "knowledge_level", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name"}),
        @UniqueConstraint(name = "uc_knowledge_level", columnNames = {"level_ordinal", "service_category_id"})
})

public class KnowledgeLevel implements LongIdentifiable, SelfSerializing<KnowledgeLevel, KnowledgeLevelDto, Long> {
    @Basic(fetch = FetchType.EAGER)
    String name;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Long id;
    @Column(
            name = "level_ordinal", nullable = false
    )
    @Basic(fetch = FetchType.EAGER)
    private Integer levelOrdinal;


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;

    @OneToMany(mappedBy = "knowledgeLevel", orphanRemoval = true, cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    private List<WorkTaskType> workTaskTypes = new ArrayList<>();

    @OneToMany(mappedBy = "knowledgeLevel", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<WorkSeriesSchemaBundle> workSeriesSchemaBundles = new ArrayList<>();

    @OneToMany(mappedBy = "knowledgeLevel", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselGroup> carouselGroups = new ArrayList<>();

    @OneToMany(mappedBy = "knowledgeLevel", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<WorkSchemaNode> workSchemaNodes = new ArrayList<>();

    public List<WorkSchemaNode> getWorkSchemaNodes() {
        return workSchemaNodes;
    }

    public void setWorkSchemaNodes(List<WorkSchemaNode> workSchemaNodes) {
        this.workSchemaNodes = workSchemaNodes;
    }

    public List<CarouselGroup> getCarouselGroups() {
        return carouselGroups;
    }

    public void setCarouselGroups(List<CarouselGroup> carouselGroups) {
        this.carouselGroups = carouselGroups;
    }

    public List<WorkSeriesSchemaBundle> getWorkSeriesSchemaBundles() {
        return workSeriesSchemaBundles;
    }

    public void setWorkSeriesSchemaBundles(List<WorkSeriesSchemaBundle> workSeriesSchemaBundles) {
        this.workSeriesSchemaBundles = workSeriesSchemaBundles;
    }

    public KnowledgeLevel(String name, int levelOrdinal, ServiceCategory serviceCategory) {
        this.setName(name);
        this.serviceCategory = serviceCategory;
        this.levelOrdinal = levelOrdinal;
        serviceCategory.getKnowledgeLevels().add(this);
    }

    public KnowledgeLevel(Integer levelOrdinal, ServiceCategory serviceCategory) {
        this.levelOrdinal = levelOrdinal;
        this.serviceCategory = serviceCategory;
    }

    protected KnowledgeLevel() {
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeLevel that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceCategory());
    }

    public @NotNull String getName() {
        return name;
    }

    public ServiceCategory getServiceCategory() {
        return serviceCategory;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "ServiceProductCategory{" +
                serviceCategory +
                ": '" + name + "'" +
                '}';
    }

    @Override
    public KnowledgeLevelDto convertToDto() {
        return new KnowledgeLevelDto(
                getId(),
                getName(),
                getLevelOrdinal(),
                getServiceCategory().getId()
        );
    }

    public Long getId() {
        return id;
    }

    public Integer getLevelOrdinal() {
        return levelOrdinal;
    }

    public List<WorkTaskType> getWorkTaskTypes() {
        return workTaskTypes;
    }

    public void setLevelOrdinal(Integer levelOrdinal) {
        this.levelOrdinal = levelOrdinal;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }
}
