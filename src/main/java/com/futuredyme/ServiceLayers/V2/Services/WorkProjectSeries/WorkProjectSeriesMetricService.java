package com.futuredyme.ServiceLayers.V2.Services.WorkProjectSeries;

import com.futuredyme.Dto.CycleSubspanWithJoinsListDto;
import com.futuredyme.Dto.DataSummaries.GenericTableRecord;
import com.futuredyme.Dto.Generic.WorkProjectSeriesDto;
import com.futuredyme.Entities.Interfaces.PatchFromDto;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetric;
import com.futuredyme.Entities.Metrics.WorkProjectSeriesMetricDto;
import com.futuredyme.Entities.Scheduling.Series.Project.WorkProjectSeries;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.ServiceLayers.Repositories.WorkProjectSeriesMetricRepository;
import com.futuredyme.ServiceLayers.Utils.MappingFunctions;
import com.futuredyme.ServiceLayers.V2.Services.AbstractBaseService;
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

    public GenericTableRecord<WorkProjectSeriesDto, CycleSubspanWithJoinsListDto, WorkProjectSeriesMetricDto, UUID, Long, Long, List<Long>> getWorkProjectSeriesMetricTable(UUID buildMetricId){
        List<WorkProjectSeriesMetric> metricsWithScheduleId = getMetricsWithParentMetricId(buildMetricId);
        Map<Long, WorkProjectSeriesMetric> longWorkProjectSeriesMetricMap = MappingFunctions.mapIdsToEntities(metricsWithScheduleId);
        Map<Long, WorkProjectSeriesMetricDto> longWorkProjectSeriesMetricDtoMap = MappingFunctions.replaceValuesKeepKeys(longWorkProjectSeriesMetricMap, WorkProjectSeriesMetric::convertToDto);
        Map<WorkProjectSeries, List<WorkProjectSeriesMetric>> collect = metricsWithScheduleId.stream().collect(Collectors.groupingBy(WorkProjectSeriesMetric::getWorkProjectSeries));
        List<WorkProjectSeriesDto> workProjectSeriesDtos = MappingFunctions.listToOtherList(new ArrayList<>(collect.keySet()), WorkProjectSeries::convertToDto);
        Map<CycleSubspan, List<WorkProjectSeriesMetric>> cycleSubspanListMap = new HashMap<>();
        for (WorkProjectSeriesMetric workProjectSeriesMetric : metricsWithScheduleId) {
            workProjectSeriesMetric.getCycleSubspanGroup().getCycleSubSpans().forEach(cs -> {
                cycleSubspanListMap.computeIfAbsent(cs, k -> new ArrayList<>()).add(workProjectSeriesMetric);
            });
        }
        Map<WorkProjectSeries, Map<CycleSubspan, List<WorkProjectSeriesMetric>>> preResponseMap = new HashMap<>();
        cycleSubspanListMap.forEach((cycleSubspan, list) -> {
            list.forEach(wpsm -> {
                preResponseMap.computeIfAbsent(wpsm.getWorkProjectSeries(), k -> new HashMap<>())
                        .computeIfAbsent(cycleSubspan, k -> new ArrayList<>())
                        .add(wpsm);
            });
        });
        Map<UUID, Map<CycleSubspan, List<WorkProjectSeriesMetric>>> uuidMapMap = MappingFunctions.replaceKeysKeepValues(preResponseMap, WorkProjectSeries::getId);
        Map<UUID, Map<Long, List<Long>>> responseMap = MappingFunctions.replaceValuesKeepKeys(uuidMapMap, innerMap -> {
            Map<Long, List<WorkProjectSeriesMetric>> reMappedInnerKeys = MappingFunctions.replaceKeysKeepValues(innerMap, CycleSubspan::getId);
            return MappingFunctions.replaceValuesKeepKeys(reMappedInnerKeys, list -> MappingFunctions.listToOtherList(list, WorkProjectSeriesMetric::getId));
        });
        List<CycleSubspanWithJoinsListDto> columnList = MappingFunctions.listToOtherList(new ArrayList<>(cycleSubspanListMap.keySet()), CycleSubspanWithJoinsListDto::extract);
        Map<UUID, WorkProjectSeriesDto> uuidWorkProjectSeriesDtoMap = MappingFunctions.mapIdsToEntities(workProjectSeriesDtos);
        Map<UUID, WorkProjectSeries> uuidWorkProjectSeriesMap = MappingFunctions.mapIdsToEntities(collect.keySet());
        Map<WorkProjectSeriesDto, WorkProjectSeries> workProjectSeriesDtoWorkProjectSeriesMap = MappingFunctions.joinMapsOnCommonKey(uuidWorkProjectSeriesDtoMap, uuidWorkProjectSeriesMap);
        Comparator<WorkProjectSeriesDto> wpsNetAvailabilityDtoComparator = Comparator.comparing(dto -> {
            WorkProjectSeries workProjectSeries = workProjectSeriesDtoWorkProjectSeriesMap.get(dto);
            List<WorkProjectSeriesMetric> workProjectSeriesMetrics = collect.get(workProjectSeries);
            return workProjectSeriesMetrics.stream()
                    .mapToInt(WorkProjectSeriesMetric::netAvailability)
                    .sum();
        });
        Comparator<WorkProjectSeriesDto> wpsNetNegativeCountComparator = Comparator.comparing(dto -> {
            WorkProjectSeries workProjectSeries = workProjectSeriesDtoWorkProjectSeriesMap.get(dto);
            List<WorkProjectSeriesMetric> workProjectSeriesMetrics = collect.get(workProjectSeries);
            return workProjectSeriesMetrics.stream()
                    .filter(WorkProjectSeriesMetric::netNegativeAvailability)
                    .count();
        });
        List<WorkProjectSeriesDto> workProjectSeriesDtos1 = new ArrayList<>(workProjectSeriesDtos);
        workProjectSeriesDtos1.sort(wpsNetAvailabilityDtoComparator);


        return new GenericTableRecord<>(
                workProjectSeriesDtos1,
                columnList,
                responseMap,
                longWorkProjectSeriesMetricDtoMap
        );

    }

    private List<WorkProjectSeriesMetric> getMetricsWithParentMetricId(UUID buildMetricId) {
        return workProjectSeriesMetricRepository.findByBuildMetric_Id(buildMetricId);
    }

}
