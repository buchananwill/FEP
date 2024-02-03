package com.futuredyme.Generic.Data.Services.ProductTypeAttributes.Validation;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "interaction_based_validation")
public class InteractionBasedValidation extends DeliveryValidationType {

    @Override
    public String getName() {
        return super.getName();
    }

    @Override
    public void setName(String name) {
        super.setName(name);
    }

    @Id
    @Override
    public Integer getId() {
        return super.getId();
    }

    public InteractionBasedValidation() {
    }

    public InteractionBasedValidation(String name) {
        setName(name);
    }

}
