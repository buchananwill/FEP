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
            tsCode.append("export const ").append(sliceDtoEnding(dtoClass.getSimpleName())).append("Schema = z.object({\n");
            for (Field field : dtoClass.getDeclaredFields()) {
                try {
                    StringBuilder builder = new StringBuilder();
                    switch (field.getType().getSimpleName().toLowerCase()) {
                        case "long", "integer", "double", "float", "string", "boolean", "int" ->
                                builder.append(getSimpleTypeField(field));
                        case "list" -> builder.append(getListSchemaShape(field));
                        default -> builder.append(getSchemaField(field));
                    }
                    builder.append(",\n");
                    tsCode.append(builder);
                } catch (IllegalArgumentException e) {
                    dtoParserLogger.error(
                            String.format(
                                    "Could not parse field '%s', with generic type '%s' in annotated class: '%s', with error: %s",
                                    field.getName(),
                                    field.getGenericType().getTypeName(),
                                    dtoClass.getSimpleName(),
                                    e.getMessage()
                            )
                    );
                }
            }
            tsCode.append("});\n");
            try {
                writeFile(dtoClass.getSimpleName() + "Schema.ts", tsCode.toString());
            } catch (IOException e) {
                dtoParserLogger.error(String.format("Error while attempting to write output file: %s", e.getMessage()));
                throw new RuntimeException(e);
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


    private static String getListSchemaShape(Field field) {
        String typeName = field.getGenericType().getTypeName();
        String parameterTypeName = extractSimpleTypeName(typeName);
        return String.format(" %s: z.array(%sSchema)", field.getName(), sliceDtoEnding(parameterTypeName));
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
        if (simpleName.endsWith("Dto"))
            simpleName = simpleName.substring(0, simpleName.length()-3);
        return simpleName;
    }

    private static String getSchemaField(Field field) {
        String simpleName = sliceDtoEnding(field.getType().getSimpleName());
        return String.format("%s: %sSchema", field.getName(), simpleName);
    }



    public static Set<Class<?>> findAnnotationsIn(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        return reflections.getTypesAnnotatedWith(GenerateZodSchema.class);
    }

    public static String getSimpleTypeField(Field field) {
        String simpleName = field.getType().getSimpleName().toLowerCase();
        String zodType = simpleName.equals("string") ? "z.string()" : simpleName.equals("boolean") ? "z.boolean()" : "z.number()";
        return String.format("  %s: %s", field.getName(), zodType);
    }


}
