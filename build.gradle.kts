plugins {
    id("org.springframework.boot") version "3.2.2"
    id("java")
    id("org.hibernate.orm") version "6.4.0.CR1"
}

apply(plugin = "io.spring.dependency-management")

group = "com.futuredyme"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.realityforge.org.jetbrains.annotations:org.jetbrains.annotations:1.7.0")
    implementation("org.jetbrains:annotations:24.0.1")
    implementation("org.hibernate:hibernate-core:6.3.0.CR1")
    implementation("org.postgresql:postgresql:42.6.0")
    implementation("org.apache.logging.log4j:log4j-core:3.0.0-alpha1")
    implementation("org.hibernate.validator:hibernate-validator:8.0.1.Final")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation( "org.apache.httpcomponents.client5:httpclient5")
    implementation("io.jsonwebtoken:jjwt-root:0.11.5")
    implementation("io.jsonwebtoken:jjwt-api:0.11.5")
    implementation("io.jsonwebtoken:jjwt-impl:0.11.5")
    implementation("io.jsonwebtoken:jjwt-extensions:0.11.5")
    implementation("io.jsonwebtoken:jjwt-orgjson:0.11.5")
    implementation("io.jsonwebtoken:jjwt-gson:0.11.5")
    implementation("io.jsonwebtoken:jjwt-jackson:0.11.5")
    implementation("io.jsonwebtoken:jjwt:0.9.1")
    implementation("org.hibernate.orm:hibernate-core:6.3.0.CR1")


    testImplementation(platform("org.junit:junit-bom:5.9.2"))
    testImplementation("org.junit.jupiter:junit-jupiter:5.9.2")
}

springBoot {
    buildInfo()
    mainClass.set("com.futuredyme.WorkshopServer")
}





tasks.test {
    useJUnitPlatform()
}

tasks.withType<JavaCompile> {
    options.annotationProcessorPath = configurations["annotationProcessor"]
}



