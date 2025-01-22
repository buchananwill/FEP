package com.futuredyme.ServiceLayers.V2.Services.ui;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.Dto.Generic.Primary.ColorDto;
import com.futuredyme.Entities.ui.ColorRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.function.Function;

@Service
public class ColorService extends AbstractBaseService<Color, ColorDto> {

    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final ColorRepository colorRepository;

    public ColorService(EntityManager entityManager, ColorRepository colorRepository) {
        this.entityManager = entityManager;
        this.colorRepository = colorRepository;
    }

    @Override
    protected Function<ColorDto, Color> getEntityCreationFunction() {
        return Color::new;
    }

    @Override
    protected PatchFromDto<Color, ColorDto> getPatchingFunction() {
        return Color::setAll;
    }

    @Override
    protected JpaRepository<Color, Long> getRepository() {
        return colorRepository;
    }

    @Override
    protected Specification<Color> createSpecFromDto(ColorDto colorDto) {
        Optional<ColorDto> colorDtoOptional = Optional.ofNullable(colorDto);
        Specification<Color> specificationR = SpecificationUtils.createSpecification(root -> root.get("colorEmbeddable").get("red"), colorDtoOptional.map(ColorDto::r).orElse(null));
        Specification<Color> specificationG = SpecificationUtils.createSpecification(root -> root.get("colorEmbeddable").get("green"), colorDtoOptional.map(ColorDto::g).orElse(null));
        Specification<Color> specificationB = SpecificationUtils.createSpecification(root -> root.get("colorEmbeddable").get("blue"), colorDtoOptional.map(ColorDto::b).orElse(null));
        Specification<Color> specificationA = SpecificationUtils.createSpecification(root -> root.get("colorEmbeddable").get("alpha"), colorDtoOptional.map(ColorDto::a).orElse(null));
        return specificationR.and(specificationG).and(specificationB).and(specificationA);
    }

    @Override
    protected JpaSpecificationExecutor<Color> getSpecificationExecutor() {
        return colorRepository;
    }
}
