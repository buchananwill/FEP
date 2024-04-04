package com.futuredyme.ServiceLayers.Dto.Bespoke;

import java.util.ArrayList;
import java.util.List;


public class ScheduleInstance {
    List<String> headerLabels = new ArrayList<>();
    List<List<ScheduleCellDTO>> tableRows = new ArrayList<>();

    public ScheduleInstance() {
    }

    public List<String> getHeaderLabels() {
        return headerLabels;
    }

    public void setHeaderLabels(List<String> headerLabels) {
        this.headerLabels = headerLabels;
    }

    public List<List<ScheduleCellDTO>> getTableRows() {
        return tableRows;
    }

    public void setTableRows(List<List<ScheduleCellDTO>> tableRows) {
        this.tableRows = tableRows;
    }
}
