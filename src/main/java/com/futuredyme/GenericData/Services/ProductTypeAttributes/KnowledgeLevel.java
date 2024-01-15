package com.futuredyme.GenericData.Services.ProductTypeAttributes;

import com.futuredyme.GenericData.Interfaces.IntegerIdentifiable;
import com.futuredyme.GenericData.Services.ServiceCategory;
import com.futuredyme.GenericData.Services.ServiceProductType;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;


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
        @UniqueConstraint(name = "uc_knowledgelevel", columnNames = {"level_ordinal", "service_category_id"})
})
public class KnowledgeLevel implements IntegerIdentifiable {
    @Basic(fetch = FetchType.EAGER)
    String name;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;
    @Column(
            name = "level_ordinal",
            unique = true,
            nullable = false
    )
    @Basic(fetch = FetchType.EAGER)
    private Integer levelOrdinal;


    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;

    @OneToMany(mappedBy = "knowledgeLevel", orphanRemoval = true)
    private Set<ServiceProductType> serviceProductTypes = new LinkedHashSet<>();

    public KnowledgeLevel(String name, ServiceCategory serviceCategory, int levelOrdinal) {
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

    public Set<ServiceProductType> getServiceProductTypes() {
        return serviceProductTypes;
    }

    public void setServiceProductTypes(Set<ServiceProductType> serviceProductTypes) {
        this.serviceProductTypes = serviceProductTypes;
    }

    public Integer getLevelOrdinal() {
        return levelOrdinal;
    }

    public void setLevelOrdinal(Integer levelOrdinal) {
        this.levelOrdinal = levelOrdinal;
    }

    public void setServiceCategory(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer subjectId) {
        this.id = subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategory);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KnowledgeLevel that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceProductCategoryType());
    }

    public @NotNull String getName() {
        return name;
    }

    public ServiceCategory getServiceProductCategoryType() {
        return serviceCategory;
    }

    public void setServiceProductCategoryType(ServiceCategory serviceCategory) {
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
}
