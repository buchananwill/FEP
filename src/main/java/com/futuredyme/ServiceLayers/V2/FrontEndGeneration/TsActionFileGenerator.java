package com.futuredyme.ServiceLayers.V2.FrontEndGeneration;

import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudBatchController;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForCollections;
import com.futuredyme.ServiceLayers.V2.Controllers.AbstractCrudControllerForIntersections;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.Set;

public class TsActionFileGenerator {

    private static final String output_dest = System.getenv("ACTION_DEST_FOLDER");

    private static final String BASE_PACKAGE = "com.futuredyme.ServiceLayers.V2";

    public static final String JAVA_UTIL_UUID = "java.util.UUID";

    private static final Set<String> batchControllerDerivatives = Set.of(
            AbstractCrudBatchController.class.getTypeName(),
            AbstractCrudControllerForCollections.class.getTypeName(),
            AbstractCrudControllerForIntersections.class.getTypeName()
    );

    public static void generateTsFiles(Collection<Class<?>> classes) {
        for (Class<?> clazz : classes) {
            String classNameWithoutParameters = getClassNameWithoutParameters(clazz);

            if (!batchControllerDerivatives.contains(classNameWithoutParameters)) continue;


            String entityName = "";
            String dtoName = "";
            String idType = "number"; // Defaulting to number, we'll adjust this as needed
            String fullPath = "";

            // Access @RequestMapping annotation for the full path
            if (clazz.isAnnotationPresent(RequestMapping.class)) {
                fullPath = getFullPath(clazz);


                // Access superclass type parameters to determine entity and ID types
                Type genericSuperclass = clazz.getGenericSuperclass();
                if (genericSuperclass instanceof ParameterizedType) {
                    Type[] actualTypeArguments = ((ParameterizedType) genericSuperclass).getActualTypeArguments();
                    if (actualTypeArguments.length >= 3) {
                        entityName = getStringOfType(actualTypeArguments[0]); // Extract entity name
                        dtoName = getStringOfType(actualTypeArguments[1]); // Extract dto name
                        if (classNameWithoutParameters.equals(AbstractCrudControllerForIntersections.class.getTypeName())) {
                            idType = "number";
                        } else {idType = getIdType(actualTypeArguments[2]);} // extract ID type.
                    }
                }

                // Ensure the destination directory ends with a file separator if not already
                String outputPath = (output_dest != null ? (output_dest.endsWith("\\") ? output_dest : output_dest + "\\") : "");
                String fileName = outputPath + entityName + ".ts";

                // Ensure the directory exists
                File outputFile = new File(fileName);
                File outputDir = outputFile.getParentFile(); // Get the directory part of the path

                if (outputDir != null && !outputDir.exists()) {
                    outputDir.mkdirs(); // This will create the directory path if it doesn't exist
                }


                String content = String.format(
                        ActionTemplate.COLLECTIONS,
                        dtoName, idType, fullPath
                );

                try (FileWriter writer = new FileWriter(fileName)) {
                    writer.write(content);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @NotNull
    private static String getClassNameWithoutParameters(Class<?> clazz) {
        Type genericSuperclass = clazz.getGenericSuperclass();
        String stringGenericSuperclassName = genericSuperclass.toString();

        int indexOfAngleBracket = stringGenericSuperclassName.indexOf("<");
        return indexOfAngleBracket > 0 ? stringGenericSuperclassName.substring(0, indexOfAngleBracket) : "";
    }

    @NotNull
    private static String getIdType(Type idTypeArgument) {
        return idTypeArgument.getTypeName().equals(JAVA_UTIL_UUID) ? "string" : "number";
    }

    private static String getFullPath(Class<?> clazz) {
        String fullPath;
        RequestMapping mapping = clazz.getAnnotation(RequestMapping.class);
        // Assuming single path for simplicity, adjust if your situation requires
        fullPath = mapping.value().length > 0 ? mapping.value()[0] : "";
        return fullPath;
    }

    @NotNull
    private static String getStringOfType(Type dtoType) {
        return dtoType.getTypeName().replaceAll(".*\\.", "");
    }

    private static Set<Class<?>> findAnnotationsIn(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        return reflections.getTypesAnnotatedWith(RequestMapping.class);
    }

    public static void main(String[] args) {
        Set<Class<?>> annotations = findAnnotationsIn(BASE_PACKAGE);
        generateTsFiles(annotations); // Replace MyEntityClass with actual classes
    }
}
