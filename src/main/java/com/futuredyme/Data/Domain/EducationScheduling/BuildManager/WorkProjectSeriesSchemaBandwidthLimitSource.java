package com.futuredyme.Data.Domain.EducationScheduling.BuildManager;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;

public interface WorkProjectSeriesSchemaBandwidthLimitSource {
    int getBandwidthLimit(WorkProjectSeriesSchema workProjectSeriesSchema);
}
