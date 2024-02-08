package com.futuredyme.JavaToZod;

import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;


import static org.antlr.v4.runtime.misc.Utils.writeFile;

public class DtoParser {

    private static final Logger dtoParserLogger = LoggerFactory.getLogger(DtoParser.class);

    public static void parseDtoRecords() throws IOException {
        // Pseudocode for generating a Zod schema from a Java DTO
        for (Class<?> dtoClass : findClassesWithAnnotation(GenerateZodSchema.class)) {
            StringBuilder tsCode = new StringBuilder();
            tsCode.append("const ").append(dtoClass.getSimpleName()).append("Schema = z.object({\n");
            for (Field field : dtoClass.getDeclaredFields()) {
                try {
                    StringBuilder builder = new StringBuilder();
                    switch (field.getType().getSimpleName()) {
                        case "Long", "Integer", "Double", "Float", "String", "Boolean" ->
                                builder.append(getSimpleTypeField(field));
                        case "List" -> builder.append(getListSchemaShape(field));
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
            writeFile(dtoClass.getSimpleName() + "Schema.ts", tsCode.toString());
        }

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
        return String.format("%sSchema", simpleName);
    }



    public static List<Class<?>> findClassesWithAnnotation(Class<? extends Annotation> annotation) {
        return new ArrayList<>();
    }

    public static String getSimpleTypeField(Field field) {
        String simpleName = field.getType().getSimpleName();
        String zodType = simpleName.equals("String") ? "z.string()" : simpleName.equals("Boolean") ? "z.boolean()" : "z.number()";
        return String.format("  %s: %s", field.getName(), zodType);
    }


}
