package com.futuredyme.Data.EducationScheduling.School;

import com.futuredyme.Data.HungarianAuction.Elements.WorkerGrouping;
import com.futuredyme.Data.Tessellation.AlertLevel;
import com.futuredyme.Data.Tessellation.Observer;

import java.util.Map;

public interface ResourceMonitor {

    void addObserver(Observer o);

    void removeObserver(Observer o);

    void notifyFullStack();
}
