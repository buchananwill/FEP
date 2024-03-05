package com.futuredyme.Poi.Xssf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ShortCodeParser {

    private static final Logger logger = LoggerFactory.getLogger(ShortCodeParser.class);

    private final XssfReadWrite xssfReadWrite;

    private ShortCodeParser(XssfReadWrite shortCodeWorkbook) {
        this.xssfReadWrite = shortCodeWorkbook;
    }

    public static Optional<ShortCodeParser> getInstance(String shortcodeWorkbookFilePath) {
        XssfReadWrite shortCodeBook = null;
        try {
            shortCodeBook = XssfReadWrite.openWorkBook(shortcodeWorkbookFilePath);
            return Optional.of(new ShortCodeParser(shortCodeBook));
        } catch (IOException e) {
            logger.error("Error while opening short code parser", e);
        }
        return Optional.empty();
    }

    public Map<String, String> getShortCodeMap() {
        List<List<String>> allRowsAsStrings = xssfReadWrite.getAllRowsAsStrings(0);
        HashMap<String, String> stringStringHashMap = new HashMap<>();
        for (List<String> row : allRowsAsStrings) {
            stringStringHashMap.put(row.get(1), row.get(0));
        }
        return stringStringHashMap;
    }

}
