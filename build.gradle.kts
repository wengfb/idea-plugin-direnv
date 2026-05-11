plugins {
    kotlin("jvm") version "1.9.25"
    kotlin("plugin.serialization") version "1.9.25"
    id("org.jetbrains.intellij") version "1.17.4"
}

group = "com.example"
version = "0.1.0"

repositories {
    mavenCentral()
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.3")
    testImplementation(kotlin("test"))
}

intellij {
    version.set("2024.1.7")
    type.set("IC")
}

tasks {
    named<org.jetbrains.intellij.tasks.InitializeIntelliJPluginTask>("initializeIntelliJPlugin") {
        selfUpdateCheck.set(false)
    }

    patchPluginXml {
        sinceBuild.set("241")
        untilBuild.set("")
        pluginDescription.set(
            """
            IntelliJ plugin that loads direnv environment variables from .envrc files, reloads on save, and syncs them into run configurations.
            """.trimIndent()
        )
    }

    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    test {
        useJUnitPlatform()
    }
}
