plugins {
    kotlin("jvm") version "2.2.21"
    application
    jacoco
    id("io.gitlab.arturbosch.detekt") version "1.23.8"
}
version = "1.0.0"

repositories { mavenCentral() }
kotlin { jvmToolchain(17) }
dependencies {
    implementation("com.fasterxml.jackson.module:jackson-module-kotlin:2.20.1")
    testImplementation("org.junit.jupiter:junit-jupiter:5.13.4")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher:1.13.4")
}
application { mainClass.set("reading.MainKt") }
tasks.test { useJUnitPlatform() }
jacoco { toolVersion = "0.8.13" }
tasks.jacocoTestReport { dependsOn(tasks.test); reports { xml.required.set(true); html.required.set(true) } }
tasks.test {
    systemProperty("app.classpath", sourceSets.main.get().runtimeClasspath.asPath)
}
