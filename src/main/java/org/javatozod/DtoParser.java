package org.javatozod;


import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.Set;
import java.nio.file.Files;
import java.nio.file.Paths;

public class DtoParser {

    private static final Logger dtoParserLogger = LoggerFactory.getLogger(DtoParser.class);

    private static final Path outputDirectory = Paths.get("src", "ZodSchemas");
    public static final String IMPORT_Z_FROM_ZOD = "import { z } from 'zod';\n";
    public static final String IMPORT_FROM_ZOD_MODS = "import { %s } from '../zod-mods';\n";

    public static final String DATE_ONLY = "zDateOnly";
    public static final String TIME_ONLY = "zTimeOnly";
    public static final String SCHEMA_DECLARATION_TERMINAL = "});\n";
    public static final String SCHEMA_DECLARTION_START = "export const %s = z.object({\n";
    public static final String Z_DAY_OF_WEEK = "zDayOfWeek";
    public static final String IMPORT_SCHEMA_FROM_CURRENT_DIR = "import { %s } from './%s';\n";
    public static final String EXPORT_INFERRED_TYPE = "export type %s = z.infer<typeof %s>;";


    public static void main(String[] args) {
        try {
            Files.createDirectories(outputDirectory);
            parseDtoRecords();
        } catch (IOException e) {
            dtoParserLogger.error("Error during Dto parsing", e);
            throw new RuntimeException(e);
        }
    }

    public static void parseDtoRecords() throws IOException {
        // Pseudocode for generating a Zod schema from a Java DTO
        for (Class<?> dtoClass : findAnnotationsIn("com.futuredyme.ServiceLayers")) {
            StringBuilder tsCode = new StringBuilder();
            String dtoName = dtoClass.getSimpleName();
            String schemaName = String.format("%sSchema", dtoName);
            tsCode.append(IMPORT_Z_FROM_ZOD);
            tsCode.append(String.format(SCHEMA_DECLARTION_START, schemaName));
            for (Field field : dtoClass.getDeclaredFields()) {
                try {
                    // extraImport is passed as a reference to allow the import statement to be set at the end of the loop.
                    StringBuilder extraImport = new StringBuilder();
                    String lowerCaseFieldType = field.getType().getSimpleName().toLowerCase();
                    StringBuilder builder = new StringBuilder();
                    if (lowerCaseFieldType.contains("date") || lowerCaseFieldType.contains("time")) {
                        String dateTimeField = getDateTimeField(field, extraImport);
                        builder.append(dateTimeField);

                    } else switch (lowerCaseFieldType) {
                        case "long", "integer", "double", "float", "string", "boolean", "int" ->
                                builder.append(getSimpleTypeField(field));
                        case "list" -> builder.append(getListSchemaShape(field, extraImport));
                        case "uuid" -> builder.append(getUuidField(field));
                        case "dayofweek" -> builder.append(getDayOfWeekField(field, extraImport));
                        default -> {
                            String schemaField = getSchemaField(field, extraImport);
                            builder.append(schemaField);
                        }
                    }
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

            try {
                writeFile(String.format("%s.ts", schemaName), tsCode.toString());
            } catch (IOException e) {
                dtoParserLogger.error(String.format("Error while attempting to write output file: %s", e.getMessage()));
                throw new RuntimeException(e);
            }
        }

    }

    private static String getDayOfWeekField(Field field, StringBuilder extraImport) {
        String typeName = field.getType().getSimpleName();
        String fieldName = field.getName();
        extraImport.append(String.format(IMPORT_FROM_ZOD_MODS, Z_DAY_OF_WEEK));
        return String.format("%s: %s", fieldName, Z_DAY_OF_WEEK);
    }

    private static String getUuidField(Field field) {
        return String.format("%s: z.string().uuid()", field.getName());
    }

    private static String getDateTimeField(Field field, StringBuilder extraImport) {
        String fieldType = field.getType().getSimpleName().toLowerCase();
        switch (fieldType) {
            case "localdate" -> {
                extraImport.append(String.format(IMPORT_FROM_ZOD_MODS, DATE_ONLY));
                return String.format("%s: %s", field.getName(), DATE_ONLY);
            }
            case "localtime" -> {
                extraImport.append(String.format(IMPORT_FROM_ZOD_MODS, TIME_ONLY));
                return String.format("%s: %s", field.getName(), TIME_ONLY);
            }
            default -> {
                return String.format("%s: z.date()", field.getName());
            }

        }
    }

    public static void writeFile(String filename, String content) throws IOException {
        // Define the path where the file should be written
        // This example writes to the current working directory. Adjust the path as needed.
        Path filePath = outputDirectory.resolve(filename);

        // Write the content to the file, creating the file if it doesn't exist
        Files.writeString(filePath, content);
    }


    private static String getListSchemaShape(Field field, StringBuilder extraImport) {
        String typeName = field.getGenericType().getTypeName();
        String schemaName = getSchemaName(extractSimpleTypeName(typeName));
        extraImport.append(getSchemaImportStatement(schemaName));
        return String.format(" %s: z.array(%s)", field.getName(), schemaName);
    }

    public static String extractSimpleTypeName(String genericTypeName) {
        int lastDotIndex = genericTypeName.lastIndexOf(".");
        int lastAngleBracketIndex = genericTypeName.lastIndexOf(">");

        if (lastDotIndex != -1 && lastAngleBracketIndex != -1 && lastDotIndex < lastAngleBracketIndex) {
            return genericTypeName.substring(lastDotIndex + 1, lastAngleBracketIndex);
        }
        throw new IllegalArgumentException(String.format("Could not find simple type name: %s", genericTypeName));
    }

    @NotNull
    private static String sliceDtoEnding(String simpleName) {
        if (simpleName.toLowerCase().endsWith("dto"))
            simpleName = simpleName.substring(0, simpleName.length()-3);
        return simpleName;
    }

    private static String getSchemaField(Field field, StringBuilder extraImport) {
        String simpleName = field.getType().getSimpleName();
        String schemaName = getSchemaName(simpleName);
        extraImport.append(getSchemaImportStatement(schemaName));
        return String.format("%s: %s", field.getName(), schemaName);
    }

    private static String getSchemaImportStatement(String schemaName) {
        return String.format(IMPORT_SCHEMA_FROM_CURRENT_DIR, schemaName, schemaName);
    }

    @NotNull
    private static String getSchemaName(String simpleName) {
        return simpleName + "Schema";
    }


    public static Set<Class<?>> findAnnotationsIn(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        return reflections.getTypesAnnotatedWith(GenerateZodSchema.class);
    }

    public static String getSimpleTypeField(Field field) {
        String simpleName = field.getType().getSimpleName().toLowerCase();
        String zodType = simpleName.equals("string") ? "z.string()"
                : simpleName.equals("boolean") ? "z.boolean()"
                : "z.number()";
        return String.format("  %s: %s", field.getName(), zodType);
    }


}
