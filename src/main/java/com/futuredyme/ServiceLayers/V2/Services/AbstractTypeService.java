package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;

public abstract class AbstractTypeService<
        Entity extends EntityWithType<Entity, TypeForE, DtoForType>,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractBaseService<TypeForE, DtoForType, Long> implements TypeService<Entity, TypeForE, DtoForType> {



    
    @Override
    public TypeForE getOrCreateEntity(DtoForType dto) {
        // Try to find by ID first
        Optional<TypeForE> existingTypeById = getRepository().findById(dto.getId());
        if (existingTypeById.isPresent()) {
            return existingTypeById.get();
        }


        // If not found, try to find by name
        Specification<TypeForE> specification = SpecificationUtils.createSpecification(root -> root.get("name"), dto.getName());
        Optional<TypeForE> existingTypeByName = getSpecificationExecutor().findOne(specification);
        return existingTypeByName.orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));

    }

    /**
     * This is a default, minimalist implementation, which may need augmenting in more complex types.
     * */
    @Override
    protected PatchFromDto<TypeForE, DtoForType> getPuttingFunction() {
        return ((typeForE, dto) -> {
            typeForE.setName(dto.getName());
            return typeForE;
        });
    }
}
