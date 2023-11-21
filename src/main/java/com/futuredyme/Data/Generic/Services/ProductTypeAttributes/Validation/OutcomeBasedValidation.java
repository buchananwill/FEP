package com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;

@NamedEntityGraph(
        name = "OutcomeBasedValidation.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "id")
        }
)
@Entity
public class OutcomeBasedValidation extends DeliveryValidationType {

    @Override
    public Integer getId() {
        return super.getId();
    }


}
