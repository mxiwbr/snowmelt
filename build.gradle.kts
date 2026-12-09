plugins {
    id("java")
    id("com.gradleup.shadow") version "9.6.1"
}

group = "com.github.mxiwbr"
version = "1.0.0-alpha"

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

    // compile only if all features are available in 1.21.11 (plugin works 1.21.11 and newer)
    compileOnly("io.papermc.paper:paper-api:1.21.11-R0.1-SNAPSHOT")

    // string utilities
    implementation("org.apache.commons:commons-text:1.13.1")

    // Lombok
    compileOnly("org.projectlombok:lombok:1.18.46")
    annotationProcessor("org.projectlombok:lombok:1.18.46")

    // Gson implementation for plugin update service
    implementation("com.google.code.gson:gson:2.14.0")

    // FI framework for GUIs
    implementation("com.github.stefvanschie.inventoryframework:IF:0.12.0")
}

tasks.test {
    useJUnitPlatform()
}

tasks.build {
    dependsOn(tasks.shadowJar)
}

java {
    toolchain.languageVersion.set(JavaLanguageVersion.of(21))
}

tasks.shadowJar {

    // Removes the "-all" from the file name
    archiveClassifier.set("")

    configurations = project.configurations.runtimeClasspath.map { setOf(it) }

    // Relocate libraries
    relocate("org.bstats", "${project.group}.libs.bstats")
    relocate("com.google.gson", "${project.group}.libs.gson")
    relocate("org.apache.commons.text", "${project.group}.libs.commonstext")
    relocate("com.github.stefvanschie.inventoryframework", "${project.group}.libs.inventoryframework")

    // Minimize to reduce file size except GSON implementation
    minimize {

        // keep GSON
        exclude(
            dependency(
                "com.google.code.gson:gson:.*"
            )
        )

        // keep IF
        exclude(
            dependency(
                "com.github.stefvanschie.inventoryframework:IF:.*"
            )
        )
    }

    manifest {
        attributes["paperweight-mappings-namespace"] = "spigot"
    }
}