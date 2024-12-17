package com.futuredyme.Scheduling.Build.Boxes;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.Worker;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Dto.CycleSubspanGroupIndexDto;
import com.futuredyme.Entities.Time.CycleSubspan;
import com.futuredyme.Scheduling.Cache.TimetableQuery;
import com.futuredyme.Scheduling.Cache.TimetableQueryInterface;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorker;
import com.futuredyme.Scheduling.TaskSources.Artifacts.CycleWorkerGrouping;
import com.futuredyme.Scheduling.TaskSources.Factories.WorkProjectSeriesFactory;

import java.util.*;
import java.util.stream.Collectors;

/** Takes a duration, uses the division calculation already in place, and compiles the list of domains corresponding to this division.
 * Caches a template of this time domain size.
 * Future requests for this domain size retrieve the cached calculation and make a new domain instance from that.
 * */
public class CycleDomainFactory {
    private final Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> workerDomains = new HashSet<>();

    private final TimetableQueryInterface timetableQuery;

    public CycleDomainFactory(TimetableQueryInterface timetableQuery) {
        this.timetableQuery = timetableQuery;
    }

    public Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> createDomains() {
        if (workerDomains.isEmpty()) {
            workerDomains.addAll(createTemplates());
        }

        return new HashSet<>(workerDomains);
    }

    private Set<WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping>> createTemplates() {
        CycleSubspanGroupIndexDto[] groupsAllSizes = timetableQuery.getAllCycleSubspanGroupIndexDtos();
        List<List<CycleWorkerGrouping>> cycleWorkerGroupings = Arrays.stream(groupsAllSizes).collect(Collectors.groupingBy(CycleSubspanGroupIndexDto::zeroIndexedCycleDay)).values().stream().map(list -> list.stream().map(CycleWorkerGrouping::new).toList()).toList();


        return cycleWorkerGroupings.stream()
                .map(list -> {
                    Set<? extends Worker<WorkProjectSeriesFactory, CycleWorkerGrouping>> workers = list.stream().map(CycleWorkerGrouping::getWorkers).flatMap(Collection::stream).collect(Collectors.toSet());
                    WorkerDomain<WorkProjectSeriesFactory, CycleWorkerGrouping> workerDomain = new WorkerDomain<>(workers);
                    list.forEach(workerDomain::addSubDomain);
                    return workerDomain;
                })
                .collect(Collectors.toSet());
    }
}
