package com.futuredyme.Utils;

public class StringUtils {
    public static String toTitleCase(String input) {
        StringBuilder titleCase = new StringBuilder();
        boolean nextTitleCase = true;

        for (char c : input.toCharArray()) {
            if (Character.isSpaceChar(c) || !Character.isLetterOrDigit(c)) {
                nextTitleCase = true;
            } else if (nextTitleCase) {
                c = Character.toTitleCase(c);
                nextTitleCase = false;
            } else {
                c = Character.toLowerCase(c);
            }

            titleCase.append(c);
        }

        return titleCase.toString();
    }

    public static String toPascalCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        StringBuilder pascalCase = new StringBuilder();
        boolean nextUpperCase = true;

        for (char c : input.toCharArray()) {
            if (Character.isSpaceChar(c)) {
                nextUpperCase = true; // Prepare to capitalize the next non-space character
            } else if (nextUpperCase) {
                c = Character.toUpperCase(c);
                pascalCase.append(c);
                nextUpperCase = false;
            } else {
                c = Character.toLowerCase(c);
                pascalCase.append(c);
            }
        }

        return pascalCase.toString();
    }

}
