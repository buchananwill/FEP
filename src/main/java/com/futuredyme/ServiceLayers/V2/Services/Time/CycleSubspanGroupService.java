package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Secondary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Secondary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanGroupRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanJoinRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionService;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CycleSubspanGroupService extends AbstractCollectionBatchService<CycleSubspanGroup, CycleSubspanGroupDto, Long, CycleSubspanJoin, CycleSubspan, Long> {

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;

    public CycleSubspanGroupService(CycleSubspanGroupRepository cycleSubspanGroupRepository, CycleSubspanRepository cycleSubspanRepository, CycleSubspanJoinRepository cycleSubspanJoinRepository) {
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
    }

    @Override
    protected JpaRepository<CycleSubspanGroup, Long> getRepository() {
        return cycleSubspanGroupRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CycleSubspanGroup> getSpecificationExecutor() {
        return cycleSubspanGroupRepository;
    }

    @Override
    protected Function<CycleSubspanGroupDto, CycleSubspanGroup> getEntityCreationWithoutItemsFunction() {
        return (cycleSubspanGroupDto -> new CycleSubspanGroup());
    }

    @Override
    protected JpaRepository<CycleSubspanJoin, Long> getItemRepository() {
        return cycleSubspanJoinRepository;
    }

    @Override
    protected JpaRepository<CycleSubspan, Long> getEntityReferencedRepository() {
        return cycleSubspanRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CycleSubspanJoin> getItemExecutor() {
        return cycleSubspanJoinRepository;
    }

    @Override
    protected Specification<CycleSubspanJoin> getCollectionIdItemSpecification(List<Long> idList) {
        return SpecificationUtils.createSpecificationIn(root -> root.get("cycleSubspanGroup").get("id"), idList);
    }

    @Override
    protected BiFunction<CycleSubspanGroup, CycleSubspan, CycleSubspanJoin> getCollectionElementItemMapper() {
        return ((cycleSubspanGroup, cycleSubspan) -> new CycleSubspanJoin(cycleSubspan, cycleSubspanGroup));
    }

    @Override
    protected PatchFromDto<CycleSubspanGroup, CycleSubspanGroupDto> getPutEntityItselfFunction() {
        return (cycleSubspanGroup, cycleSubspanGroupDto) -> cycleSubspanGroup;
    }


    /**
     * TODO Take this example of mixing a defined query with a graph, and use it to optimise other fetch-join situations.
     * */
    @Override
    protected Function<Map<CycleSubspanGroup, List<CycleSubspanJoin>>, List<CycleSubspanGroupDto>> getMapToDtoListFunction() {
        return (cycleSubspanGroupListMap -> {
            Map<CycleSubspanJoin, CycleSubspanJoinDto> joinToDtoMap = cycleSubspanJoinRepository.findAllWithGraph().stream().collect(Collectors.toMap(
                    Function.identity(),
                    CycleSubspanJoin::convertToDto
            ));
            return cycleSubspanGroupListMap.entrySet().stream().map(entry -> {
                List<CycleSubspanJoinDto> list = entry.getValue().stream().map(joinToDtoMap::get).toList();
                return new CycleSubspanGroupDto(
                        entry.getKey().getId(), list
                );
            }).toList();
        });
    }
}
