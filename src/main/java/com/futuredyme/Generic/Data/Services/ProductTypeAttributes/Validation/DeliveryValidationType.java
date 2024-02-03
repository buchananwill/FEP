package com.futuredyme.Generic.Data.Services.ProductTypeAttributes.Validation;

import com.futuredyme.Generic.Data.Services.ServiceProductType;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "delivery_validation_type")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class DeliveryValidationType {

    @Basic
    String name;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE)
    @Column(name = "id", nullable = false)
    private Integer id;

    @OneToMany(mappedBy = "deliveryValidationType", orphanRemoval = true)
    private Set<ServiceProductType> serviceProductTypes = new LinkedHashSet<>();

    public Set<ServiceProductType> getServiceProductTypes() {
        return serviceProductTypes;
    }

    public void setServiceProductTypes(Set<ServiceProductType> serviceProductTypes) {
        this.serviceProductTypes = serviceProductTypes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeliveryValidationType that)) return false;
        return Objects.equals(name, that.getName());
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    public Integer getId() {
        return id;
    }

    protected void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
