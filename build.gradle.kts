plugins {
  java
  id("org.springframework.boot") version "4.0.0"
  id("io.spring.dependency-management") version "1.1.7"
  id("org.springdoc.openapi-gradle-plugin") version "1.9.0"
}

group = "com.example"
version = "0.0.1-SNAPSHOT"
description = "spring7trio"

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(25)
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

extra["springDocVersion"] = "2.8.14"

dependencies {
  implementation("org.springframework.boot:spring-boot-starter-webmvc")
  implementation("org.springdoc:springdoc-openapi-starter-webmvc-ui:${property("springDocVersion")}")
  compileOnly("org.projectlombok:lombok")
  developmentOnly("org.springframework.boot:spring-boot-devtools")
  annotationProcessor("org.projectlombok:lombok")
  testImplementation("org.springframework.boot:spring-boot-starter-webmvc-test")
  testRuntimeOnly("org.junit.platform:junit-platform-launcher")
}

tasks.withType<Test> {
  useJUnitPlatform()
}

// Configure OpenAPI spec generation
openApi {
  apiDocsUrl.set("http://localhost:8080/api/v3/api-docs")
  outputDir.set(layout.buildDirectory.dir("openapi").get().asFile)
  outputFileName.set("openapi.json")
  waitTimeInSeconds.set(30)
}

// Task to generate TypeScript types from OpenAPI spec
tasks.register<Exec>("generateFrontendTypes") {
  group = "build"
  description = "Generate TypeScript types from OpenAPI specification"

  dependsOn("generateOpenApiDocs")

  workingDir("src/main/frontend")

  // Source NVM and run npx openapi-typescript directly
  commandLine("bash", "-c", """
    export NVM_DIR="${'$'}HOME/.nvm"
    [ -s "${'$'}NVM_DIR/nvm.sh" ] && . "${'$'}NVM_DIR/nvm.sh"
    npx openapi-typescript ../../../build/openapi/openapi.json -o ./src/api/schema.d.ts
  """.trimIndent())

  // Only run if OpenAPI spec exists
  onlyIf {
    layout.buildDirectory.file("openapi/openapi.json").get().asFile.exists()
  }
}

// Make bootRun depend on type generation for development
tasks.named("bootRun") {
  dependsOn("generateFrontendTypes")
}

// Make build include type generation
tasks.named("build") {
  dependsOn("generateFrontendTypes")
}
