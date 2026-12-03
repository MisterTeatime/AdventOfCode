plugins {
    kotlin("jvm") version "2.4.10"
    java
    application
}

java {
    toolchain {
        languageVersion.set(org.gradle.jvm.toolchain.JavaLanguageVersion.of(26))
    }
}

sourceSets {
    main {
        kotlin.srcDir("src")
    }
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions {
        // set the JVM target to Java 26
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.fromTarget("26"))
    }
}

application {
    mainClass.set("de.werner.adventofcode.RunKt")
}

tasks {
    wrapper {
        gradleVersion = "9.9.3"
    }
}
dependencies {
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.8.1")
}