package com.futuredyme.Poi.Xssf;

import com.futuredyme.Entities.Scheduling.Series.Schema.WorkSchema;
import com.futuredyme.Entities.Scheduling.Work.Type.WorkTypeAttributes.KnowledgeLevel;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class CourseSummaryXlsxWriter {

    private final Map<KnowledgeLevel, List<WorkSchema>> levelToSchemaMap;

    private final XssfRead xslxWriter;

    public CourseSummaryXlsxWriter(Map<KnowledgeLevel, List<WorkSchema>> levelToSchemaMap, XssfRead xslxWriter) {

        this.levelToSchemaMap = levelToSchemaMap;
        this.xslxWriter = xslxWriter;
    }

    public void write() {
        int sheetIndex = 1;
        List<List<WorkSchema>> sortedSchemaListList = levelToSchemaMap.entrySet().stream().sorted(Comparator.comparingInt(entry -> entry.getKey().getLevelOrdinal())).map(Map.Entry::getValue).toList();
        for (List<WorkSchema> schemaList : sortedSchemaListList) {
            schemaList.sort(Comparator.comparing(WorkSchema::getName));
                XSSFSheet sheet = xslxWriter.getSheet(sheetIndex);
            int rowIndex = 0;
            for (WorkSchema workSchema : schemaList) {
                int currentRow = rowIndex;
                XSSFRow xssfRow = Optional.ofNullable(sheet.getRow(rowIndex)).orElseGet(() -> sheet.createRow(currentRow));
                for (int i = 0; i < WorkProjectSeriesSchemaViewColumns.values().length; i++) {
                    XSSFCell cell = xssfRow.getCell(i, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cell.setCellType(CellType.STRING);
                    cell.setCellValue(WorkProjectSeriesSchemaViewColumns.COLUMN_MAPPINGS.get(i).apply(workSchema));
                }
                rowIndex++;
            }
            // Move up two sheets to leave space for Class Hierarchy
            sheetIndex++;
            sheetIndex++;
        }
//        xslxWriter.saveWorkbook();
    }
}
