package com.futuredyme.ServiceLayers.V2.Services.Time;

import com.futuredyme.Dto.Generic.Tertiary.TimeSpanDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Time.Cycle;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Dto.Generic.Tertiary.CycleSubspanDto;
import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Entities.Time.TimeSpan;
import com.futuredyme.EntityViews.time.CycleSubspanGroupViewDto;
import com.futuredyme.EntityViews.time.CycleSubspanJoinView;
import com.futuredyme.EntityViews.time.CycleSubspanView;
import com.futuredyme.EntityViews.time.CycleSubspanViewRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanJoinRepository;
import com.futuredyme.ServiceLayers.Repositories.CycleSubspanRepository;
import com.futuredyme.ServiceLayers.Repositories.SpecificationUtils;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Interfaces.TypeService;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseWithTypeService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Root;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.*;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class CycleSubspanService extends AbstractBaseWithTypeService<
        CycleSubspan,
        CycleSubspanDto,
        Long,
        TimeSpan,
        TimeSpanDto> {

    private final CycleSubspanRepository cycleSubspanRepository;

    private final CycleRepository cycleRepository;

    private final TimeSpanService timeSpanService;

    protected final CycleSubspanJoinRepository cycleSubspanJoinRepository;
    private final CycleSubspanGroupService cycleSubspanGroupService;
    private final CycleSubspanViewRepository cycleSubspanViewRepository;

    public CycleSubspanService(CycleSubspanRepository cycleSubspanRepository, CycleRepository cycleRepository, TimeSpanService timeSpanService, CycleSubspanJoinRepository cycleSubspanJoinRepository, CycleSubspanGroupService cycleSubspanGroupService,
                               CycleSubspanViewRepository cycleSubspanViewRepository) {
        this.cycleSubspanRepository = cycleSubspanRepository;
        this.cycleRepository = cycleRepository;
        this.timeSpanService = timeSpanService;
        this.cycleSubspanJoinRepository = cycleSubspanJoinRepository;
        this.cycleSubspanGroupService = cycleSubspanGroupService;
        this.cycleSubspanViewRepository = cycleSubspanViewRepository;
    }



    @Override
    protected JpaRepository<CycleSubspan, Long> getRepository() {
        return cycleSubspanRepository;
    }

    @Override
    protected JpaSpecificationExecutor<CycleSubspan> getSpecificationExecutor() {
        return cycleSubspanRepository;
    }

    @Override
    protected TypeService<CycleSubspan, TimeSpan, TimeSpanDto> getTypeService() {
        return timeSpanService;
    }

    // Todo: move the timespan spec into the timespan service and add time-based criteria?
    @Override
    protected Specification<CycleSubspan> createSpecFromDto(CycleSubspanDto cycleSubspanDto) {
        Function<Root<CycleSubspan>, Path<TimeSpan>> timespanPath = root -> root.get("timeSpan");
        Optional<TimeSpanDto> timeSpanDtoOptional = Optional.ofNullable(cycleSubspanDto.getTimeSpanDto());
        Optional<Specification<CycleSubspan>> timespanIdOrNull = timeSpanDtoOptional
                .map(TimeSpanDto::getId)
                .map(id -> SpecificationUtils.createSpecification(timespanPath.andThen(path -> path.get("id")), id));
        Long parentCycleId = cycleSubspanDto.getParentCycleId();
        Specification<CycleSubspan> specificationCycleId = SpecificationUtils.createSpecification(root -> root.get("cycle").get("id"), parentCycleId);
        Specification<CycleSubspan> zeroIndexedCycleDay = SpecificationUtils.createSpecification(root -> root.get("zeroIndexedCycleDay"), (cycleSubspanDto.getZeroIndexedCycleDay()));
        if (timespanIdOrNull.isPresent()) specificationCycleId = specificationCycleId.or(timespanIdOrNull.get());
        return specificationCycleId.and(zeroIndexedCycleDay);

    }

    @Transactional(readOnly = true)
    public List<CycleSubspanWithJoinsListDto> getCycleSubspansWithJoinsListDtos(Long cycleId) {
        List<CycleSubspanGroupViewDto> groupViewList = cycleSubspanGroupService.getGroupViewList(cycleId);
        Map<Long, CycleSubspanGroupViewDto> longCycleSubspanGroupViewDtoMap = MappingFunctions.mapIdsToEntities(groupViewList);
        List<CycleSubspanView> cycleSubspanViews = cycleSubspanViewRepository.findByCycleId(cycleId);
        Map<Long, List<CycleSubspanGroupViewDto.CycleSubspanJoinViewLeanDto>> cycleSubspanIdToLeanJoinList = groupViewList.stream().map(CycleSubspanGroupViewDto::cycleSubspanJoinViewLeanDtos)
                .flatMap(Collection::stream)
                .collect(Collectors.groupingBy(CycleSubspanGroupViewDto.CycleSubspanJoinViewLeanDto::cycleSubspanId));
        return cycleSubspanViews
                .stream()
                .map(vcsView -> CycleSubspanWithJoinsListDto.extract(
                        vcsView,
                        cycleSubspanIdToLeanJoinList.getOrDefault(vcsView.getId(), new ArrayList<>()),
                        longCycleSubspanGroupViewDtoMap)
                )
                .toList();
    }


    @Override
    public List<CycleSubspanDto> getDtosFromExampleList(List<CycleSubspanDto> exampleList) {
        Optional<Specification<CycleSubspan>> entitySpecification = super.getEntitySpecification(exampleList);
        Optional<List<CycleSubspan>> cycleSubspans = entitySpecification.map(super::getEntitiesFromSpecificationOptional);
                return cycleSubspans.map(list -> list.stream().sorted().map(CycleSubspan::convertToDto).toList())
                        .orElseGet(ArrayList::new);
    }

    @Override
    protected Function<CycleSubspanDto, TimeSpanDto> getTypeDtoFromDtoExtractor() {
        return CycleSubspanDto::getTimeSpanDto;
    }

    @Override
    protected PatchFromDto<CycleSubspan, CycleSubspanDto> getPatchingFunction() {
        return  ((cycleSubspan, cycleSubspanDto) -> {
            if (!cycleSubspan.getName().equals(cycleSubspanDto.getName())) {
                cycleSubspan.setName(cycleSubspanDto.getName());
            }
            TimeSpanDto timeSpanDto = cycleSubspanDto.getTimeSpanDto();
            Boolean timeSpanEquals = Optional.ofNullable(cycleSubspan.getTimeSpan()).map(TimeSpan::convertToDto).map(dto -> dto.equals(timeSpanDto)).orElse(false);
            if (timeSpanDto != null && !timeSpanEquals) {
                TimeSpan replacementTimespan = timeSpanService.getOrCreateEntity(timeSpanDto);
                cycleSubspan.setType(replacementTimespan);
            }
            return cycleSubspan;
        });
    }

    @Override
    protected BiFunction<TimeSpan, CycleSubspanDto, CycleSubspan> getCreateEntityWithTypeAndDtoFunction() {
        return (timeSpan, cycleSubspanDto) -> {
            Cycle cycle = cycleRepository.findById(cycleSubspanDto.getParentCycleId()).orElseThrow();
            return cycle.createCycleSubspan(
                    timeSpan,
                    cycleSubspanDto.getZeroIndexedCycleDay(),
                    cycleSubspanDto.getName()
            );
        };
    }

    @Override
    public void deleteEntity(Long id) {
        Optional<CycleSubspan> cycleSubspan = cycleSubspanRepository.findById(id);
        if (cycleSubspan.isEmpty()) throw new EntityNotFoundException();
        cycleSubspanRepository.delete(cycleSubspan.get());
        cycleSubspanRepository.flush();

    }

    @Override
    protected PatchFromDto<CycleSubspan, CycleSubspanDto> getPatchWithoutType() {
        return (cycleSubspan, cycleSubspanDto) -> {
            cycleSubspan.setName(cycleSubspanDto.getName());
            return cycleSubspan;
        };
    }

    public List<CycleSubspan> getCycleSubspansWithinRange(DayOfWeek day, LocalTime startTime, LocalTime endTime) {
        List<CycleSubspan> cycleSubspans =
        cycleSubspanRepository.findByTimeSpan_StartTimeDivision_InstantGreaterThanEqualAndTimeSpan_EndTimeDivision_InstantLessThanEqual(startTime, endTime);
        return cycleSubspans.stream()
                .filter(cs -> cs.getDayOfWeek().equals(day))
                .toList();
    }

    public List<CycleSubspanView> getCycleSubspanViews() {
        return cycleSubspanViewRepository.findAll();
    }
}
