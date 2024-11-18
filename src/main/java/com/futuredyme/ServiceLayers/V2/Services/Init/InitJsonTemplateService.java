package com.futuredyme.ServiceLayers.V2.Services.Init;

import com.futuredyme.Dto.mapping.InitJsonTemplateMapper;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.Dto.InitJsonTemplateDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.function.Function;

@Service
public class InitJsonTemplateService extends AbstractBaseService<InitJsonTemplate, InitJsonTemplateDto, Long> {
    private final InitJsonTemplateMapper initJsonTemplateMapper;
    private final InitJsonTemplateRepository initJsonTemplateRepository;


    public InitJsonTemplateService(InitJsonTemplateMapper initJsonTemplateMapper,
                                   InitJsonTemplateRepository initJsonTemplateRepository) {
        super();
        this.initJsonTemplateMapper = initJsonTemplateMapper;
        this.initJsonTemplateRepository = initJsonTemplateRepository;
    }

    @Override
    protected Function<InitJsonTemplateDto, InitJsonTemplate> getEntityCreationFunction() {
        return dto -> {
            return new InitJsonTemplate(dto.name(), dto.content());
        };
    }

    @Override
    protected PatchFromDto<InitJsonTemplate, InitJsonTemplateDto> getPatchingFunction() {
        return (initJsonTemplate, initJsonTemplateDto) ->  initJsonTemplateMapper.partialUpdate(initJsonTemplateDto, initJsonTemplate);
    }

    @Override
    protected JpaRepository<InitJsonTemplate, Long> getRepository() {
        return initJsonTemplateRepository;
    }

    @Override
    protected JpaSpecificationExecutor<InitJsonTemplate> getSpecificationExecutor() {
        return initJsonTemplateRepository;
    }
}
