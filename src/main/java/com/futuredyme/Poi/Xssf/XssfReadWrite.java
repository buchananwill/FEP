package com.futuredyme.Poi.Xssf;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFCell;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.jetbrains.annotations.NotNull;


import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public final class XssfReadWrite {

    private final XSSFWorkbook workbook;

    private final String filePath;

    private XssfReadWrite(XSSFWorkbook workbook, String filePath) {
        this.workbook = workbook;
        this.filePath = filePath;
    }

    public static void main(String[] args) {
        String testPath = "D:\\Coding\\FEP\\Other Resources\\Book1.xlsx";
        XssfReadWrite parser = null;
        try {
            parser = XssfReadWrite.openWorkBook(testPath);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        parser.getAllRowsAsStrings(0)
                .forEach(list -> {
                    StringBuilder stringBuilder = new StringBuilder();
                    list.forEach(stringBuilder::append);
                    System.out.println(stringBuilder);
                });
    }

    public static XssfReadWrite openWorkBook(String filePath) throws IOException {
        try (FileInputStream fis = new FileInputStream(filePath)) {

            XSSFWorkbook xssfWorkbook = new XSSFWorkbook(fis);
            xssfWorkbook.setMissingCellPolicy(Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
            return new XssfReadWrite(xssfWorkbook, filePath);
        }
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

    public void saveWorkbook() {
        try (FileOutputStream fis = new FileOutputStream(filePath)) {

            workbook.write(fis);

        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public int countSheets() {
        return workbook.getNumberOfSheets();
    }
}
