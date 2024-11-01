package com.futuredyme.Poi.Xssf;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jetbrains.annotations.NotNull;


import java.io.*;
import java.util.ArrayList;
import java.util.List;

public final class XssfRead {

    private final XSSFWorkbook workbook;

    private XssfRead(XSSFWorkbook workbook) {
        this.workbook = workbook;
    }


    public static XssfRead openWorkBook(InputStream stream) throws IOException {


            XSSFWorkbook xssfWorkbook = new XSSFWorkbook(stream);
            xssfWorkbook.setMissingCellPolicy(Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            return new XssfRead(xssfWorkbook);

    }

    public List<List<String>> getAllRowsAsStrings(Integer sheetIndex) {

        XSSFSheet sheetAt = workbook.getSheetAt(sheetIndex);
        int lastRowNum = sheetAt.getLastRowNum();
        List<List<String>> responseList = new ArrayList<>();
        for (int i = 0; i < lastRowNum+1; i++) {

            XSSFRow row = sheetAt.getRow(i);
            responseList.add(getStrings(row));
        }
        return responseList;
    }

    public List<String> getRowAsStrings(Integer sheet, Integer row) {
        XSSFRow rowRequested = workbook.getSheetAt(sheet)
                .getRow(row);
        return getStrings(rowRequested);
    }

    @NotNull
    private List<String> getStrings(XSSFRow rowRequested) {
        short lastCellNum = rowRequested.getLastCellNum();
        List<String> stringList = new ArrayList<>();
        for (int i = 0; i < lastCellNum+1; i++) {

            String s = readCellAsStringSafely(rowRequested.getCell(i));
            stringList.add(s);
        }
        return stringList;
    }

    private String readCellAsStringSafely(XSSFCell cell) {
        CellType cellType = cell.getCellType();

        if (cellType.equals(CellType.STRING)) {
            return cell.getStringCellValue();
        } else {
            return cell.getRawValue();
        }
    }

    public XSSFSheet getSheet(int sheetIndex) {
        while (workbook.getNumberOfSheets() <= sheetIndex) {
            workbook.createSheet();
        }
        return workbook.getSheetAt(sheetIndex);
    }

    public int countSheets() {
        return workbook.getNumberOfSheets();
    }
}
