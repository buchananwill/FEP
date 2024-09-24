


plugins {
    id("java")
}



repositories {
    mavenCentral()
}



dependencies {

// https://mvnrepository.com/artifact/sh.ivan/java-to-zod-maven-plugin
    implementation("sh.ivan:java-to-zod-maven-plugin:0.5.0")



    implementation("cz.habarta.typescript-generator:typescript-generator-core:3.2.1263")
    implementation(gradleApi())


    testImplementation(platform("org.junit:junit-bom:5.10.3"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.10.3")
    testImplementation("org.mockito:mockito-core:5.12.0")
}



tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.annotationProcessorPath = configurations["annotationProcessor"]
}


buildscript {
    dependencies {
        classpath("org.postgresql:postgresql:42.7.3")
        classpath("org.flywaydb:flyway-database-postgresql:10.17.0")
    }
}



