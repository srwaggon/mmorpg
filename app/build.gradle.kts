plugins {
  application
  id("com.gradleup.shadow") version "9.6.1"
}

repositories {
  mavenCentral()
}

dependencies {
  // indirect dependencies
  implementation("org.slf4j:slf4j-simple:2.0.17")
  // direct dependencies
  implementation("com.fasterxml.jackson.core:jackson-databind:2.23.1")
  implementation("io.javalin:javalin:7.3.0")
  implementation(libs.guava)
  // test dependencies
  testImplementation(libs.junit)
}

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(25)
  }
}

application {
  mainClass = "com.github.srwaggon.mmorpg.Main"
}
