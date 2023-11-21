package com.futuredyme.Data.Generic.Services.ProductTypeAttributes;

import com.futuredyme.Data.Generic.Interfaces.IntegerIdentifiable;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import jakarta.persistence.*;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;


@Entity
@NamedEntityGraph(
        name = "KnowledgeDomain",
        attributeNodes = {
                @NamedAttributeNode(value = "id"),
                @NamedAttributeNode(value = "name"),
                @NamedAttributeNode(value = "serviceCategory", subgraph = "serviceCategory.WithName")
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
public class KnowledgeDomain implements IntegerIdentifiable {
    @Basic
    String name;
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;



    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "service_category_id")
    private ServiceCategory serviceCategory;


    public KnowledgeDomain(String name, ServiceCategory serviceCategory) {
        setName(name);
        this.serviceCategory = serviceCategory;
    }

    protected KnowledgeDomain() {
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
        if (!(o instanceof KnowledgeDomain that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceCategory, that.getServiceProductCategoryType());
    }
    @Basic
    public @NotNull String getName() {
        return name;
    }

    public ServiceCategory getServiceProductCategoryType() {
        return serviceCategory;
    }

    public void setServiceProductCategoryType(ServiceCategory serviceCategory) {
        this.serviceCategory = serviceCategory;
    }

    public void setName(@NotNull String name) {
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
