package com.futuredyme.ServiceLayers.AcademicScheduling.Outbound.Services;

import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Data.Generic.Services.ServiceCategory;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.KnowledgeLevelDto;
import com.futuredyme.ServiceLayers.AcademicScheduling.Dto.ServiceCategoryDto;
import com.futuredyme.ServiceLayers.Database.Repositories.KnowledgeDomainRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.KnowledgeLevelRepository;
import com.futuredyme.ServiceLayers.Database.Repositories.ServiceCategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class ServiceCategoryService {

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
    public List<KnowledgeLevelDto> getKnowledgeLevelsByServiceCategoryId(Long id) {
        List<KnowledgeLevel> knowledgeLevels = knowledgeLevelRepository.findByServiceCategory_IdOrderByLevelOrdinalAsc(id);
        return knowledgeLevels.stream()
                .sorted(Comparator.comparingInt(KnowledgeLevel::getLevelOrdinal))
                .map(KnowledgeLevelDto::extract)
                .toList();

    }

    @Transactional
    public ServiceCategoryDto getById(Long id) {
        Optional<ServiceCategory> byId = serviceCategoryRepository.findById(id);
        return ServiceCategoryDto.extract(byId.orElseThrow());
    }
}
