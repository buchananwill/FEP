package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.ServiceLayers.Dto.Generic.KnowledgeDomainDto;
import com.futuredyme.ServiceLayers.Dto.Generic.KnowledgeLevelDto;
import com.futuredyme.ServiceLayers.Dto.Generic.ServiceCategoryDto;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.ServiceCategoryRepository;
import com.futuredyme.ServiceLayers.Services.Utils.IdentifierParser;
import org.hibernate.HibernateException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;

import java.util.*;

@Service
public class ServiceCategoryService {

    private final IdentifierParser<ServiceCategory> identifierParser = new IdentifierParser<>();

    private final KnowledgeDomainRepository knowledgeDomainRepository;
    private final KnowledgeLevelRepository knowledgeLevelRepository;
    private final ServiceCategoryRepository serviceCategoryRepository;

    public ServiceCategoryService(KnowledgeDomainRepository knowledgeDomainRepository, KnowledgeLevelRepository knowledgeLevelRepository, ServiceCategoryRepository serviceCategoryRepository) {
        this.knowledgeDomainRepository = knowledgeDomainRepository;
        this.knowledgeLevelRepository = knowledgeLevelRepository;
        this.serviceCategoryRepository = serviceCategoryRepository;
    }

    @Transactional
    public List<KnowledgeLevelDto> getKnowledgeLevels() {
        List<KnowledgeLevel> knowledgeLevels = knowledgeLevelRepository.findAll();
        return knowledgeLevels.stream()
                .sorted(Comparator.comparingInt(KnowledgeLevel::getLevelOrdinal))
                .map(KnowledgeLevelDto::extract)
                .toList();

    }
    @Transactional
    public List<KnowledgeLevelDto> getKnowledgeLevelsByServiceCategoryIdentifier(String identifier) {
        List<KnowledgeLevel> knowledgeLevels;
        if (identifierParser.isId(identifier)) {
            knowledgeLevels = knowledgeLevelRepository.findByServiceCategory_IdOrderByLevelOrdinalAsc(identifierParser.parseId(identifier));
        } else {
            knowledgeLevels = knowledgeLevelRepository.findByServiceCategory_NameIgnoreCase(identifier);
        }

            return knowledgeLevels.stream()
                    .sorted(Comparator.comparingInt(KnowledgeLevel::getLevelOrdinal))
                    .map(KnowledgeLevelDto::extract)
                    .toList();
    }


    @Transactional
    public List<KnowledgeDomainDto> getKnowledgeDomains() {
        return knowledgeDomainRepository.findAll().stream().map(KnowledgeDomainDto::extract).toList();
    }

    @Transactional
    public List<KnowledgeDomainDto> getKnowledgeDomainsByServiceCategoryIdentifier(String identifier) {
        List<KnowledgeDomain> knowledgeDomains;
        if (identifierParser.isId(identifier)) {
            knowledgeDomains = knowledgeDomainRepository.findByServiceCategory_Id(identifierParser.parseId(identifier));
        } else {
            knowledgeDomains = knowledgeDomainRepository.findByServiceCategory_NameIgnoreCase(identifier);
        }
        return knowledgeDomains.stream().map(KnowledgeDomainDto::extract).sorted(Comparator.comparing(KnowledgeDomainDto::getName)).toList();
    }

    public ServiceCategoryDto getById(Long id) {
        Optional<ServiceCategory> byId = serviceCategoryRepository.findById(id);
        return ServiceCategoryDto.extract(byId.orElseThrow());
    }

    public ServiceCategoryDto getByName(String name) {
        return ServiceCategoryDto.extract(serviceCategoryRepository.findByNameIgnoreCase(name));
    }

    @Transactional
    public List<String> getServiceCategoryNames() {
        return serviceCategoryRepository.findAll().stream().map(ServiceCategory::getName).filter(Objects::nonNull).toList();
    }

    @Transactional
    public ServiceCategoryDto getByIdentifier(String identifier) {
        if (identifierParser.isId(identifier)) {
            return (getById(identifierParser.parseId(identifier)));
        } else {
            return getByName(identifier);
        }
    }

    @Transactional
    public KnowledgeDomainDto patchKnowledgeDomain(String identifier, KnowledgeDomainDto knowledgeDomainDto) {
        Optional<KnowledgeDomain> byId = knowledgeDomainRepository.findById(knowledgeDomainDto.getId());
        if (byId.isPresent()) {
            KnowledgeDomain knowledgeDomain = byId.get();
            knowledgeDomain.setName(knowledgeDomainDto.getName());
//            knowledgeDomain.setServiceCategory(knowledgeDomain.getServiceCategory());
            knowledgeDomainRepository.saveAndFlush(knowledgeDomain);
            return KnowledgeDomainDto.extract(knowledgeDomain);
        } else {
            throw new NoSuchElementException(String.format("Could not find knowledgeDomain with ID: %s", knowledgeDomainDto.getId()));
        }
    }
}
