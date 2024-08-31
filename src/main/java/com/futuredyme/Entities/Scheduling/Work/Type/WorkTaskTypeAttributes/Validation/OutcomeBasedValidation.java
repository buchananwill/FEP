package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation;

import com.futuredyme.Dto.ValidationTypeDto;
import jakarta.persistence.*;

import static com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService.NOT_IMPLEMENTED;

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

    @Override
    public ValidationTypeDto convertToDto() {
        throw new UnsupportedOperationException(NOT_IMPLEMENTED);
    }
}
