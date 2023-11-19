package com.futuredyme.Data.Generic.Services;

import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;


@Entity
@Table(
        uniqueConstraints = {
                @UniqueConstraint(columnNames = {"name", "serviceProductCategoryType_id"})
        }
)
@NamedEntityGraph(
        name = "ServiceCategoryAndType",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategoryType", subgraph = "serviceCategoryType.WithName")
        },
        subgraphs = {
                @NamedSubgraph(
                        name = "serviceCategoryType.WithName",
                        attributeNodes = {
                                @NamedAttributeNode(value = "name"),
                                @NamedAttributeNode(value = "id")
                        }
                )
        }
)
public class ServiceCategory implements IntegerIdentifiable {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;

    @NotNull
    private String name = "";
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "serviceProductCategoryType_id")
    private ServiceCategoryType serviceCategoryType;


    public ServiceCategory(String name, ServiceCategoryType serviceCategoryType) {
        setName(name);
        this.serviceCategoryType = serviceCategoryType;
    }

    protected ServiceCategory() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer subjectId) {
        this.id = subjectId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceCategoryType);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceCategory that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategoryType, that.getServiceProductCategoryType());
    }

    public @NotNull String getName() {
        return name;
    }

    public ServiceCategoryType getServiceProductCategoryType() {
        return serviceCategoryType;
    }

    public void setServiceProductCategoryType(ServiceCategoryType serviceCategoryType) {
        this.serviceCategoryType = serviceCategoryType;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "ServiceProductCategory{" +
                serviceCategoryType +
                ": '" + name + "'" +
                '}';
    }

}
