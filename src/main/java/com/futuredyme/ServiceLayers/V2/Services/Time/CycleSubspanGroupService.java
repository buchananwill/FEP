package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanGroupEditDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.Sandbox.GeneratorsV2.CycleSubspanGroupGenerator;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractCollectionBatchService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CycleSubspanGroupService extends AbstractCollectionBatchService<CycleSubspanGroup, CycleSubspanGroupDto, CycleSubspanJoin, CycleSubspan, Long, CycleSubspanJoinDto> {

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;

    private final CycleRepository cycleRepository;

    public CycleSubspanGroupService(CycleSubspanGroupRepository cycleSubspanGroupRepository, CycleSubspanRepository cycleSubspanRepository, CycleSubspanJoinRepository cycleSubspanJoinRepository, CycleRepository cycleRepository) {
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
        this.cycleRepository = cycleRepository;
    }

    @Override
    protected JpaRepository<CycleSubspanGroup, UUID> getRepository() {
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
    protected Specification<CycleSubspanJoin> getCollectionIdItemSpecification(List<UUID> idList) {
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

    @Transactional(readOnly = true)
    public List<CycleSubspanGroupEditDto> getGroupEditList(Long cycleId) {
        Map<CycleSubspan, List<CycleSubspanJoin>> cycleSubspanListMap = getJoinOrdinalOneListMap(cycleId);
        return cycleSubspanListMap.entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .map(entry -> {
            CycleSubspanDto cycleSubspanDto = entry.getKey().convertToDto();
            List<Integer> sizesList = entry.getValue().stream()
                    .map(CycleSubspanJoin::getCycleSubspanGroup)
                    .map(CycleSubspanGroup::getSize)
                    .toList();
            return new CycleSubspanGroupEditDto(
                    cycleSubspanDto.getId(),
                    cycleSubspanDto.getTimeSpanDto(),
                    cycleId,
                    cycleSubspanDto.getName(),
                    cycleSubspanDto.getZeroIndexedCycleDay(),
                    sizesList,
                    entry.getKey().getParentCycle().getMaxGroupSize()
            );
        }).toList();
    }

    @NotNull
    private Map<CycleSubspan, List<CycleSubspanJoin>> getJoinOrdinalOneListMap(Long cycleId) {
        List<CycleSubspanJoin> allWithGraph = cycleSubspanJoinRepository.findAllWithGraph(cycleId);
        List<CycleSubspan> allCycleSubspans = cycleSubspanRepository.findByParentCycle_Id(cycleId);
        Map<CycleSubspan, List<CycleSubspanJoin>> cycleSubspanListMap = allWithGraph.stream()
                .collect(Collectors.groupingBy(CycleSubspanJoin::getCycleSubspan))
                .entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().stream().filter(join -> join.getJoinOrdinal().equals(1)).toList()
                ));
        return allCycleSubspans.stream().collect(Collectors.toMap(
                cs -> cs,
                cs -> Optional.ofNullable(cycleSubspanListMap.get(cs)).orElse(new ArrayList<>())
        ));
    }

    @Transactional
    public List<CycleSubspanGroupEditDto> putGroupEditList(List<CycleSubspanGroupEditDto> dtoList) {
        Set<CycleSubspanGroup> deletionSet = new HashSet<>();
        List<CycleSubspanGroup> creationSet = new ArrayList<>();
        Long parentCycleId = dtoList.get(0).getParentCycleId();
        Map<CycleSubspan, List<CycleSubspanJoin>> joinOrdinalOneListMap = getJoinOrdinalOneListMap(parentCycleId);
        Map<Long, CycleSubspanGroupEditDto> longCycleSubspanGroupEditDtoMap = MappingFunctions.mapIdsToEntities(dtoList);
        Map<Long, CycleSubspan> longCycleSubspanMap = MappingFunctions.mapIdsToEntities(cycleSubspanRepository.findAllById(longCycleSubspanGroupEditDtoMap.keySet()));
        Map<CycleSubspanGroupEditDto, CycleSubspan> cycleSubspanGroupEditDtoCycleSubspanMap = MappingFunctions.joinMapsOnCommonKey(longCycleSubspanGroupEditDtoMap, longCycleSubspanMap);
        List<CycleSubspan> cycleSubspans = cycleSubspanRepository.findByParentCycle_Id(parentCycleId);
        cycleSubspans.sort(Comparator.naturalOrder());

        // From the DTO list, make any CycleSubspanGroups that don't yet exist.
        for (Map.Entry<CycleSubspanGroupEditDto, CycleSubspan> entry : cycleSubspanGroupEditDtoCycleSubspanMap.entrySet()) {
            CycleSubspanGroupEditDto dto = entry.getKey();
            CycleSubspan cycleSubspan = entry.getValue();
            List<CycleSubspanJoin> cycleSubspanJoins = joinOrdinalOneListMap.get(cycleSubspan);
            boolean noJoins = cycleSubspanJoins == null;
            for (Integer groupSize : dto.getSizesStartingAtCycleSubspanId()) {
                if (noJoins || cycleSubspanJoins.stream().noneMatch(join -> join.getCycleSubspanGroup().getSize().equals(groupSize))) {
                    int i = cycleSubspans.indexOf(cycleSubspan);
                    if (i + groupSize > cycleSubspans.size()) throw new IllegalArgumentException("Request attempted to wrap around end of cycle.");
                    List<CycleSubspan> cycleSubspansForNewGroup = new ArrayList<>();
                    for (int j = i; j < i+groupSize; j++) {
                        int safeIndex = j % cycleSubspans.size();
                        cycleSubspansForNewGroup.add(cycleSubspans.get(safeIndex));
                    }
                    creationSet.add(new CycleSubspanGroup(cycleSubspansForNewGroup));
                }
            }
        }

        // From all the CycleSubspans that had joins, validate every join that already was in the database against the list of DTOs.
        for (CycleSubspan cycleSubspan : joinOrdinalOneListMap.keySet()) {
            List<CycleSubspanJoin> cycleSubspanJoins = joinOrdinalOneListMap.get(cycleSubspan);
            boolean noJoins = cycleSubspanJoins == null;
            if (!noJoins) {
                CycleSubspanGroupEditDto dto = longCycleSubspanGroupEditDtoMap.get(cycleSubspan.getId());
                // If no DTO received for this CycleSubspan, make no changes.
                if (dto ==null) continue;
                for (CycleSubspanJoin cycleSubspanJoin : cycleSubspanJoins) {
                    Integer size = cycleSubspanJoin.getCycleSubspanGroup().getSize();
                    if (!dto.getSizesStartingAtCycleSubspanId().contains(size)) {
                        deletionSet.add(cycleSubspanJoin.getCycleSubspanGroup());
                    }
                }
            }
        }

        cycleSubspanGroupRepository.deleteAll(deletionSet);
        cycleSubspanGroupRepository.saveAllAndFlush(creationSet);

        // Use the get method to return the updated groups.
        return getGroupEditList(parentCycleId);
    }

    @Transactional
    public List<CycleSubspanGroupDto> generateDefaultContiguousCycleSubspanGroups(Long cycleId) {
        return cycleRepository.findById(cycleId).map(cycle -> CycleSubspanGroupGenerator.generateContiguousCycleSubspanGroups(cycle, new HashSet<>())).map(list -> {
            cycleSubspanGroupRepository.saveAllAndFlush(list);
            return list.stream().map(CycleSubspanGroup::convertToDto).toList();
        }).orElse(new ArrayList<>());
    }

}
