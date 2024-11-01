package com.futuredyme.Poi.Xssf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ShortCodeParser {

    private static final Logger logger = LoggerFactory.getLogger(ShortCodeParser.class);

    private final XssfRead xssfReadWrite;

    private ShortCodeParser(XssfRead shortCodeWorkbook) {
        this.xssfReadWrite = shortCodeWorkbook;
    }

    public Map<String, String> getShortCodeMap() {
        List<List<String>> allRowsAsStrings = xssfReadWrite.getAllRowsAsStrings(0);
        HashMap<String, String> stringStringHashMap = new HashMap<>();
        for (List<String> row : allRowsAsStrings) {
            stringStringHashMap.put(row.get(1), row.get(0));
        }
        return stringStringHashMap;
    }

    public static class Factory {

        private final String classPath;

        public Factory (String classPath) {

            this.classPath = classPath;
        };

    public Optional<ShortCodeParser> get() {
        XssfRead shortCodeBook = null;
        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(classPath)){
            shortCodeBook = XssfRead.openWorkBook(inputStream);
            return Optional.of(new ShortCodeParser(shortCodeBook));
        } catch (IOException e) {
            logger.error("Error while opening short code parser", e);
        }
        return Optional.empty();
    }
    }

}
