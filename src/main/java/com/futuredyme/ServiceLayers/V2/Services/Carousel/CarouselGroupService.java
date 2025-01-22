package com.futuredyme.ServiceLayers.V2.Services.Carousel;

import com.futuredyme.Dto.Generic.Primary.CarouselGroupDto;
import com.futuredyme.Dto.Generic.Secondary.CarouselLeanDto;
import com.futuredyme.Dto.Generic.Secondary.KnowledgeLevelDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Carousel;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroup;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.CarouselGroupOption;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.Carousel.Factory;
import com.futuredyme.Entities.Scheduling.Series.SchemaGraph.WorkSchemaNode;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import com.futuredyme.ServiceLayers.V2.Services.KnowledgeLabels.KnowledgeLevelService;
import com.futuredyme.ServiceLayers.V2.Services.WorkTask.WorkTypeService;
import jakarta.persistence.EntityManager;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CarouselGroupService extends AbstractBaseService<
        CarouselGroup,
        CarouselGroupDto

        > {


    private final EntityManager entityManager;
    @Override
    protected EntityManager getEntityManager() {
        return entityManager;
    }
    private final CarouselGroupRepository carouselGroupRepository;

    private final WorkSchemaRepository workSchemaRepository;

    private final CarouselRepository carouselRepository;

    private final KnowledgeLevelService knowledgeLevelService;
    private final WorkSchemaNodeRepository workSchemaNodeRepository;
    private final CarouselGroupOptionRepository carouselGroupOptionRepository;

    public CarouselGroupService(EntityManager entityManager, CarouselGroupRepository carouselGroupRepository, WorkSchemaRepository workSchemaRepository, WorkTypeService workTypeService, CarouselRepository carouselRepository, KnowledgeLevelService knowledgeLevelService, WorkSchemaNodeRepository workSchemaNodeRepository, CarouselGroupOptionRepository carouselGroupOptionRepository) {
        this.entityManager = entityManager;
        this.carouselGroupRepository = carouselGroupRepository;
        this.workSchemaRepository = workSchemaRepository;
        this.carouselRepository = carouselRepository;
        this.knowledgeLevelService = knowledgeLevelService;
        this.workSchemaNodeRepository = workSchemaNodeRepository;
        this.carouselGroupOptionRepository = carouselGroupOptionRepository;
    }



    @Override
    protected JpaSpecificationExecutor<CarouselGroup> getSpecificationExecutor() {
        return carouselGroupRepository;
    }

    @Override
    protected Function<CarouselGroupDto, CarouselGroup> getEntityCreateAndSaveFunction() {
        return (carouselGroupDto -> getEntityCreationFunction().apply(carouselGroupDto));
    }

    @Override
    protected Function<CarouselGroupDto, CarouselGroup> getEntityCreationFunction() {
        return dto -> {
            Function<String, WorkSchemaNode> stringToNode = (String string) -> Factory.getWorkSchemaNode(workSchemaNodeRepository, string);
            CarouselGroup carouselGroup = Factory.create(stringToNode, dto.getName());
            carouselGroupRepository.save(carouselGroup);
            Optional.ofNullable(dto.getKnowledgeLevel())
                    .map(knowledgeLevelService::getOrCreateEntity)
                    .ifPresent(carouselGroup::setKnowledgeLevel);
            carouselGroup.setName(dto.getName());
            dto.getCarousels().forEach(carouselLeanDto -> {
                Factory.create(stringToNode, carouselGroup, carouselLeanDto.getCarouselOrdinal());
            });
            List<WorkSchema> workSchemaList = workSchemaRepository.findAllById(dto.getElementIdSet());
            workSchemaList.forEach(carouselGroup::addItem);

            return carouselGroup;
        };
    }

    @Override
    protected PatchFromDto<CarouselGroup, CarouselGroupDto> getPatchingFunction() {
        return (carouselGroup, carouselGroupDto) -> {
            carouselGroup.setName(carouselGroupDto.getName());
            // Todo: Implement updating the carousels and options attached to this group.
            return carouselGroup;
        };
    }

    @Override
    protected JpaRepository<CarouselGroup, Long> getRepository() {
        return carouselGroupRepository;
    }



    @Override
    protected Specification<CarouselGroup> createSpecFromDto(CarouselGroupDto carouselGroupDto) {
        Integer nullableInteger = Optional.ofNullable(carouselGroupDto.getKnowledgeLevel()).map(KnowledgeLevelDto::getLevelOrdinal).orElse(null);
        return SpecificationUtils.createSpecification(root -> root.get("knowledgeLevel").get("levelOrdinal"), nullableInteger);
    }

    @Override
    public void deleteEntity(Long id) {
        carouselGroupRepository.findById(id).ifPresent(carouselGroupRepository::delete);
    }

    protected Function<Map<CarouselGroup, List<CarouselGroupOption>>, List<CarouselGroupDto>> getMapToDtoListFunction() {
        return (carouselGroupListMap -> {
            Set<CarouselGroup> carouselGroups = carouselGroupListMap.keySet();
            Set<Long> uuidSet = carouselGroups.stream().map(CarouselGroup::getId).collect(Collectors.toSet());
            Specification<Carousel> specificationIn = SpecificationUtils.createSpecificationIn(carouselRoot -> carouselRoot.get("carouselGroup").get("id"), uuidSet);
            Map<Long, List<CarouselLeanDto>> collect = carouselRepository.findAll(specificationIn).stream()
                    .collect(Collectors.groupingBy(carousel -> carousel.getCarouselGroup().getId()))
                    .entrySet().stream()
                    .collect(Collectors.toMap(
                            Map.Entry::getKey,
                            entry -> entry.getValue().stream().map(carousel -> new CarouselLeanDto(carousel.getId(), carousel.getCarouselOrdinal())).toList()
                    ));
            return carouselGroups.stream().map(carouselGroup -> new CarouselGroupDto(
                    carouselGroup.getId(),
                    carouselGroup.getName(),
                    collect.get(carouselGroup.getId()),
                    carouselGroupListMap.get(carouselGroup).stream().map(CarouselGroupOption::convertToDto).toList(),
                    carouselGroup.getKnowledgeLevel().convertToDto()
            )).toList();
        });
    }

}
