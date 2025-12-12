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

// Task to generate TypeScript types from OpenAPI spec (for initial build)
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

// Task to generate types from live endpoint (for DevTools auto-reload)
tasks.register<Exec>("generateTypesFromLiveEndpoint") {
  group = "build"
  description = "Generate TypeScript types from live running server"

  workingDir("src/main/frontend")

  // Generate types from live endpoint
  commandLine("bash", "-c", """
    export NVM_DIR="${'$'}HOME/.nvm"
    [ -s "${'$'}NVM_DIR/nvm.sh" ] && . "${'$'}NVM_DIR/nvm.sh"

    # Check if server is responding
    if curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/api/v3/api-docs | grep -q "200"; then
      echo "Server is running, generating types..."
      npx openapi-typescript http://localhost:8080/api/v3/api-docs -o ./src/api/schema.d.ts
    else
      echo "Server not ready yet, skipping type generation"
    fi
  """.trimIndent())

  // Don't fail build if server isn't ready
  isIgnoreExitValue = true
}

// Hook into classes task for automatic regeneration on compile
tasks.named("classes") {
  finalizedBy("generateTypesFromLiveEndpoint")
}

// Make bootRun depend on type generation for development
tasks.named("bootRun") {
  dependsOn("generateFrontendTypes")
}

// Make build include type generation
tasks.named("build") {
  dependsOn("generateFrontendTypes")
}
