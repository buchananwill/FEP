package com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation;

import com.futuredyme.Data.Generic.Services.ServiceProductType;
import jakarta.persistence.*;

import java.util.LinkedHashSet;
import java.util.Set;

@Entity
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
