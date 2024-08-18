package com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation;

import com.futuredyme.Dto.Generic.Primary.InteractionBasedValidationDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "interaction_based_validation")
public class InteractionBasedValidation extends ValidationType implements SelfSerializing<InteractionBasedValidation, InteractionBasedValidationDto, Long> {
    
    public InteractionBasedValidation() {
    }

    public InteractionBasedValidation(String name) {
        setName(name);
    }

    @Override
    public InteractionBasedValidationDto convertToDto() {
        return new InteractionBasedValidationDto(getId(), getName());
    }
}
