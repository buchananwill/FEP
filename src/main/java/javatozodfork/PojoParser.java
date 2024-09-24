package javatozodfork;


import cz.habarta.typescript.generator.*;
import cz.habarta.typescript.generator.parser.Model;
import org.gradle.api.DefaultTask;
import org.gradle.api.tasks.Input;
import org.gradle.api.tasks.Optional;
import org.gradle.api.tasks.OutputFile;
import org.slf4j.LoggerFactory;
import sh.ivan.zod.Configuration;
import sh.ivan.zod.JavaToZodConverter;
import sh.ivan.zod.SchemaFileWriter;
import sh.ivan.zod.schema.ObjectSchema;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;


public class PojoParser extends DefaultTask {

    private static final org.slf4j.Logger log = LoggerFactory.getLogger(PojoParser.class);

    public static void main(String[] args) {
        PojoParser dtoParser = new PojoParser();
        try {
            dtoParser.init();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }



    // Path and name of generated file
    private File outputFile = null;

    // Prefix added to generated schema names
    private String schemaNamePrefix = "";

    // Suffix added to generated schema names
    private String schemaNameSuffix = "Schema";

    // Classes to process
    private List<String> classes = Collections.emptyList();

    // Classes to process specified using glob patterns
    private List<String> classPatterns = Collections.emptyList();

    // Classes to process specified by annotations
    private List<String> classesWithAnnotations = Collections.emptyList();

    // Classes to process specified by implemented interface
    private List<String> classesImplementingInterfaces = Collections.emptyList();

    // Classes to process specified by extended superclasses
    private List<String> classesExtendingClasses = Collections.emptyList();

    // Scans specified JAX-RS Application for classes to process
    private String classesFromJaxrsApplication;

    // Scans JAX-RS resources for JSON classes to process
    private boolean classesFromAutomaticJaxrsApplication = false;

    // Allows to speed up classpath scanning by limiting scanning to specified packages
    private List<String> scanningAcceptedPackages = Collections.emptyList();

    // List of classes excluded from processing
    private List<String> excludeClasses = Collections.emptyList();

    // Excluded classes specified using glob patterns
    private List<String> excludeClassPatterns = Collections.emptyList();

    // Only include properties with these annotations
    private List<String> includePropertyAnnotations = Collections.emptyList();

    // Exclude properties with these annotations
    private List<String> excludePropertyAnnotations = Collections.emptyList();

    // Library used in JSON classes (e.g., Jackson2, Gson)
    private JsonLibrary jsonLibrary;

    // Jackson 2 global configuration
    private Jackson2Configuration jackson2Configuration;

    // Gson global configuration
    private GsonConfiguration gsonConfiguration;

    // JSON-B global configuration
    private JsonbConfiguration jsonbConfiguration;

    // Scan Spring REST application for classes to process
    private boolean scanSpringApplication = false;

    // Specifies the level of logging output (Debug, Verbose, etc.)
    private Logger.Level loggingLevel = Logger.Level.Verbose;

    // Skip processing
    private boolean skip = false;


    @OutputFile
    public File getOutputFile() {
        if (outputFile == null) {
            // Set the default output file location based on the project directory
            outputFile = new File(getProject().getBuildDir(), "java-to-zod/" + getProject().getName() + "-schemas.js");
        }
        return outputFile;
    }

    public void setOutputFile(File outputFile) {
        this.outputFile = outputFile;
    }

    @Input
    @Optional
    public String getSchemaNamePrefix() {
        return schemaNamePrefix;
    }

    public void setSchemaNamePrefix(String schemaNamePrefix) {
        this.schemaNamePrefix = schemaNamePrefix;
    }

    @Input
    @Optional
    public String getSchemaNameSuffix() {
        return schemaNameSuffix;
    }

    public void setSchemaNameSuffix(String schemaNameSuffix) {
        this.schemaNameSuffix = schemaNameSuffix;
    }

    @Input
    public List<String> getClasses() {
        return classes;
    }

    public void setClasses(List<String> classes) {
        this.classes = classes;
    }

    @Input
    @Optional
    public List<String> getClassPatterns() {
        return classPatterns;
    }

    public void setClassPatterns(List<String> classPatterns) {
        this.classPatterns = classPatterns;
    }

    @Input
    @Optional
    public List<String> getClassesWithAnnotations() {
        return classesWithAnnotations;
    }

    public void setClassesWithAnnotations(List<String> classesWithAnnotations) {
        this.classesWithAnnotations = classesWithAnnotations;
    }

    @Input
    @Optional
    public List<String> getClassesImplementingInterfaces() {
        return classesImplementingInterfaces;
    }

    public void setClassesImplementingInterfaces(List<String> classesImplementingInterfaces) {
        this.classesImplementingInterfaces = classesImplementingInterfaces;
    }

    @Input
    @Optional
    public List<String> getClassesExtendingClasses() {
        return classesExtendingClasses;
    }

    public void setClassesExtendingClasses(List<String> classesExtendingClasses) {
        this.classesExtendingClasses = classesExtendingClasses;
    }

    @Input
    @Optional
    public String getClassesFromJaxrsApplication() {
        return classesFromJaxrsApplication;
    }

    public void setClassesFromJaxrsApplication(String classesFromJaxrsApplication) {
        this.classesFromJaxrsApplication = classesFromJaxrsApplication;
    }

    @Input
    @Optional
    public boolean isClassesFromAutomaticJaxrsApplication() {
        return classesFromAutomaticJaxrsApplication;
    }

    public void setClassesFromAutomaticJaxrsApplication(boolean classesFromAutomaticJaxrsApplication) {
        this.classesFromAutomaticJaxrsApplication = classesFromAutomaticJaxrsApplication;
    }

    @Input
    @Optional
    public List<String> getScanningAcceptedPackages() {
        return scanningAcceptedPackages;
    }

    public void setScanningAcceptedPackages(List<String> scanningAcceptedPackages) {
        this.scanningAcceptedPackages = scanningAcceptedPackages;
    }

    @Input
    @Optional
    public List<String> getExcludeClasses() {
        return excludeClasses;
    }

    public void setExcludeClasses(List<String> excludeClasses) {
        this.excludeClasses = excludeClasses;
    }

    @Input
    @Optional
    public List<String> getExcludeClassPatterns() {
        return excludeClassPatterns;
    }

    public void setExcludeClassPatterns(List<String> excludeClassPatterns) {
        this.excludeClassPatterns = excludeClassPatterns;
    }

    @Input
    @Optional
    public List<String> getIncludePropertyAnnotations() {
        return includePropertyAnnotations;
    }

    public void setIncludePropertyAnnotations(List<String> includePropertyAnnotations) {
        this.includePropertyAnnotations = includePropertyAnnotations;
    }

    @Input
    @Optional
    public List<String> getExcludePropertyAnnotations() {
        return excludePropertyAnnotations;
    }

    public void setExcludePropertyAnnotations(List<String> excludePropertyAnnotations) {
        this.excludePropertyAnnotations = excludePropertyAnnotations;
    }

    @Input
    public JsonLibrary getJsonLibrary() {
        return jsonLibrary;
    }

    public void setJsonLibrary(JsonLibrary jsonLibrary) {
        this.jsonLibrary = jsonLibrary;
    }

    @Input
    @Optional
    public Jackson2Configuration getJackson2Configuration() {
        return jackson2Configuration;
    }

    public void setJackson2Configuration(Jackson2Configuration jackson2Configuration) {
        this.jackson2Configuration = jackson2Configuration;
    }

    @Input
    @Optional
    public GsonConfiguration getGsonConfiguration() {
        return gsonConfiguration;
    }

    public void setGsonConfiguration(GsonConfiguration gsonConfiguration) {
        this.gsonConfiguration = gsonConfiguration;
    }

    @Input
    @Optional
    public JsonbConfiguration getJsonbConfiguration() {
        return jsonbConfiguration;
    }

    public void setJsonbConfiguration(JsonbConfiguration jsonbConfiguration) {
        this.jsonbConfiguration = jsonbConfiguration;
    }

    @Input
    @Optional
    public boolean isScanSpringApplication() {
        return scanSpringApplication;
    }

    public void setScanSpringApplication(boolean scanSpringApplication) {
        this.scanSpringApplication = scanSpringApplication;
    }

    @Input
    @Optional
    public Logger.Level getLoggingLevel() {
        return loggingLevel;
    }

    public void setLoggingLevel(Logger.Level loggingLevel) {
        this.loggingLevel = loggingLevel;
    }

    @Input
    @Optional
    public boolean isSkip() {
        return skip;
    }

    public void setSkip(boolean skip) {
        this.skip = skip;
    }
    public static final String SUBSCRIBE_TO_NUMBER_CONTEXT = """
            
            const { currentState: %s } = useSelectiveContextListenerNumber(
             `${uniqueGraphName}-%s`,
                `${uniqueGraphName}-%s-listener`
              );
            """;

    public PojoParser() {
    }

    private Settings createSettings(URLClassLoader classLoader) {
        Settings settings = new Settings();
        settings.setExcludeFilter(excludeClasses, excludeClassPatterns);
        settings.jsonLibrary = jsonLibrary;
        settings.setJackson2Configuration(classLoader, jackson2Configuration);
        settings.gsonConfiguration = gsonConfiguration;
        settings.jsonbConfiguration = jsonbConfiguration;
        settings.scanSpringApplication = scanSpringApplication;
        settings.loadIncludePropertyAnnotations(classLoader, includePropertyAnnotations);
        settings.loadExcludePropertyAnnotations(classLoader, excludePropertyAnnotations);
        settings.classLoader = classLoader;
        settings.outputKind = TypeScriptOutputKind.global; // Unused, but required by settings validation
        settings.outputFileType = TypeScriptFileType.implementationFile;
        return settings;
    }


    public void init() throws IOException {
        TypeScriptGenerator.setLogger(new cz.habarta.typescript.generator.Logger(loggingLevel));
        TypeScriptGenerator.printVersion();
        if (skip) {
            TypeScriptGenerator.getLogger().info("Skipping plugin execution");
            return;
        }

        // class loader
        List<URL> urls = new ArrayList<>();
        try {
            // Retrieve the classpath using Gradle's compileClasspath configuration
            getProject().getConfigurations().getByName("compileClasspath").forEach(file -> {
                try {
                    urls.add(file.toURI().toURL());
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException("Failed to resolve classpath", e);
        }


        // Create a class loader using URLs from the classpath
        try (URLClassLoader classLoader = new URLClassLoader(
                urls.toArray(new URL[0]),
                Thread.currentThread().getContextClassLoader())) {

            // Get project name (equivalent to Maven's project.getArtifactId())
            String artifactId = getProject().getName();


            Settings settings = createSettings(classLoader);

            cz.habarta.typescript.generator.Input.Parameters parameters = new cz.habarta.typescript.generator.Input.Parameters();
            parameters.classNames = classes;
            parameters.classNamePatterns = classPatterns;
            parameters.classesWithAnnotations = classesWithAnnotations;
            parameters.classesImplementingInterfaces = classesImplementingInterfaces;
            parameters.classesExtendingClasses = classesExtendingClasses;
            parameters.jaxrsApplicationClassName = classesFromJaxrsApplication;
            parameters.automaticJaxrsApplication = classesFromAutomaticJaxrsApplication;
            parameters.isClassNameExcluded = settings.getExcludeFilter();
            parameters.classLoader = classLoader;
            parameters.scanningAcceptedPackages = scanningAcceptedPackages;
            parameters.debug = loggingLevel == cz.habarta.typescript.generator.Logger.Level.Debug;

            cz.habarta.typescript.generator.Input input = cz.habarta.typescript.generator.Input.from(parameters);
            TypeScriptGenerator typeScriptGenerator = new TypeScriptGenerator(settings);
            Model model = typeScriptGenerator.getModelParser().parseModel(input.getSourceTypes());
            Configuration configuration = Configuration.builder()
                    .schemaNamePrefix(schemaNamePrefix)
                    .schemaNameSuffix(schemaNameSuffix)
                    .build();
            JavaToZodConverter javaToZodConverter = new JavaToZodConverter(typeScriptGenerator.getModelParser(), configuration);
            Map<String, ObjectSchema> beanSchemas = javaToZodConverter.getBeanSchemas(model);
            SchemaFileWriter schemaFileWriter = new SchemaFileWriter(beanSchemas, outputFile);
            schemaFileWriter.write();

        } catch (IOException e) {
            log.error(e.getMessage());
        }
    }

}
