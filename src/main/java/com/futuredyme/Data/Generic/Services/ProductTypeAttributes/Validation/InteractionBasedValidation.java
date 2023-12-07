package com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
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
