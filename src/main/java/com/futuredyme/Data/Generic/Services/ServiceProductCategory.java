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
public class ServiceProductCategory implements IntegerIdentifiable {
    @Id
    @GeneratedValue
    @Column(name = "id")
    private Integer id;

    @NotNull
    private String name = "";
    @ManyToOne(cascade = {CascadeType.MERGE, CascadeType.PERSIST}, fetch = FetchType.LAZY)
    @JoinColumn(name = "serviceProductCategoryType_id")
    private ServiceProductCategoryType serviceProductCategoryType;


    public ServiceProductCategory(String name, ServiceProductCategoryType serviceProductCategoryType) {
        setName(name);
        this.serviceProductCategoryType = serviceProductCategoryType;
    }

    public ServiceProductCategory() {
    }

    public ServiceProductCategoryType getServiceProductCategoryType() {
        return serviceProductCategoryType;
    }

    public void setServiceProductCategoryType(ServiceProductCategoryType serviceProductCategoryType) {
        this.serviceProductCategoryType = serviceProductCategoryType;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer subjectId) {
        this.id = subjectId;
    }

    public @NotNull String getName() {
        return name;
    }

    public void setName(@NotNull String name) {
        this.name = name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceProductCategory that)) return false;
        return Objects.equals(name, that.getName()) && Objects.equals(serviceProductCategoryType, that.getServiceProductCategoryType());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, serviceProductCategoryType);
    }

    @Override
    public String toString() {
        return "ServiceProductCategory{" +
                serviceProductCategoryType +
                ": '" + name + "'" +
                '}';
    }

}
