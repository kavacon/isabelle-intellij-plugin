import org.jetbrains.intellij.platform.gradle.TestFrameworkType

plugins {
    id("java")
    alias(libs.plugins.kotlin)
    alias(libs.plugins.intellijPlatform)
}

group = "com.kavacon.isabelle"
version = providers.gradleProperty("pluginVersion").orElse("0.1.0-SNAPSHOT").get()

repositories {
    mavenCentral()
    intellijPlatform {
        defaultRepositories()
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.gson)

    testImplementation(libs.junit)

    intellijPlatform {
        intellijIdeaCommunity("2024.3.5")
        testFramework(TestFrameworkType.Platform)
    }
}

intellijPlatform {
    pluginConfiguration {
        id = "com.kavacon.isabelle"
        name = "Isabelle/HOL"
        version = project.version.toString()

        ideaVersion {
            sinceBuild = "243"
            untilBuild = provider { null }
        }
    }
}

tasks {
    wrapper {
        gradleVersion = "8.13"
    }
}
