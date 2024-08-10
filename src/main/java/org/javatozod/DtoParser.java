package org.javatozod;


import jakarta.annotation.PostConstruct;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import static com.futuredyme.AcademicServer.UPDATE_ACADEMIC;

@Component
@Profile(value = {"init-judd", UPDATE_ACADEMIC})
public class DtoParser {

    public static void main(String[] args) {
        DtoParser dtoParser = new DtoParser();
        dtoParser.init();
    }

    private static final Logger dtoParserLogger = LoggerFactory.getLogger(DtoParser.class);
    public static final String Z_STRING = "z.string()";
    public static final String Z_NUMBER = "z.number()";

    private final String ZOD_PATH = System.getenv("ZOD_OUTPUT");
    private final String create_dtos = System.getenv("CREATE_DTOS");
    private Path FRONT_END_DTO_DIRECTORY ;
    public static final String IMPORT_Z_FROM_ZOD = "import { z } from 'zod';\n";
    public static final String IMPORT_FROM_ZOD_MODS = "import { %s } from '../zod-mods';\n";

    public static final String DATE_ONLY = "zDateOnly";
    public static final String TIME_ONLY = "zTimeOnly";
    public static final String SCHEMA_DECLARATION_TERMINAL = "});\n";
    public static final String SCHEMA_DECLARATION_START = "export const %s = z.object({\n";
    public static final String Z_DAY_OF_WEEK = "zDayOfWeek";
    public static final String IMPORT_SCHEMA_FROM_CURRENT_DIR = "import { %s } from './%s';\n";
    public static final String EXPORT_INFERRED_TYPE = "export type %s = z.infer<typeof %s>;";

    public static final String SUBSCRIBE_TO_NUMBER_CONTEXT = """
            
            const { currentState: %s } = useSelectiveContextListenerNumber(
             `${uniqueGraphName}-%s`,
                `${uniqueGraphName}-%s-listener`
              );
            """;

    public DtoParser() {
    }

    @PostConstruct
    public void init() {
        Boolean createDtos = Optional.ofNullable(create_dtos).map(env -> env.equals("true")).orElse(false);
        if (createDtos && ZOD_PATH != null) {
            try {
                FRONT_END_DTO_DIRECTORY = Paths.get(ZOD_PATH);
                 Files.createDirectories(FRONT_END_DTO_DIRECTORY);
                 parseDtoRecords();

            } catch (IOException e) {
                 dtoParserLogger.error("Error during Dto parsing", e);
                 throw new RuntimeException(e);
            }
        }
    }


    public void parseDtoRecords() throws IOException {
        for (Class<?> dtoClass : findAnnotationsIn("com.futuredyme.Dto")) {
            StringBuilder tsCode = new StringBuilder();
            Set<String> importStatements = new HashSet<>();
            String dtoName = dtoClass.getSimpleName();
            String schemaName = String.format("%sSchema", dtoName);
            tsCode.append(IMPORT_Z_FROM_ZOD);
            tsCode.append(String.format(SCHEMA_DECLARATION_START, schemaName));
            for (Field field : dtoClass.getDeclaredFields()) {
                try {
                    // extraImport is passed as a reference to allow the import statement to be set at the end of the loop.
                    StringBuilder extraImport = new StringBuilder();
                    StringBuilder builder = new StringBuilder();
                    builder.append(String.format("  %s: ", field.getName()));
                    String fieldType = constructFieldType(field, importStatements);
                    builder.append(fieldType);
                    builder.append(",\n");
                    tsCode.append(builder);

                    if (!tsCode.toString().contains(extraImport)) tsCode.insert(0, extraImport);
                } catch (IllegalArgumentException e) {
                    dtoParserLogger.error(
                            String.format(
                                    "Could not parse field '%s', with generic type '%s' in annotated class: '%s', with error: %s",
                                    field.getName(),
                                    field.getGenericType().getTypeName(),
                                    dtoName,
                                    e.getMessage()
                            )
                    );
                }
            }
            tsCode.append(SCHEMA_DECLARATION_TERMINAL);
            tsCode.append(String.format(EXPORT_INFERRED_TYPE, dtoName, schemaName));
            for (String importStatement : importStatements) {
                tsCode.insert(0, importStatement);
            }

            String selectiveContextListeners = checkFieldsForSelectiveContextListeners(dtoClass);
            if (!selectiveContextListeners.isEmpty()) {
                tsCode.append(selectiveContextListeners);
                tsCode.insert(0, Templates.IMPORT_SELECTIVE_LISTENERS);
                tsCode.insert(0, Templates.IMPORT_USE_REF);
            }

            writeToFile(schemaName, tsCode.toString());

        }

    }

    private void writeToFile(String schemaName, String tsCode) {
        try {
            writeFile(String.format("%s.ts", schemaName), tsCode);
        } catch (IOException e) {
            dtoParserLogger.error(String.format("Error while attempting to write output file: %s", e.getMessage()));
            throw new RuntimeException(e);
        }
    }

    private String checkFieldsForSelectiveContextListeners(Class<?> dtoClass) {
        Set<Field> annotationsIn = findAnnotationsIn(dtoClass);
        if (annotationsIn.isEmpty()) {
        return "";
        } else {
            StringBuilder stringBuilder = new StringBuilder();
            stringBuilder.append(Templates.SELECTIVE_LISTENERS_HEADER);
            StringBuilder stringBuilderNormalizer = new StringBuilder();
            StringBuilder exports = new StringBuilder();
            Set<String> numberTypes = Set.of("float", "double", "integer", "long");
            for (Field field : annotationsIn) {
                if (numberTypes.contains(field.getType().getSimpleName().toLowerCase())) {
                    String name = field.getName();
                    stringBuilder.append(String.format(Templates.SELECTIVE_LISTENER_TEMPLATE, name, name, name));
                    String normalizedVariableName = Templates.getNormalizedVariableName(name);
                    stringBuilderNormalizer.append(Templates.getNormalizedVariableFunctionCall(name, normalizedVariableName));
                    String refVariableName = Templates.getRefVariableName(name);
                    String refGenerator = Templates.getRefGenerator(refVariableName, normalizedVariableName);
                    stringBuilderNormalizer.append(refGenerator);
                    exports.append(normalizedVariableName).append(", ").append(refVariableName).append(", ");

                }
            }
            stringBuilder.append("\n").append(stringBuilderNormalizer);
            stringBuilder.append(String.format(Templates.SELECTIVE_LISTENERS_FOOTER, exports));
            return stringBuilder.toString();
        }

    }

    private String constructFieldType(Field field, Set<String> extraImport) {
        String fieldType = field.getType().getSimpleName();
        if (fieldType.equalsIgnoreCase("Map")) {
            return getMapSchemaShape(field, extraImport);
        }
        if (fieldType.equalsIgnoreCase("list")) {
            return getListSchemaShape(field, extraImport);
        }
        if (
                fieldType.toLowerCase().contains("date")
                || fieldType.toLowerCase().contains("time")
                && !(
                fieldType.equalsIgnoreCase("timespandto")
                        || fieldType.equalsIgnoreCase("timedivisiondto")
        )
        ) {
            return getDateTimeField(fieldType, extraImport);

        } else return getNonCollectionFieldType(extraImport, fieldType);
    }

    private String getNonCollectionFieldType(Set<String> extraImport, String fieldType) {
        String lowerCaseFieldType = fieldType.toLowerCase();
        switch (lowerCaseFieldType) {
            case "long", "integer", "double", "float", "string", "boolean", "int" -> {
                return (getSimpleTypeField(lowerCaseFieldType));
            }
            case "uuid" -> {
                return getUuidField();
            }
            case "dayofweek" -> {
                return getDayOfWeekField(extraImport);
            }
            default -> {
                return getSchemaField(fieldType, extraImport);
            }
        }
    }

    private String getDayOfWeekField(Set<String> extraImports) {
        extraImports.add(String.format(IMPORT_FROM_ZOD_MODS, Z_DAY_OF_WEEK));
        return String.format("%s", Z_DAY_OF_WEEK);
    }

    private String getUuidField() {
        return "z.string().uuid()";
    }

    private static String getDateTimeField(String fieldType, Set<String> extraImport) {
        switch (fieldType.toLowerCase()) {
            case "localdate" -> {
                extraImport.add(String.format(IMPORT_FROM_ZOD_MODS, DATE_ONLY));
                return DATE_ONLY;
            }
            case "localtime" -> {
                extraImport.add(String.format(IMPORT_FROM_ZOD_MODS, TIME_ONLY));
                return TIME_ONLY;
            }
            default -> {
                return "z.date()";
            }

        }
    }

    public void writeFile(String filename, String content) throws IOException {
        // Define the path where the file should be written
        // This example writes to the current working directory. Adjust the path as needed.
        Path filePath = FRONT_END_DTO_DIRECTORY.resolve(filename);

        // Write the content to the file, creating the file if it doesn't exist
        Files.writeString(filePath, content);
    }


    private String getListSchemaShape(Field field, Set<String> extraImport) {
        String schemaName = extractGenericFieldTypeName(field, extraImport);
        return String.format("z.array(%s)", schemaName);
    }

    private String getMapSchemaShape(Field field, Set<String> extraImport) {
        // Extract key and value types from the generic type
        String genericType = field.getGenericType().getTypeName();
        Matcher matcher = Pattern.compile("java.util.Map<([^,]+),\\s*([^>]+)>").matcher(genericType);
        if (!matcher.find()) {
            throw new IllegalArgumentException("Could not parse Map types");
        }

        String keyType = extractTypeNameAfterLastDot(matcher.group(1).trim());
        String valueType = extractTypeNameAfterLastDot(matcher.group(2).trim());

        // Use the existing non-collection field type method to get the Zod types
        String zodKeyType = getNonCollectionFieldType(extraImport, keyType);

        zodKeyType = replaceNumberKeyWithStringBecauseJson(zodKeyType);
        String zodValueType = getNonCollectionFieldType(extraImport, valueType);

        return String.format("z.record(%s, %s)", zodKeyType, zodValueType);
    }

    private static @NotNull String replaceNumberKeyWithStringBecauseJson(String zodKeyType) {
        // !! Replace number keys with strings, because JSON.
        if (zodKeyType.equals(Z_NUMBER)) zodKeyType = Z_STRING;
        return zodKeyType;
    }

    public String extractGenericFieldTypeName(Field field, Set<String> extraImport) {
        String genericTypeName = field.getGenericType().getTypeName();
        String fieldTypeWithinBrackets = extractTypeNameWithinAngleBrackets(genericTypeName);
        String simpleFieldTypeName = extractTypeNameAfterLastDot(fieldTypeWithinBrackets);

        if (simpleFieldTypeName.toLowerCase().contains("list")) {
            throw new IllegalArgumentException(String.format("Recursive Lists not currently supported: %s", simpleFieldTypeName));
        } else {
            return getNonCollectionFieldType(extraImport, simpleFieldTypeName);
        }
    }

    private String extractTypeNameAfterLastDot(String genericTypeName) {
        int lastDotIndex = genericTypeName.lastIndexOf(".");
        if (lastDotIndex != -1) {
            return genericTypeName.substring(lastDotIndex + 1);
        }
        throw new IllegalArgumentException(String.format("Could not find type name after last dot in: %s", genericTypeName));
    }

    private String extractTypeNameWithinAngleBrackets(String genericTypeName) {
        int firstAngleBracketIndex = genericTypeName.indexOf("<");
        int lastAngleBracketIndex = genericTypeName.lastIndexOf(">");
        if (firstAngleBracketIndex != -1 && lastAngleBracketIndex != -1) {
            return genericTypeName.substring(firstAngleBracketIndex+1, lastAngleBracketIndex);
        }
        throw new IllegalArgumentException(String.format("Could not find type name within angle brackets in: %s", genericTypeName));
    }


    private String getSchemaField(String fieldType, Set<String> extraImport) {
        String schemaName = getSchemaName(fieldType);
        extraImport.add(getSchemaImportStatement(schemaName));
        return schemaName;
    }

    private String getSchemaImportStatement(String schemaName) {
        return String.format(IMPORT_SCHEMA_FROM_CURRENT_DIR, schemaName, schemaName);
    }

    @NotNull
    private String getSchemaName(String simpleName) {
        return simpleName + "Schema";
    }


    public Set<Class<?>> findAnnotationsIn(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        return reflections.getTypesAnnotatedWith(GenerateZodSchema.class);
    }

    public Set<Field> findAnnotationsIn(Class<?> annotatedClass) {
        return Arrays.stream(annotatedClass.getDeclaredFields()).filter(f -> f.isAnnotationPresent(GenerateSelectiveContextListener.class)).collect(Collectors.toSet());
    }

    private String getSimpleTypeField(String simpleName) {
        return switch (simpleName) {
            case "string" -> Z_STRING;
            case "boolean" -> "z.boolean()";
            default -> Z_NUMBER;
        };
    }

}
