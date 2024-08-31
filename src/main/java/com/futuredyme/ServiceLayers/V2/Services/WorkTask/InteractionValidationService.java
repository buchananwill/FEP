package com.futuredyme.ServiceLayers.V2.Services.WorkTask;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTaskTypeAttributes.Validation.InteractionBasedValidation;
import com.futuredyme.Dto.Generic.Primary.InteractionBasedValidationDto;
import com.futuredyme.ServiceLayers.Repositories.InteractionBasedValidationRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class InteractionValidationService extends AbstractBaseService<InteractionBasedValidation, InteractionBasedValidationDto, Long> {

    private final InteractionBasedValidationRepository interactionBasedValidationRepository;

    public InteractionValidationService(InteractionBasedValidationRepository interactionBasedValidationRepository) {
        this.interactionBasedValidationRepository = interactionBasedValidationRepository;
    }

    @Override
    protected Function<InteractionBasedValidationDto, InteractionBasedValidation> getEntityCreationFunction() {
        return interactionBasedValidationDto -> new InteractionBasedValidation(interactionBasedValidationDto.getName());
    }

    @Override
    protected Specification<InteractionBasedValidation> createSpecFromDto(InteractionBasedValidationDto interactionBasedValidationDto) {
        String name = interactionBasedValidationDto.getName();
        return SpecificationUtils.createSpecification(interactionBasedValidationRoot -> interactionBasedValidationRoot.get("name"), name);
    }

    @Override
    protected PatchFromDto<InteractionBasedValidation, InteractionBasedValidationDto> getPatchingFunction() {
        return (interactionBasedValidation, interactionBasedValidationDto) -> {
            interactionBasedValidation.setName(interactionBasedValidationDto.getName());
            return interactionBasedValidation;
        };
    }

    @Override
    protected JpaRepository<InteractionBasedValidation, Long> getRepository() {
        return interactionBasedValidationRepository;
    }

    @Override
    protected JpaSpecificationExecutor<InteractionBasedValidation> getSpecificationExecutor() {
        return interactionBasedValidationRepository;
    }
}
