package com.futuredyme.Dto.DataSummaries.Feasibility.Interfaces;

import java.util.List;

public interface NestedReportItemReportItem<T> extends BaseReportItemDto {
    List<T> children();
}
