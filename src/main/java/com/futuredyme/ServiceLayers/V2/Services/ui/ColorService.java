package com.futuredyme.ServiceLayers.V2.Services.ui;

import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.ui.Color;
import com.futuredyme.Entities.ui.ColorDto;
import com.futuredyme.Entities.ui.ColorRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class ColorService extends AbstractBaseService<Color, ColorDto, Long> {

    private final ColorRepository colorRepository;

    public ColorService(ColorRepository colorRepository) {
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
        return SpecificationUtils.createColorSpecification(Color.class, colorDto);
    }

    @Override
    protected JpaSpecificationExecutor<Color> getSpecificationExecutor() {
        return colorRepository;
    }
}
