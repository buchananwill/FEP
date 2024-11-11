package com.futuredyme.Poi.Xssf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public class OptionsParser {

    private static final Logger logger = LoggerFactory.getLogger(OptionsParser.class);

    private final XssfRead optionsWorkbook;

    private final List<List<List<String>>> allSheetsWithOptionData = new ArrayList<>();
    private final AtomicInteger currentSheetIndex = new AtomicInteger(0);
    private final AtomicInteger currentRowIndex = new AtomicInteger(0);
    private final AtomicInteger currentCellIndex = new AtomicInteger(0);
    private List<Integer> cleanRowsPerSheet = new ArrayList<>();

    private boolean hasSeenFirst = false;

    private OptionsParser(XssfRead optionsWorkbook) {
        this.optionsWorkbook = optionsWorkbook;
        cleanDataInWorkBook();
    }

    public static class OptionsParserFactory {

        private final String classPath;

        public OptionsParserFactory(String classPath) {

            this.classPath = classPath;
        }

        public Optional<OptionsParser> get() {
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(classPath)){
            XssfRead xssfReadWrite = XssfRead.openWorkBook(inputStream);
            return Optional.of(new OptionsParser(xssfReadWrite));
        } catch (IOException e) {
            logger.error("Error reading option parser file", e);
        }
        return Optional.empty();

        }

    }

    public void shuffleEachSheet() {
        for (List<List<String>> sheetWithOptionData : allSheetsWithOptionData) {
            Collections.shuffle(sheetWithOptionData);
        }
    }

    private void cleanDataInWorkBook() {
        int numberOfSheets = optionsWorkbook.countSheets();
        for (int j = 0; j < numberOfSheets; j++) {
            List<List<String>> nextSheet = new ArrayList<>();
            List<List<String>> rows = optionsWorkbook.getAllRowsAsStrings(j);

            for (int k = 0; k < rows.size(); k++) {
            List<String> rowOfCell = rows.get(k);
            boolean reject = false;
                for (int l = 0; l < 6; l++) {
                    if (rowOfCell.size() <= l) reject = true;
                    if (reject) break;
                    String cellContents = rowOfCell.get(l);
                    if (cellContents == null || cellContents.isEmpty()) {
                        reject = true;
                        continue;
                    }
                    if (l < 2) {
                        if (cellContents.length() > 1) reject = true;
                    } else {
                        if (cellContents.length() > 2) reject = true;
                    }
                }
                if (!reject) {
                    nextSheet.add(rowOfCell.stream().filter(Objects::nonNull).toList());
                }
            }
            if (!nextSheet.isEmpty()) {
                allSheetsWithOptionData.add(nextSheet);
                cleanRowsPerSheet.add(nextSheet.size());
            };
        }
    }

    public boolean hasNextSheet() {
        return allSheetsWithOptionData.size() > currentSheetIndex.get() + 1;
    }

    public boolean hasNextRow() {
        List<List<String>> currentWorkSheet = getCurrentSheet();
        return currentWorkSheet.size() > currentRowIndex.get() + 1;
    }

    public int getNumRowsInSheet(int sheet) {
        return cleanRowsPerSheet.get(sheet);
    }


    public boolean hasNextCell() {
        if (hasSeenFirst) {
        List<String> currentRow = getCurrentRow();
        return currentRow.size() > currentCellIndex.get() + 1;
        } else {
            return !allSheetsWithOptionData.isEmpty() && !getCurrentRow().isEmpty() && !getCurrentCell().isEmpty();
        }
    }
    public boolean hasNextCellWithWrapping() {
        if (hasSeenFirst) {
            return hasNextCell() || hasNextRow() || hasNextSheet();
        } else {
            return  !allSheetsWithOptionData.isEmpty() && !getCurrentRow().isEmpty() && !getCurrentCell().isEmpty();
        }
    }

    public String getCurrentCell() {
        return getCurrentRow().get(currentCellIndex.get());
    }

    public List<List<String>> getNextSheet() {
        int i = currentSheetIndex.incrementAndGet();
        currentRowIndex.set(0);
        currentCellIndex.set(0);
        return getCurrentSheet();
    }

    public List<String> getNextRow() {
        int i = currentRowIndex.incrementAndGet();
        currentCellIndex.set(0);
        return getCurrentRow();
    }

    public String getNextCell() {
        if (hasSeenFirst) {
        currentCellIndex.incrementAndGet();
        return getCurrentCell();
        } else {
            hasSeenFirst = true;
            return getCurrentCell();
        }
    }

    public String getNextCellWithWrapping() {
        if (hasNextCell()) return getNextCell();
        if (hasNextRow()) {
            getNextRow();
            return getCurrentCell();
        }
        if (hasNextSheet()) {
            getNextSheet();
            return getCurrentCell();
        }
        throw new NoSuchElementException("No further elements to return");
    }

    public List<String> getCurrentRow() {
        return getCurrentSheet().get(currentRowIndex.get());
    }

    public List<List<String>> getCurrentSheet() {
        return allSheetsWithOptionData.get(currentSheetIndex.get());
    }

}
