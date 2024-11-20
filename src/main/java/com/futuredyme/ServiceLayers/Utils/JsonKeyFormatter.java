package com.futuredyme.ServiceLayers.Utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JsonKeyFormatter {

    public static String convertKeysToCamelCase(String json) {
        // Regex to match JSON keys in quotes at key positions
        String keyPattern = "\"([^\"]+)\":";
        Pattern pattern = Pattern.compile(keyPattern);
        Matcher matcher = pattern.matcher(json);

        StringBuilder result = new StringBuilder();

        while (matcher.find()) {
            String originalKey = matcher.group(1); // Capture the key
            String camelCaseKey = toCamelCase(originalKey); // Convert to camelCase
            matcher.appendReplacement(result, "\"" + camelCaseKey + "\":");
        }
        matcher.appendTail(result);

        return result.toString();
    }

    private static String toCamelCase(String snakeCase) {
        // Replace _ followed by a character with the uppercase version of the character
        Pattern underscorePattern = Pattern.compile("_(\\w)");
        Matcher matcher = underscorePattern.matcher(snakeCase);
        StringBuilder camelCase = new StringBuilder();

        while (matcher.find()) {
            matcher.appendReplacement(camelCase, matcher.group(1).toUpperCase());
        }
        matcher.appendTail(camelCase);

        return camelCase.toString();
    }


}
