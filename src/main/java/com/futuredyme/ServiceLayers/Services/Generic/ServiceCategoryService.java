package com.futuredyme.ServiceLayers.Services.Generic;

import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeDomain;
import com.futuredyme.Data.Generic.Services.WorkTaskTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.KnowledgeDomainDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.KnowledgeLevelDto;
import com.futuredyme.ServiceLayers.Dto.Generic.Primary.ServiceCategoryDto;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Repositories.ServiceCategoryRepository;
import com.futuredyme.ServiceLayers.Services.Utils.IdentifierParser;
import org.jetbrains.annotations.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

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

    @Transactional
    public List<String> getServiceCategoryNames() {
        return serviceCategoryRepository.findAll().stream().map(ServiceCategory::getName).filter(Objects::nonNull).toList();
    }

    @Transactional
    public ServiceCategoryDto getByIdentifier(String identifier) {
        return ServiceCategoryDto.extract(getServiceCategory(identifier));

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

    @Transactional
    public KnowledgeDomainDto postKnowledgeDomain(String identifier, KnowledgeDomainDto knowledgeDomainDto) {
        ServiceCategory serviceCategoryFound = getServiceCategory(identifier);
        Optional<KnowledgeDomain> byServiceCategoryIdAndName = knowledgeDomainRepository.findByServiceCategory_IdAndName(serviceCategoryFound.getId(), knowledgeDomainDto.getName());
        if (byServiceCategoryIdAndName.isPresent()) {
            throw new IllegalArgumentException(String.format("Knowledge Domain with name {%s} already exists in category %s.", knowledgeDomainDto.getName(), serviceCategoryFound.getName()));
        }
        KnowledgeDomain knowledgeDomain = new KnowledgeDomain(knowledgeDomainDto.getName(), serviceCategoryFound);
        knowledgeDomainRepository.saveAndFlush(knowledgeDomain);
        return KnowledgeDomainDto.extract(knowledgeDomain);
    }
    @Transactional
    public List<KnowledgeDomainDto> deleteKnowledgeDomains(String identifier, List<KnowledgeDomainDto> knowledgeDomainDtoList) {
        List<Long> list = knowledgeDomainDtoList.stream().map(KnowledgeDomainDto::getId).toList();
        knowledgeDomainRepository.deleteAllById(list);
        return new ArrayList<>();
    }

    @Transactional
    public List<KnowledgeLevelDto> patchKnowledgeLevelsByServiceCategoryIdentifier(String identifier, List<KnowledgeLevelDto> knowledgeLevelDtoList) {
        Map<Long, KnowledgeLevelDto> idToDtoMap = knowledgeLevelDtoList.stream().collect(Collectors.toMap(
                KnowledgeLevelDto::getId,
                Function.identity()
        ));
        List<KnowledgeLevel> allById = knowledgeLevelRepository.findAllById(idToDtoMap.keySet());
        for (KnowledgeLevel knowledgeLevel : allById) {
            KnowledgeLevelDto knowledgeLevelDto = idToDtoMap.get(knowledgeLevel.getId());
            knowledgeLevel.setName(knowledgeLevelDto.getName());
            knowledgeLevel.setLevelOrdinal(knowledgeLevelDto.getLevelOrdinal());
//            knowledgeLevel.setServiceCategory(knowledgeLevel.getServiceCategory());
        } 
        knowledgeLevelRepository.saveAllAndFlush(allById);
        return allById.stream().map(KnowledgeLevelDto::extract).toList();
    }

    @Transactional
    public KnowledgeLevelDto postKnowledgeLevel(String identifier, KnowledgeLevelDto knowledgeLevelDto) {
        ServiceCategory serviceCategoryFound = getServiceCategory(identifier);
        Optional<KnowledgeLevel> byServiceCategoryIdAndName = knowledgeLevelRepository.findByServiceCategory_IdAndName(serviceCategoryFound.getId(), knowledgeLevelDto.getName());
        if (byServiceCategoryIdAndName.isPresent()) {
            throw new IllegalArgumentException(String.format("Knowledge Domain with name {%s} already exists in category %s.", knowledgeLevelDto.getName(), serviceCategoryFound.getName()));
        }
        OptionalInt currentKnowledgeLevelCount = serviceCategoryFound.getKnowledgeLevels().stream().mapToInt(KnowledgeLevel::getLevelOrdinal).max();
        KnowledgeLevel knowledgeLevel = new KnowledgeLevel(knowledgeLevelDto.getName(), serviceCategoryFound, currentKnowledgeLevelCount.orElse(0)+1);
        knowledgeLevelRepository.saveAndFlush(knowledgeLevel);
        return KnowledgeLevelDto.extract(knowledgeLevel);
    }

    @NotNull
    private ServiceCategory getServiceCategory(String identifier) {
        Optional<ServiceCategory> serviceCategory;
        if (identifierParser.isId(identifier)) {
            serviceCategory = serviceCategoryRepository.findById(identifierParser.parseId(identifier));
        } else {
            serviceCategory = Optional.ofNullable(serviceCategoryRepository.findByNameIgnoreCase(identifier));
        }
        if (serviceCategory.isEmpty()) {
            throw new NoSuchElementException(String.format("Could not find ServiceCategory with identifier %s to create new KnowledgeDomain.", identifier));
        }
        return serviceCategory.get();
    }

    @Transactional
    public List<KnowledgeLevelDto> deleteKnowledgeLevels(String identifier, List<KnowledgeLevelDto> knowledgeLevelDtoList) {
        List<Long> list = knowledgeLevelDtoList.stream().map(KnowledgeLevelDto::getId).toList();
        knowledgeLevelRepository.deleteAllById(list);
        return new ArrayList<>();
    }
}
