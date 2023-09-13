package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.Tessellation.AlertLevel;
import com.futuredyme.Data.Tessellation.Observer;

import java.util.Map;

public interface ResourceMonitor<C> {

    void yellowAlertResourceLimit(AlertLevel<C> alertLevel);
    void redAlertResourceLimit(C consumer, WorkerGrouping<C> redAlertResource);

    Map<C, AlertLevel<C>> getAlertLevels();

    void addObserver(Observer o);

    void removeObserver(Observer o);

    void notifyFullStack();
}
