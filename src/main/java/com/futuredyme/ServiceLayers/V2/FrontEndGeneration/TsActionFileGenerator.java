package com.futuredyme.ServiceLayers.V2.FrontEndGeneration;

import com.futuredyme.ServiceLayers.V2.Controllers.*;
import org.jetbrains.annotations.NotNull;
import org.reflections.Reflections;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.*;

public class TsActionFileGenerator {

    public static final String JAVA_UTIL_UUID = "java.util.UUID";
    private static final Map<String, List<Set<String>>> entityNameToStringSetMap = new HashMap<>();
    private static final String output_dest = System.getenv("ACTION_DEST_FOLDER");
    private static final String BASE_PACKAGE = "com.futuredyme.ServiceLayers.V2";
    private static final Set<String> batchControllerDerivatives = Set.of(
            AbstractCrudBatchController.class.getTypeName(),
            AbstractCrudBatchWithTypeController.class.getTypeName(),
            AbstractCrudControllerForCollections.class.getTypeName(),
            AbstractCrudControllerForBiIntersections.class.getTypeName(),
            AbstractCrudControllerForTriIntersections.class.getTypeName()
    );
    private static final Set<String> typeControllerDerivatives = Set.of(
            AbstractCrudBatchWithTypeController.class.getTypeName(),
            AbstractCrudControllerWithType.class.getTypeName()
    );

    public static void main(String[] args) {
        Set<Class<?>> annotations = findAnnotationsIn(BASE_PACKAGE);
        generateTsFileContent(annotations); // Replace MyEntityClass with actual classes
        writeFiles();
    }

    private static Set<Class<?>> findAnnotationsIn(String basePackage) {
        Reflections reflections = new Reflections(basePackage);
        return reflections.getTypesAnnotatedWith(RequestMapping.class);
    }

    public static void generateTsFileContent(Collection<Class<?>> classes) {


        for (Class<?> clazz : classes) {
            String classNameWithoutParameters = getClassNameWithoutParameters(clazz);
            boolean batch = batchControllerDerivatives.contains(classNameWithoutParameters);
            boolean collection = classNameWithoutParameters.equals(AbstractCrudControllerForCollections.class.getTypeName());
            boolean intersection = classNameWithoutParameters.equals(AbstractCrudControllerForBiIntersections.class.getTypeName());
            boolean triIntersection = classNameWithoutParameters.equals(AbstractCrudControllerForTriIntersections.class.getTypeName());
            boolean graphs = classNameWithoutParameters.equals(AbstractCrudControllerForGraphs.class.getTypeName());
            boolean withType = typeControllerDerivatives.contains(classNameWithoutParameters);

            if (!(batch || collection || intersection || graphs
                    || withType || triIntersection
            )) continue;


            String entityName = "";
            String dtoName = "";
            String idType = "number"; // Defaulting to number, we'll adjust this as needed
            String fullPath = "";
            String typeForEntity = "";
            String typeForT = "";
            String typeForU = "";
            String dtoForType = "";
            String typeForV = "";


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
                        if (intersection || graphs) {
                            idType = "number";
                        } else {
                            idType = getIdType(actualTypeArguments[2]);
                        } // extract ID type.
                    }
                    if (withType) {
                        typeForEntity = getStringOfType(actualTypeArguments[3]);
                        dtoForType = getStringOfType(actualTypeArguments[4]);
                    }
                    if (intersection || triIntersection) {
                        typeForT = getIdType(actualTypeArguments[3]);
                        typeForU = getIdType(actualTypeArguments[5]);
                    }
                    if (triIntersection) {
                        typeForV = getIdType(actualTypeArguments[7]);
                    }
                }

                cacheComposedFunctionCall(
                        entityName,
                        batch,
                        graphs,
                        withType,
                        dtoName,
                        idType,
                        fullPath,
                        typeForT,
                        typeForU,
                        intersection,
                        typeForV,
                        triIntersection
                );
                if (withType)
                    cacheComposedFunctionCall(typeForEntity, batch, false, false, dtoForType, "number", fullPath+"/types", typeForT, typeForU, false, typeForV, triIntersection);

            }
        }
    }

    private static void writeFiles() {
        for (String entityName : entityNameToStringSetMap.keySet()) {
            List<Set<String>> sets = entityNameToStringSetMap.get(entityName);
            String fileName = getFileName(entityName);
            writeFile(sets.get(0), sets.get(1), fileName);
        }
    }

    @NotNull
    private static String getClassNameWithoutParameters(Class<?> clazz) {
        Type genericSuperclass = clazz.getGenericSuperclass();
        String stringGenericSuperclassName = genericSuperclass.toString();

        int indexOfAngleBracket = stringGenericSuperclassName.indexOf("<");
        return indexOfAngleBracket > 0 ? stringGenericSuperclassName.substring(0, indexOfAngleBracket) : "";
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

    @NotNull
    private static String getIdType(Type idTypeArgument) {
        return idTypeArgument.getTypeName().equals(JAVA_UTIL_UUID) ? "string" : "number";
    }

    private static void cacheComposedFunctionCall(String entityName, boolean batch, boolean graphs, boolean withType, String dtoName, String idType, String fullPath, String typeForT, String typeForU, boolean intersection, String typeForV, boolean triIntersection) {
        Set<String> fileContentBody;
        Set<String> fileContentHeader;

        List<Set<String>> stringSetList = entityNameToStringSetMap.computeIfAbsent(entityName, k -> new ArrayList<>());

        if (stringSetList.isEmpty()) {
            fileContentHeader = new LinkedHashSet<>();
            fileContentHeader.add(String.format(ActionTemplates.HEADER, dtoName));
            stringSetList.add(fileContentHeader);

            fileContentBody = new LinkedHashSet<>();
            stringSetList.add(fileContentBody);
        } else {
            fileContentHeader = stringSetList.get(0);
            fileContentBody = stringSetList.get(1);
        }


        if (batch) {
            fileContentHeader.add(ActionTemplates.BASE_IMPORT);
            fileContentBody.add(
                    String.format(
                            ActionTemplates.BASE,
                            dtoName, idType, fullPath)
            );
        }
        if (graphs) {
            fileContentHeader.add(ActionTemplates.GRAPHS_IMPORT);
            fileContentBody.add(
                    String.format(
                            ActionTemplates.GRAPHS,
                            dtoName,
                            fullPath
                    )
            );
        }
        if (withType) {
            fileContentHeader.add(ActionTemplates.WITH_TYPE_IMPORT);
            fileContentBody.add(
                    String.format(
                            ActionTemplates.WITH_TYPE,
                            dtoName,
                            fullPath
                    )
            );
        }
        if (intersection) {
            fileContentHeader.add(ActionTemplates.INTERSECTION_IMPORT);
            fileContentBody.add(
                    String.format(
                            ActionTemplates.INTERSECTION,
                            dtoName,
                            fullPath,
                            idType,
                            typeForT,
                            typeForU
                    )
            );
        }
        if (triIntersection) {
            fileContentHeader.add(ActionTemplates.TRI_INTERSECTION_IMPORT);
            fileContentBody.add(
                    String.format(
                            ActionTemplates.TRI_INTERSECTION,
                            dtoName,
                            fullPath,
                            idType,
                            typeForT,
                            typeForU,
                            typeForV
                    )
            );
        }
    }

    @NotNull
    private static String getFileName(String entityName) {
        // Ensure the destination directory ends with a file separator if not already
        String outputPath = (output_dest != null ? (output_dest.endsWith("\\") ? output_dest : output_dest + "\\") : "");
        String fileName = outputPath + entityName + ".ts";

        // Ensure the directory exists
        File outputFile = new File(fileName);
        File outputDir = outputFile.getParentFile(); // Get the directory part of the path

        if (outputDir != null && !outputDir.exists()) {
            outputDir.mkdirs(); // This will create the directory path if it doesn't exist
        }
        return fileName;
    }

    private static void writeFile(Set<String> fileContentHeader, Set<String> fileContentBody, String fileName) {
        StringBuilder contentBuilder = new StringBuilder();
        for (String s : fileContentHeader) {
            contentBuilder.append(s);
        }
        for (String s : fileContentBody) {
            contentBuilder.append(s);
        }

        String content = contentBuilder.toString();

        try (FileWriter writer = new FileWriter(fileName)) {
            writer.write(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
