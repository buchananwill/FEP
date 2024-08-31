package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Dto.Generic.Primary.InteractionBasedValidationDto;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBatchService;
import org.springframework.stereotype.Service;

@Service
public class InteractionValidationBatchService extends AbstractBatchService<InteractionBasedValidation, InteractionBasedValidationDto, Long> {

    private final InteractionValidationService interactionValidationService;

    public InteractionValidationBatchService(InteractionValidationService interactionValidationService) {
        this.interactionValidationService = interactionValidationService;
    }

    @Override
    protected AbstractBaseService<InteractionBasedValidation, InteractionBasedValidationDto, Long> getAbstractBaseService() {
        return interactionValidationService;
    }
}
