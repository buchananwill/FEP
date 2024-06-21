package com.futuredyme.Algorithms.HungarianAuction.TaskElements;

import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerDomain;
import com.futuredyme.Algorithms.HungarianAuction.WorkerElements.WorkerGrouping;
import com.futuredyme.Algorithms.Tessellation.ResourceMonitor;
import com.futuredyme.EducationScheduling.Boxes.NoOverlapDomainBox;

import java.util.Set;

public interface DomainConstrainedTaskSource<T extends TaskSource<T,W>, W extends WorkerGrouping<T, W>> extends TaskSource<T,W> {

    Set<WorkerDomain<T,W>> getDomainsWithAvailability();

    Set<WorkerDomain<T, W>> getDomains(WorkerGrouping<T,W> workerGrouping);

    boolean isDomainConstrained();

    void setBoxToConstrainCycle(NoOverlapDomainBox boxToConstrainCycle);

    void setResourceMonitor(ResourceMonitor resourceMonitor);
}
