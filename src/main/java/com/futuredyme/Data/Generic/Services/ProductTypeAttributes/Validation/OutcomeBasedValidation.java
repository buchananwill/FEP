package com.futuredyme.Data.Generic.Services.ProductTypeAttributes.Validation;

import jakarta.persistence.Entity;
import jakarta.persistence.NamedAttributeNode;
import jakarta.persistence.NamedEntityGraph;
import jakarta.persistence.Table;

@NamedEntityGraph(
        name = "OutcomeBasedValidation.graph",
        attributeNodes = {
                @NamedAttributeNode(value = "id")
        }
)
@Entity
@Table(name = "outcome_based_validation")
public class OutcomeBasedValidation extends DeliveryValidationType {

    @Override
    public Integer getId() {
        return super.getId();
    }


}
