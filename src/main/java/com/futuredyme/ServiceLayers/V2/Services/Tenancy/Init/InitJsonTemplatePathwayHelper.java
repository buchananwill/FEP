package com.futuredyme.ServiceLayers.V2.Services.Tenancy.Init;

import com.futuredyme.Dto.InitJsonTemplateDto;
import com.futuredyme.Entities.Init.InitJsonTemplate;
import com.futuredyme.ServiceLayers.Repositories.InitJsonTemplateRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@Component
public class InitJsonTemplatePathwayHelper {

    private final InitJsonTemplateRepository initJsonTemplateRepository;

    public InitJsonTemplatePathwayHelper(InitJsonTemplateRepository initJsonTemplateRepository) {
        this.initJsonTemplateRepository = initJsonTemplateRepository;
    }

    @Transactional(readOnly = true)
    public List<InitJsonTemplateDto> getTopologicallySortedPathway(Long templateId) {
        // Retrieve the entire pathway (ancestor to descendant)
        Comparator<InitJsonTemplate> templateComparator = (temp1, temp2) -> {
            if (temp1.getClosureManager().isNonSelfAncestorOf(temp2)) return -1;
            else if (temp2.getClosureManager().isNonSelfAncestorOf(temp1)) return 1;
            int i =  temp2.getClosuresAsParent().size() - temp1.getClosuresAsParent().size();
            if (i != 0) return i;
            else return Math.toIntExact(temp1.getId() - temp2.getId());
        };
        try {
            List<InitJsonTemplateDto> list = initJsonTemplateRepository.findPathwayByTemplateId(templateId).stream().sorted(templateComparator).map(InitJsonTemplate::convertToDto).toList();
            if (list.isEmpty()) {
                throw new NoSuchElementException("Template id resulted in empty list");
            }
            return list;
        } catch (Exception e) {
            log.error(e.getMessage());
            throw new RuntimeException(e);
        }
    }
}
