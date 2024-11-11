package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes;

import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Dto.mapping.KnowledgeLevelMapper;
import com.futuredyme.Entities.Interfaces.HasName;
import com.futuredyme.Entities.Interfaces.Nameable;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Interfaces.LongIdentifiable;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskType;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.ServiceLayers.Config.MapperProvider;
import jakarta.persistence.*;
import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;
import org.hibernate.envers.Audited;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


@Entity
@NamedEntityGraph(
        name = "KnowledgeLevel.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "knowledgeLevelSeries", subgraph = "knowledgeLevelSeries.WithName"),
                @NamedAttributeNode(value = "levelOrdinal")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "knowledgeLevelSeries.WithName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                        }
                )
        }
)
@Table(name = "knowledge_level", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"name"}),
        @UniqueConstraint(name = "uc_knowledge_level", columnNames = {"level_ordinal", "knowledge_level_series_id"})
})
@Audited
public class KnowledgeLevel implements LongIdentifiable, SelfSerializing<KnowledgeLevel, KnowledgeLevelDto, Long>, Nameable {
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
    @JoinColumn(name = "knowledge_level_series_id")
    private KnowledgeLevelSeries knowledgeLevelSeries;

    @OneToMany(mappedBy = "knowledgeLevel", orphanRemoval = true, cascade = CascadeType.REMOVE, fetch = FetchType.LAZY)
    @Fetch(FetchMode.SUBSELECT)
    private List<WorkTaskType> workTaskTypes = new ArrayList<>();

    @OneToMany(mappedBy = "knowledgeLevel", cascade = CascadeType.REMOVE, orphanRemoval = true, fetch = FetchType.LAZY)
    private List<CarouselGroup> carouselGroups = new ArrayList<>();

    @OneToMany(mappedBy = "knowledgeLevel", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private List<WorkSchemaNode> workSchemaNodes = new ArrayList<>();

    @ManyToOne(cascade = CascadeType.PERSIST)
    @JoinColumn(name = "color_id")
    private Color color;

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public KnowledgeLevel(String name, int levelOrdinal, KnowledgeLevelSeries knowledgeLevelSeries) {
        this.setName(name);
        this.knowledgeLevelSeries = knowledgeLevelSeries;
        this.levelOrdinal = levelOrdinal;
        knowledgeLevelSeries.getKnowledgeLevels().add(this);
    }


    protected KnowledgeLevel() {
    }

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

    @Override
    public int hashCode() {
        return Objects.hash(name, knowledgeLevelSeries);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeLevel that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(knowledgeLevelSeries, that.getKnowledgeLevelSeries());
    }

    public @NotNull String getName() {
        return name;
    }

    public KnowledgeLevelSeries getKnowledgeLevelSeries() {
        return knowledgeLevelSeries;
    }

    public void setKnowledgeLevelSeries(KnowledgeLevelSeries knowledgeLevelSeries) {
        this.knowledgeLevelSeries = knowledgeLevelSeries;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "ServiceProductCategory{" +
                knowledgeLevelSeries +
                ": '" + name + "'" +
                '}';
    }

    @Override
    public KnowledgeLevelDto convertToDto() {
        return MapperProvider.getMapper(KnowledgeLevelMapper.class).toDto(this);
    }

    public Long getId() {
        return id;
    }

    public Integer getLevelOrdinal() {
        return levelOrdinal;
    }

    public void setLevelOrdinal(Integer levelOrdinal) {
        this.levelOrdinal = levelOrdinal;
    }

    public void setId(Long subjectId) {
        this.id = subjectId;
    }

    public List<WorkTaskType> getWorkTaskTypes() {
        return workTaskTypes;
    }
}
