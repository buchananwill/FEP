package com.futuredyme.Sandbox.JuddGenerators;

import com.futuredyme.Data.Generic.Scheduling.Series.Schema.WorkProjectSeriesSchema;
import com.futuredyme.Data.Generic.Services.ProductTypeAttributes.KnowledgeLevel;
import com.futuredyme.Poi.Xssf.XssfReadWrite;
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

    private final Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> levelToSchemaMap;

    private final XssfReadWrite xslxWriter;

    public CourseSummaryXlsxWriter(Map<KnowledgeLevel, List<WorkProjectSeriesSchema>> levelToSchemaMap, XssfReadWrite xslxWriter) {

        this.levelToSchemaMap = levelToSchemaMap;
        this.xslxWriter = xslxWriter;
    }

    public void write() {
        int sheetIndex = 1;
        List<List<WorkProjectSeriesSchema>> sortedSchemaListList = levelToSchemaMap.entrySet().stream().sorted(Comparator.comparingInt(entry -> entry.getKey().getLevelOrdinal())).map(Map.Entry::getValue).toList();
        for (List<WorkProjectSeriesSchema> schemaList : sortedSchemaListList) {
            schemaList.sort(Comparator.comparing(WorkProjectSeriesSchema::getName));
                XSSFSheet sheet = xslxWriter.getSheet(sheetIndex);
            int rowIndex = 0;
            for (WorkProjectSeriesSchema workProjectSeriesSchema : schemaList) {
                int currentRow = rowIndex;
                XSSFRow xssfRow = Optional.ofNullable(sheet.getRow(rowIndex)).orElseGet(() -> sheet.createRow(currentRow));
                XSSFCell cell = xssfRow.getCell(0, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
                cell.setCellType(CellType.STRING);
                cell.setCellValue(workProjectSeriesSchema.getName());
                rowIndex++;
            }
            sheetIndex++;
            sheetIndex++;
        }
        xslxWriter.saveWorkbook();
    }
}
