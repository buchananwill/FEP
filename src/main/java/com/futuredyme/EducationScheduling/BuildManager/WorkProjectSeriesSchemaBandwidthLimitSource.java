package com.futuredyme.EducationScheduling.BuildManager;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkProjectSeriesSchema;

public interface WorkProjectSeriesSchemaBandwidthLimitSource {
    int getBandwidthLimit(WorkProjectSeriesSchema workProjectSeriesSchema);
}
