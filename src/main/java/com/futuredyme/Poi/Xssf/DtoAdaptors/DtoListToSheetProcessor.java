package com.futuredyme.Poi.Xssf.DtoAdaptors;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;

import java.util.List;

public class DtoListToSheetProcessor<T> {

    private final List<CellMapping<T, ?>> cellMappingList;

    public DtoListToSheetProcessor(RowAdaptor<T> rowAdaptor) {
        this.cellMappingList = rowAdaptor.getCellAdaptorList();
    }

    public Sheet createSheet(List<T> rowList, Workbook workbook) {
        Sheet sheet = workbook.createSheet();
        for (int i = 0; i < rowList.size(); i++) {
            Row row = sheet.createRow(i);
            this.mapToRow(rowList.get(i), row);
        }
        return sheet;
    }

    private void mapToRow(T t, Row row) {
        for (int i = 0; i < cellMappingList.size(); i++) {
            CellMapping<T, ?> cellMapping = cellMappingList.get(i);
            cellMapping.addToRow(t, i, row);
        }
    }


}
