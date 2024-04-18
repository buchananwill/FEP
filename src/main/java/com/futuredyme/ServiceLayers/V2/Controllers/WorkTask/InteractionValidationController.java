package com.futuredyme.ServiceLayers.V2.Controllers.WorkTask;

import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Entities.ServiceCategory.WorkTaskTypeAttributes.Validation.InteractionBasedValidationDto;
import com.futuredyme.ServiceLayers.V2.ApiV2;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseBatchService;
import com.futuredyme.ServiceLayers.V2.Interfaces.BaseService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.InteractionValidationBatchService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.InteractionValidationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiV2.API_V_2 + "/interactionBasedValidation")
public class InteractionValidationController extends AbstractCrudBatchController<InteractionBasedValidation, InteractionBasedValidationDto, Long> {


    private final Logger logger = LoggerFactory.getLogger(InteractionValidationController.class);

    private final InteractionValidationService interactionValidationService;

    private final InteractionValidationBatchService interactionValidationBatchService;

    public InteractionValidationController(InteractionValidationService interactionValidationService, InteractionValidationBatchService interactionValidationBatchService) {
        this.interactionValidationService = interactionValidationService;
        this.interactionValidationBatchService = interactionValidationBatchService;
    }

    @Override
    protected BaseBatchService<InteractionBasedValidation, InteractionBasedValidationDto, Long> getBatchingService() {
        return interactionValidationBatchService;
    }

    @Override
    protected BaseService<InteractionBasedValidation, InteractionBasedValidationDto, Long> getBaseService() {
        return interactionValidationService;
    }

    @Override
    protected Logger getLogger() {
        return logger;
    }
}
