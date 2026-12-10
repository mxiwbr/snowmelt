plugins {
    id("java")
    id("com.gradleup.shadow") version "9.6.1"
}

group = "com.github.mxiwbr"
version = "1.0.0-beta.1"

repositories {
    mavenCentral()
    maven("https://repo.papermc.io/repository/maven-public/")
}

dependencies {

    // bStats
    implementation("org.bstats:bstats-bukkit:3.2.1")

    testImplementation(platform("org.junit:junit-bom:5.12.2"))
    testImplementation("org.junit.jupiter:junit-jupiter")
    testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // compile only if all features are available in 26.3 (plugin works 26.3 and newer)
    compileOnly("io.papermc.paper:paper-api:26.3.build.+")

    // string utilities
    implementation("org.apache.commons:commons-text:1.15.0")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")

    // Gson implementation for plugin update service
    implementation("com.google.code.gson:gson:2.14.0")
}

tasks.test {
    useJUnitPlatform()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(25))
}

tasks.shadowJar {

    // Removes the "-all" from the file name
    archiveClassifier.set("")

    configurations = project.configurations.runtimeClasspath.map { setOf(it) }

    // Relocate libraries
    relocate("org.bstats", "${project.group}.libs.bstats")
    relocate("com.google.gson", "${project.group}.libs.gson")
    relocate("org.apache.commons.text", "${project.group}.libs.commonstext")

    // Minimize to reduce file size except GSON implementation
    minimize {

        // keep GSON
        exclude(
            dependency(
                "com.google.code.gson:gson:.*"
            )
        )
    }
}