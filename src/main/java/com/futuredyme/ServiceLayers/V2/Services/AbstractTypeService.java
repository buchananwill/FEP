package com.futuredyme.ServiceLayers.V2.Services;

import com.futuredyme.Dto.Interfaces.TypeDto;
import com.futuredyme.Entities.Interfaces.EntityWithType;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.TypeFor;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.springframework.data.jpa.domain.Specification;

import java.util.Optional;
import java.util.function.Function;

public abstract class AbstractTypeService<
        Entity extends EntityWithType<Entity, TypeForE, DtoForType>,
        TypeForE extends TypeFor<Entity, TypeForE, DtoForType>,
        DtoForType extends TypeDto<TypeForE, DtoForType>
        > extends AbstractBaseService<TypeForE, DtoForType, Long> implements TypeService<Entity, TypeForE, DtoForType> {


    protected Function<Root<Entity>, Path<Long>> TYPE_ID_PATH_FUNCTION = root -> root.get("type").get("id");
    protected Function<Root<TypeForE>, Path<String>> TYPE_NAME_PATH_FUNCTION = root -> root.get("name");

    @Override
    public TypeForE getOrCreateEntity(DtoForType dto) {
        // Try to find by ID first
        Optional<TypeForE> typeForE = Optional.ofNullable(dto.getId()).flatMap(id -> getRepository().findById(id));
        if (typeForE.isPresent()) {

            TypeForE typeForEFound = typeForE.get();
            if (typeForEFound.getName().equals(dto.getName())) return typeForEFound;
            else System.out.println("WARNING: ID/NAME MISMATCH");
        }

        Specification<TypeForE> specFromDto = createSpecFromDto(dto);


        // If not found, try to find by example
        Optional<TypeForE> existingTypeByName = getSpecificationExecutor().findOne(specFromDto);
        return existingTypeByName.orElseGet(() -> getEntityCreateAndSaveFunction().apply(dto));

    }

    /**
     * This is a default, minimalist implementation, which may need augmenting in more complex types.
     * */
    @Override
    protected PatchFromDto<TypeForE, DtoForType> getPatchingFunction() {
        return ((typeForE, dto) -> {
            typeForE.setName(dto.getName());
            return typeForE;
        });
    }
}
