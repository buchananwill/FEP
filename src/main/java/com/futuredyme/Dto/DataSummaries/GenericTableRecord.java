package com.futuredyme.Dto.DataSummaries;

import java.util.List;
import java.util.Map;

public record GenericTableRecord<Row, Column, CellContent, RowId, ColumnId, CellId, CellReference> (
        List<Column> columnList,
        List<Row> rowList,
        Map<RowId, Map<ColumnId, CellReference>> rowColumnCellReferenceMap,
        Map<CellId, CellContent> cellIdCellContentMap
){
}
