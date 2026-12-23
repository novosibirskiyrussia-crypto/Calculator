plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.kotlin.multiplatform.library")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

abstract class GenerateAgslSources : DefaultTask() {
    @get:InputDirectory
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val sourceDir: DirectoryProperty

    @get:OutputDirectory
    abstract val outputDir: DirectoryProperty

    @TaskAction
    fun generate() {
        val shaders = sourceDir.get().asFile
            .listFiles { it.extension == "agsl" }
            .orEmpty()
            .sortedBy { it.name }
        val packageDir = outputDir.get().asFile.resolve("com/styropyr0/prismal/internal")
        outputDir.get().asFile.deleteRecursively()
        packageDir.mkdirs()
        val quote = "\"\"\""
        val source = buildString {
            appendLine("package com.styropyr0.prismal.internal")
            appendLine()
            appendLine("internal object PrismalAgslSources {")
            appendLine("    val files: Map<String, String> = mapOf(")
            shaders.forEach { shader ->
                val body = shader.readText()
                    .replace("\r\n", "\n")
                    .replace("$", "\${'$'}")
                appendLine("        \"${shader.name}\" to $quote$body$quote,")
            }
            appendLine("    )")
            appendLine("}")
        }
        packageDir.resolve("PrismalAgslSources.kt").writeText(source)
    }
}

val generateAgslSources by tasks.registering(GenerateAgslSources::class) {
    sourceDir.set(layout.projectDirectory.dir("src/commonMain/agsl"))
    outputDir.set(layout.buildDirectory.dir("generated/agsl/commonMain/kotlin"))
}

kotlin {
    android {
        namespace = "com.styropyr0.prismal"
        compileSdk = 37
        minSdk = 25
    }
    sourceSets {
        commonMain {
            kotlin.srcDir(generateAgslSources)
            dependencies {
                api("org.jetbrains.compose.runtime:runtime:1.11.1")
                api("org.jetbrains.compose.foundation:foundation:1.11.1")
                api("org.jetbrains.compose.ui:ui:1.11.1")
                api("org.jetbrains.compose.ui:ui-graphics:1.11.1")
                implementation("org.jetbrains.compose.ui:ui-util:1.11.1")
                implementation("androidx.annotation:annotation:1.9.1")
            }
        }
    }
}
