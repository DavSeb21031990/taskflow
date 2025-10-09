plugins {
    id("java")
    id("org.springframework.boot") version "3.3.5"
    id("io.spring.dependency-management") version "1.1.6"
}

// Apply a specific Java toolchain to ease working on different environments.
java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(21))
    }
}

dependencies{
  implementation("org.springframework.boot:spring-boot-starter-web")
  implementation("org.springframework.boot:spring-boot-starter-validation")
  implementation("org.springframework.boot:spring-boot-starter-actuator")
  implementation("org.springframework.boot:spring-boot-starter-data-jdbc")

  runtimeOnly("org.postgresql:postgresql:42.7.4")
  implementation("org.flywaydb:flyway-core:10.17.0")
  implementation("org.flywaydb:flyway-database-postgresql:10.17.0")

  testImplementation("org.springframework.boot:spring-boot-starter-test")
}

tasks.test {
    // Use JUnit Platform for unit tests.
    useJUnitPlatform()
}
