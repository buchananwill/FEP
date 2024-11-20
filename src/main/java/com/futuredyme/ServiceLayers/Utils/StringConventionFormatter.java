package com.futuredyme.ServiceLayers.Utils;

import org.jetbrains.annotations.NotNull;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringConventionFormatter {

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

    public static String toCamelCase(String snakeCase) {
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

    public static String toKebabCase(String input) {
        if (input == null || input.isEmpty()) {
            return input;
        }

        // Convert PascalCase or camelCase to kebab-case
        String kebabCase = input.replaceAll("([a-z])([A-Z])", "$1-$2") // Insert '-' between lowercase and uppercase
                .replaceAll("([A-Z])([A-Z][a-z])", "$1-$2") // Handle consecutive uppercase letters
                .toLowerCase(); // Convert all to lowercase

        // Convert snake_case to kebab-case
        kebabCase = kebabCase.replace("_", "-");

        return kebabCase;
    }

    public static void main(String[] args) {
        System.out.println(toKebabCase("PascalCase"));   // pascal-case
        System.out.println(toKebabCase("camelCase"));    // camel-case
        System.out.println(toKebabCase("snake_case"));   // snake-case
        System.out.println(toKebabCase("XMLHttpRequest"));// xml-http-request
    }


    public static @NotNull String kebabToUpperSnakeCase(String name) {
        return name.replace("-", "_").toUpperCase();
    }
}
