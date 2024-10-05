package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Primary.CycleSubspanGroupDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanGroupEditDto;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanJoinDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Interfaces.SelfSerializing;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Entities.Time.CycleSubspanGroup;
import com.futuredyme.Entities.Time.CycleSubspanJoin;
import com.futuredyme.EntityViews.time.CycleSubspanGroupView;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewRepository;
import com.futuredyme.Sandbox.GeneratorsV2.CycleSubspanGroupGenerator;
import com.futuredyme.ServiceLayers.Repositories.*;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CycleSubspanGroupService extends AbstractBaseService<CycleSubspanGroup, CycleSubspanGroupDto, Long> {

    private final CycleSubspanGroupRepository cycleSubspanGroupRepository;

    private final CycleSubspanRepository cycleSubspanRepository;

    private final CycleSubspanJoinRepository cycleSubspanJoinRepository;

    private final CycleRepository cycleRepository;
    private final CycleSubspanGroupViewRepository cycleSubspanGroupViewRepository;

    public CycleSubspanGroupService(CycleSubspanGroupRepository cycleSubspanGroupRepository, CycleSubspanRepository cycleSubspanRepository, CycleSubspanJoinRepository cycleSubspanJoinRepository, CycleRepository cycleRepository,
                                    CycleSubspanGroupViewRepository cycleSubspanGroupViewRepository) {
        this.cycleSubspanGroupRepository = cycleSubspanGroupRepository;
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
        this.cycleRepository = cycleRepository;
        this.cycleSubspanGroupViewRepository = cycleSubspanGroupViewRepository;
    }


    @Override
    protected JpaSpecificationExecutor<CycleSubspanGroup> getSpecificationExecutor() {
        return cycleSubspanGroupRepository;
    }


    /**
     * Must save immediately in order to add joins before returning.
     * */
    @Override
    protected Function<CycleSubspanGroupDto, CycleSubspanGroup> getEntityCreateAndSaveFunction() {
        return cycleSubspanGroupDto -> getEntityCreationFunction().apply(cycleSubspanGroupDto);
    }

    @Override
    protected Function<CycleSubspanGroupDto, CycleSubspanGroup> getEntityCreationFunction() {
        return cycleSubspanGroupDto -> {
            List<Long> cycleSubspanIdList = cycleSubspanGroupDto.getCycleSubspanJoins()
                    .stream()
                    .map(CycleSubspanJoinDto::getCycleSubspanId)
                    .toList();
            CycleSubspanGroup cycleSubspanGroup = CycleSubspanGroup.createCycleSubspanGroup(cycleSubspanIdList, cycleSubspanGroupRepository, cycleSubspanRepository);
            return cycleSubspanGroup;
        };
    }

    /**
     * Does nothing as CSGs are immutable.
     * */
    @Override
    protected PatchFromDto<CycleSubspanGroup, CycleSubspanGroupDto> getPatchingFunction() {
        return (cycleSubspanGroup, cycleSubspanGroupDto) -> cycleSubspanGroup;
    }

    @Override
    protected JpaRepository<CycleSubspanGroup, Long> getRepository() {
        return cycleSubspanGroupRepository;
    }

    /**
     * TODO Take this example of mixing a defined query with a graph, and use it to optimise other fetch-join situations.
     * */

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
                    sizesList
            );
        }).toList();
    }

    @NotNull
    private Map<CycleSubspan, List<CycleSubspanJoin>> getJoinOrdinalOneListMap(Long cycleId) {
        List<CycleSubspanJoin> allWithGraph = cycleSubspanJoinRepository.findAllWithGraph(cycleId);
        List<CycleSubspan> allCycleSubspans = cycleSubspanRepository.findByCycle_Id(cycleId);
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
        List<CycleSubspan> cycleSubspans = cycleSubspanRepository.findByCycle_Id(parentCycleId);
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
                    CycleSubspanGroup cycleSubspanGroup = cycleSubspanGroupRepository.save(new CycleSubspanGroup());
                    cycleSubspansForNewGroup.forEach(cycleSubspanGroup::addCycleSubspanJoin);
                    creationSet.add(cycleSubspanGroup);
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

//        cycleSubspanGroupRepository.saveAllAndFlush(creationSet); // <-- I think this is redundant now because we need to save the new CSGs inline. 24-9-2024

        // Use the get method to return the updated groups.
        return getGroupEditList(parentCycleId);
    }

    @Transactional
    public List<CycleSubspanGroupDto> generateDefaultContiguousCycleSubspanGroups(Long cycleId) {
        return cycleRepository.findById(cycleId).map(cycle -> CycleSubspanGroupGenerator.generateContiguousCycleSubspanGroups(cycle, new HashSet<>(), cycleSubspanGroupRepository, cycleSubspanRepository, cycle.getValidCycleSubspanGroupSizes())).map(list -> {
            return list.stream().map(CycleSubspanGroup::convertToDto).toList();
        }).orElse(new ArrayList<>());
    }

    public List<CycleSubspanGroupViewDto> getGroupViewList(Long cycleId) {
        List<CycleSubspanGroupView> csgViews = cycleSubspanGroupViewRepository.findByCycle_Id(cycleId);
        return csgViews.stream().distinct().map(SelfSerializing::convertToDto).toList();
    }
}
