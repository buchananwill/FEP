package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Dto.WorkProjectSeriesWithSchemaLabelsDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Dto.WorkProjectSeriesMetricDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesMetricRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;


@Service
public class WorkProjectSeriesMetricService extends AbstractBaseService<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto, Long> {

    private final WorkProjectSeriesMetricRepository workProjectSeriesMetricRepository;

    public WorkProjectSeriesMetricService(WorkProjectSeriesMetricRepository workProjectSeriesMetricRepository) {
        this.workProjectSeriesMetricRepository = workProjectSeriesMetricRepository;
    }

    @Override
    protected Function<WorkProjectSeriesMetricDto, WorkProjectSeriesMetric> getEntityCreationFunction() {
        return null;
    }

    @Override
    protected PatchFromDto<WorkProjectSeriesMetric, WorkProjectSeriesMetricDto> getPatchingFunction() {
        return null;
    }

    @Override
    protected JpaRepository<WorkProjectSeriesMetric, Long> getRepository() {
        return workProjectSeriesMetricRepository;
    }

    @Override
    protected JpaSpecificationExecutor<WorkProjectSeriesMetric> getSpecificationExecutor() {
        return workProjectSeriesMetricRepository;
    }

    public List<WorkProjectSeriesMetric> getMetricsWithScheduleId(Long id) {
        return workProjectSeriesMetricRepository.findByWorkProjectSeries_Schedule_Id(id);
    }




    public List<WorkProjectSeriesMetricDto> getMetricDtosWithScheduleId(Long id) {
        return getMetricsWithScheduleId(id).stream().map(WorkProjectSeriesMetric::convertToDto).toList();
    }

    /**
     * TODO Split this method down into sections and optimize.
     * */
    public GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>> getWorkProjectSeriesMetricTable(Long buildMetricId){
        List<WorkProjectSeriesMetric> metricsWithScheduleId = getMetricsWithParentMetricId(buildMetricId);
        return createTableFromMetricList(metricsWithScheduleId);

    }

    private static @NotNull GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>> createTableFromMetricList(List<WorkProjectSeriesMetric> workProjectSeriesMetricList) {
        Map<Long, WorkProjectSeriesMetric> longWorkProjectSeriesMetricMap = MappingFunctions.mapIdsToEntities(workProjectSeriesMetricList);
        Map<Long, WorkProjectSeriesMetricDto> longWorkProjectSeriesMetricDtoMap = MappingFunctions.replaceValuesKeepKeys(longWorkProjectSeriesMetricMap, WorkProjectSeriesMetric::convertToDto);
        Map<WorkProjectSeries, List<WorkProjectSeriesMetric>> collect = workProjectSeriesMetricList.stream().collect(Collectors.groupingBy(WorkProjectSeriesMetric::getWorkProjectSeries));
        List<WorkProjectSeriesWithSchemaLabelsDto> workProjectSeriesDtos = MappingFunctions.listToOtherList(new ArrayList<>(collect.keySet()), WorkProjectSeries::convertToWorkProjectSeriesWithLabelsDto);
        Map<Long, List<WorkProjectSeriesMetric>> cycleSubspanIdToMetricListMap = new HashMap<>();
        Map<Long, CycleSubspan> idToCycleSubspanMap = new HashMap<>();
        for (WorkProjectSeriesMetric workProjectSeriesMetric : workProjectSeriesMetricList) {
            workProjectSeriesMetric.getCycleSubspanGroup().getCycleSubspansList().forEach(cs -> {
                cycleSubspanIdToMetricListMap.computeIfAbsent(cs.getId(), k -> new ArrayList<>()).add(workProjectSeriesMetric);
                idToCycleSubspanMap.putIfAbsent(cs.getId(), cs);
            });
        }
        Map<WorkProjectSeries, Map<Long, List<WorkProjectSeriesMetric>>> preResponseMap = new HashMap<>();
        cycleSubspanIdToMetricListMap.forEach((cycleSubspan, list) -> {
            list.forEach(wpsm -> {
                preResponseMap.computeIfAbsent(wpsm.getWorkProjectSeries(), k -> new HashMap<>())
                        .computeIfAbsent(cycleSubspan, k -> new ArrayList<>())
                        .add(wpsm);
            });
        });
        Map<UUID, Map<Long, List<WorkProjectSeriesMetric>>> uuidMapMap = MappingFunctions.replaceKeysKeepValues(preResponseMap, WorkProjectSeries::getId);
        Map<UUID, Map<Long, List<Long>>> responseMap = MappingFunctions.replaceValuesKeepKeys(
                uuidMapMap,
                innerMap -> MappingFunctions.replaceValuesKeepKeys(innerMap, list -> new ArrayList<>(new HashSet<>(MappingFunctions.listToOtherList(list, WorkProjectSeriesMetric::getId))))
        );
        List<CycleSubspanWithJoinsListDto> columnList = MappingFunctions.listToOtherList(new ArrayList<>(idToCycleSubspanMap.values()), CycleSubspanWithJoinsListDto::extractWithMinimalTimeSpan);
        Comparator<CycleSubspanWithJoinsListDto> csComparator = Comparator.comparing(CycleSubspanWithJoinsListDto::zeroIndexedCycleDay).thenComparing(CycleSubspanWithJoinsListDto::dayOrdinal);
        if (!columnList.isEmpty()) columnList.sort(csComparator);
        Map<UUID, WorkProjectSeriesWithSchemaLabelsDto> uuidWorkProjectSeriesDtoMap = MappingFunctions.mapIdsToEntities(workProjectSeriesDtos);
        Map<UUID, WorkProjectSeries> uuidWorkProjectSeriesMap = MappingFunctions.mapIdsToEntities(collect.keySet());
        Map<WorkProjectSeriesWithSchemaLabelsDto, WorkProjectSeries> workProjectSeriesDtoWorkProjectSeriesMap = MappingFunctions.joinMapsOnCommonKey(uuidWorkProjectSeriesDtoMap, uuidWorkProjectSeriesMap);
        Comparator<WorkProjectSeriesWithSchemaLabelsDto> wpsNetAvailabilityDtoComparator = Comparator.comparing(dto -> {
            WorkProjectSeries workProjectSeries = workProjectSeriesDtoWorkProjectSeriesMap.get(dto);
            List<WorkProjectSeriesMetric> workProjectSeriesMetrics = collect.get(workProjectSeries);
            return workProjectSeriesMetrics.stream()
                    .mapToInt(WorkProjectSeriesMetric::netAvailability)
                    .sum();
        });

        List<WorkProjectSeriesWithSchemaLabelsDto> workProjectSeriesDtos1 = new ArrayList<>(workProjectSeriesDtos);
        workProjectSeriesDtos1.sort(wpsNetAvailabilityDtoComparator);


        return new GenericTableRecord<>(
                workProjectSeriesDtos1,
                columnList,
                responseMap,
                longWorkProjectSeriesMetricDtoMap
        );
    }

    private List<WorkProjectSeriesMetric> getMetricsWithParentMetricId(Long buildMetricId) {
        return workProjectSeriesMetricRepository.findByBuildMetric_Id(buildMetricId);
    }

    public GenericTableRecord<WorkProjectSeriesWithSchemaLabelsDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>> getWorkProjectSeriesMetricTableWithWorkProjectSeriesIdList(List<UUID> workProjectSeriesIdList) {

        List<WorkProjectSeriesMetric> byWorkProjectSeriesIdIn = workProjectSeriesMetricRepository.findByWorkProjectSeries_IdIn(workProjectSeriesIdList);
        return createTableFromMetricList(byWorkProjectSeriesIdIn);
    }
}
