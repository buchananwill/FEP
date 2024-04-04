package com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation;

import jakarta.persistence.*;

@NamedEntityGraph(
        name = "OutcomeBasedValidation.graph",
        attributeNodes = {

        }
)
@Entity
@Table(name = "outcome_based_validation")
public class OutcomeBasedValidation extends ValidationType {
    @Column(name = "success")
    private Boolean success;

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    @Override
    public Long getId() {
        return super.getId();
    }


}
