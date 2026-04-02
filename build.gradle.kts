plugins {
    kotlin("jvm") version "2.1.21"
    kotlin("plugin.spring") version "2.1.21"
    kotlin("plugin.jpa") version "2.1.21"
    id("org.springframework.boot") version "4.0.5"
    id("io.spring.dependency-management") version "1.1.7"
}

group = "com.luancta"
version = "0.0.1-SNAPSHOT"
description = "gerenciador-estacionamento"

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

configurations {
    compileOnly {
        extendsFrom(configurations.annotationProcessor.get())
    }
}

repositories {
    mavenCentral()
}

dependencies {
    implementation("org.springframework.boot:spring-boot-starter")
    implementation("org.springframework.boot:spring-boot-starter-web")
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")
    implementation("org.springframework.boot:spring-boot-starter-validation")
    implementation("org.flywaydb:flyway-core")
    implementation("com.fasterxml.jackson.core:jackson-databind")
    implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310")
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin")
     implementation("org.jetbrains.kotlin:kotlin-reflect:2.1.21")
     runtimeOnly("org.flywaydb:flyway-mysql")
     runtimeOnly("com.mysql:mysql-connector-j")
     implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:2.6.0")
     compileOnly("org.projectlombok:lombok")
    annotationProcessor("org.projectlombok:lombok")
    testImplementation("org.springframework.boot:spring-boot-starter-test")
    testImplementation("org.jetbrains.kotlin:kotlin-test-junit5:2.1.21")
    testImplementation("io.cucumber:cucumber-java:7.22.2")
    testImplementation("io.cucumber:cucumber-spring:7.22.2")
    testImplementation("io.cucumber:cucumber-junit-platform-engine:7.22.2")
    testImplementation("org.junit.platform:junit-platform-suite")
    testRuntimeOnly("com.h2database:h2")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

kotlin {
    compilerOptions {
        freeCompilerArgs.addAll("-Xjsr305=strict", "-Xannotation-default-target=param-property")
    }
}

tasks.withType<Test>().configureEach {
    useJUnitPlatform()
}

tasks.named<Test>("test") {
    useJUnitPlatform {
        excludeTags("flyway")
    }
}

tasks.register<Test>("cucumberTest") {
    group = "verification"
    description = "Executa apenas a suite Cucumber (BDD)."
    useJUnitPlatform()

    classpath = sourceSets["test"].runtimeClasspath
    testClassesDirs = sourceSets["test"].output.classesDirs

    reports {
        html.outputLocation.set(layout.buildDirectory.dir("reports/cucumber-test"))
        junitXml.outputLocation.set(layout.buildDirectory.dir("test-results/cucumber-test"))
    }

    filter {
        includeTestsMatching("*CucumberTestSuite")
    }

    outputs.upToDateWhen { false }
}

tasks.register<Test>("flywayIntegrationTest") {
    group = "verification"
    description = "Executa apenas os testes de integração do Flyway."
    useJUnitPlatform {
        includeTags("flyway")
    }

    classpath = sourceSets["test"].runtimeClasspath
    testClassesDirs = sourceSets["test"].output.classesDirs

    reports {
        html.outputLocation.set(layout.buildDirectory.dir("reports/flyway-integration-test"))
        junitXml.outputLocation.set(layout.buildDirectory.dir("test-results/flyway-integration-test"))
    }

    filter {
        includeTestsMatching("*FlywayMigrationSmokeTest")
        includeTestsMatching("*FlywayApplicationContextIntegrationTest")
        excludeTestsMatching("*CucumberTestSuite")
    }

    exclude("**/CucumberTestSuite.class")

    outputs.upToDateWhen { false }
}

