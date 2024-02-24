package com.futuredyme.ServiceLayers.AcademicScheduling.Dto;

import org.javatozod.GenerateZodSchema;

import java.util.ArrayList;
import java.util.List;


public class ScheduleInstance {
    List<String> headerLabels = new ArrayList<>();
    List<List<ScheduleCell>> tableRows = new ArrayList<>();

    public ScheduleInstance() {
    }

    public List<String> getHeaderLabels() {
        return headerLabels;
    }

    public void setHeaderLabels(List<String> headerLabels) {
        this.headerLabels = headerLabels;
    }

    public List<List<ScheduleCell>> getTableRows() {
        return tableRows;
    }

    public void setTableRows(List<List<ScheduleCell>> tableRows) {
        this.tableRows = tableRows;
    }
}
