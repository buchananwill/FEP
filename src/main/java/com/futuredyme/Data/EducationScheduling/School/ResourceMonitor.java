package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.HungarianAuction.Elements.ProtectedWorkers;
import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.Tessellation.Observer;

import java.util.Set;

public interface ResourceMonitor<C> {

    void yellowAlertResourceLimit(C consumer, int resourceSize);
    void redAlertResourceLimit(C consumer, WorkerGrouping<C> redAlertResource);

    Set<ProtectedWorkers<C>> getProtectedResources();

    void addObserver(Observer o);

    void removeObserver(Observer o);

    void notifyFullStack();
}
