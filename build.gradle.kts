import cz.habarta.typescript.generator.*




plugins {
    id("org.springframework.boot") version "3.3.3"
    id("java")
    id("org.hibernate.orm") version "6.6.0.Final"
    id("org.springdoc.openapi-gradle-plugin") version "1.8.0"
    id("cz.habarta.typescript-generator") version "3.2.1263"
    id("java-to-zod-gradle-plugin") version "0.8.8-SNAPSHOT"
    id("org.flywaydb.flyway") version "10.0.0"
}

apply(plugin = "io.spring.dependency-management")

group = "com.futuredyme"
version = "1.0-SNAPSHOT"

repositories {
    mavenLocal()
    mavenCentral()
}



dependencies {

//    ORM
    implementation(platform("org.hibernate.orm:hibernate-platform:6.6.0.Final"))
    implementation("org.hibernate.orm:hibernate-jcache")
    implementation("org.hibernate.orm:hibernate-core")
    implementation("org.hibernate.orm:hibernate-envers")
    implementation("org.hibernate.orm:hibernate-jpamodelgen")
    implementation("org.hibernate.orm:hibernate-hikaricp")
    implementation("org.hibernate.validator:hibernate-validator:8.0.1.Final")
    implementation("org.flywaydb:flyway-core:10.17.0")
    implementation("jakarta.transaction:jakarta.transaction-api")
    implementation("org.flywaydb:flyway-database-postgresql:10.17.0")
    implementation("org.postgresql:postgresql:42.7.3")
    implementation("com.cosium.spring.data:spring-data-jpa-entity-graph:3.2.2")
    implementation("org.mapstruct:mapstruct:1.6.2")
    testAnnotationProcessor("org.mapstruct:mapstruct-processor:1.6.2")

//    Utils
    implementation("org.apache.poi:poi:5.3.0")
    implementation("org.apache.poi:poi-ooxml:5.3.0")
    implementation("org.apache.logging.log4j:log4j-core:3.0.0-alpha1")
    implementation("org.realityforge.org.jetbrains.annotations:org.jetbrains.annotations:1.7.0")
    implementation("org.jetbrains:annotations:24.1.0")
    implementation("org.reflections:reflections:0.10.2")
    implementation("org.jgrapht:jgrapht-core:1.5.2")
    implementation("com.google.ortools:ortools-java:9.10.4067")
    implementation("org.projectlombok:lombok:1.18.34")
    implementation("cz.habarta.typescript-generator:typescript-generator-core:3.2.1263")

//    Server
    implementation("org.apache.httpcomponents.client5:httpclient5:5.3")
    implementation("org.springframework.boot:spring-boot-starter-web:3.3.3")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-data-rest:3.3.3")
    implementation ("org.springframework.security:spring-security-web")
    implementation("org.springframework.security:spring-security-config")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.17.2")
    implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.5.0")
    implementation("io.jsonwebtoken:jjwt-root:0.12.5")
    implementation("io.jsonwebtoken:jjwt-api:0.12.3")
    implementation("io.jsonwebtoken:jjwt-impl:0.12.6")
    implementation("io.jsonwebtoken:jjwt-extensions:0.12.6")
    implementation("io.jsonwebtoken:jjwt-orgjson:0.12.6")
    implementation("io.jsonwebtoken:jjwt-gson:0.12.5")
    implementation("com.microsoft.graph:microsoft-graph:6.15.0")
    implementation("com.microsoft.kiota:microsoft-kiota-serialization-json:1.3.0")
    implementation("com.microsoft.kiota:microsoft-kiota-http-okHttp:1.3.0")
    implementation("io.jsonwebtoken:jjwt-jackson:0.12.5")
    implementation("io.jsonwebtoken:jjwt:0.12.3")
    implementation("com.bucket4j:bucket4j-core:8.10.1")

    annotationProcessor("org.projectlombok:lombok:1.18.34")
    annotationProcessor("org.mapstruct:mapstruct-processor:1.6.2")



    testImplementation(platform("org.junit:junit-bom:5.10.3"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testImplementation("org.mockito:mockito-core:5.12.0")
}


springBoot {
    buildInfo()
    mainClass.set("com.futuredyme.AcademicServer")
}
tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.annotationProcessorPath = configurations["annotationProcessor"]
}

tasks.register("refreshDatabaseSchema") {
    dependsOn("flywayClean", "flywayMigrate")
    doLast{
        println("Database refreshed.")
    }
}


buildscript {
    dependencies {
        classpath("org.postgresql:postgresql:42.7.3")
        classpath("org.flywaydb:flyway-database-postgresql:10.17.0")
    }
}


flyway {
    url =
        System.getenv("DB_URL") ?: "jdbc:postgresql://localhost:5432/future_education_paradigm" // local
    driver = "org.postgresql.Driver"
    user =
        System.getenv("DB_USERNAME") ?: "user" // local
    password =
        System.getenv("DB_PASSWORD") ?: "password" // local
    baselineOnMigrate = true
    schemas = (arrayOf(System.getenv("SCHEMA_NAME") ?: "public"))
    locations = arrayOf(System.getenv("MIGRATIONS") ?: "filesystem:src/main/resources/db/data")
    cleanDisabled = false
}

tasks {
    generateTypeScript {
        classPatterns = mutableListOf("**.Dto.*", "com.futuredyme.Dto.Generic.**", "com.futuredyme.Dto.DataSummaries.**", "com.futuredyme.Dto.ResourceFlowQueries.**")
        excludeClassPatterns = mutableListOf("com.futuredyme.Entities.**", "**.**Builder")
        jsonLibrary = JsonLibrary.jackson2
        outputKind = TypeScriptOutputKind.module
        outputFileType = TypeScriptFileType.implementationFile
        outputFile = "D:\\Coding\\FEP\\out\\typescript\\generated-types.ts"
        optionalAnnotations = mutableListOf("javax.annotation.Nullable")
        optionalPropertiesDeclaration = OptionalPropertiesDeclaration.questionMark
        mapDate = DateMapping.asString
    }
    generateZodSchemas {
        outputFile = file("D:\\Coding\\fep-dashboard-1.0.0\\src\\api\\generated-schemas\\test_schemas.ts")
        pluginParameters.jsonLibrary = JsonLibrary.jackson2
        pluginParameters.classPatterns = mutableListOf("**.Dto.*")
        pluginParameters.classesWithAnnotations = mutableListOf("org.javatozod.GenerateZodSchema")
        pluginParameters.optionalAnnotations = mutableListOf("javax.annotation.Nullable")
//        classes = mutableListOf("com.futuredyme.Dto.TestPersonClass", "com.futuredyme.Dto.TestPersonRecord")
        pluginParameters.excludeClasses = mutableListOf("java.util.function.Function", "com.futuredyme.Dto.WorkTaskTypeMatrix",  "com.futuredyme.Dto.Interfaces.NestedDto", "com.futuredyme.Dto.GenericNestedDto", "com.futuredyme.Dto.EventSource", "com.futuredyme.Dto.Bespoke.InitRequests.BulkRepeatPostRequest", "com.futuredyme.Dto.DataSummaries.GenericTableRow", "com.futuredyme.Dto.Interfaces.DtoWrapper", "java.io.Serializable")
        pluginParameters.excludeClassPatterns = mutableListOf("com.futuredyme.Algorithms.**", "com.futuredyme.Entities.**", "com.futuredyme.Dto.DataSummaries.Feasibility.**", "com.futuredyme.Entities.**")
    }



}

