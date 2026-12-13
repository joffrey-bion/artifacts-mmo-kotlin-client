@file:OptIn(ExperimentalPathApi::class)

package org.hildan.openapi.generator.tasks

import java.lang.reflect.InvocationTargetException
import java.net.URLClassLoader
import java.nio.file.Path
import java.util.logging.Level
import java.util.logging.Logger
import org.hildan.openapi.generator.Settings
import org.jetbrains.amper.plugins.Classpath
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction
import kotlin.io.path.ExperimentalPathApi
import kotlin.io.path.deleteRecursively
import kotlin.io.path.exists
import kotlin.io.path.extension
import kotlin.io.path.listDirectoryEntries
import kotlin.io.path.walk

/**
 * Generates the Kotlin client sources from the pre-processed OpenAPI spec (see `preProcessSpec`) with
 * Fabrikt.
 *
 * The generated sources are written to [outputDir], which is registered under `generated.sources` in
 * plugin.yaml, so this task runs automatically as part of the build whenever the spec changes.
 */
@TaskAction
fun generateSources(
    @Input specFile: Path,
    @Output outputDir: Path,
    @Input fabriktClasspath: Classpath,
    settings: Settings,
) {
    if (outputDir.exists()) {
        outputDir.listDirectoryEntries().forEach { it.deleteRecursively() }
    }

    runFabrikt(
        fabriktClasspath = fabriktClasspath,
        args = listOf(
            "--output-directory", outputDir.toString(),
            "--base-package", settings.basePackage,
            "--api-file", specFile.toString(),
            "--src-path", ".",
            "--output-opts", "ADD_FILE_DISCLAIMER",
            "--targets", "HTTP_MODELS",
            "--targets", "CLIENT",
            "--http-client-target", "KTOR",
            "--http-client-opts", "GROUP_BY_TAG",
            "--serialization-library", "KOTLINX_SERIALIZATION",
            "--validation-library", "NO_VALIDATION",
            "--custom-type-mapping", "number:=${settings.numberType};kotlinx=${settings.numberSerializer}",
            "--custom-type-mapping", "string:uuid=kotlin.uuid.Uuid",
        )
    )

    val generatedCount = outputDir.walk().count { it.extension == "kt" }
    if (generatedCount == 0) {
        error("Fabrikt generated no Kotlin sources")
    }
    println("Generated $generatedCount Kotlin source files for package ${settings.basePackage}")
}

/**
 * Runs Fabrikt's CLI main in-process, in a class loader isolated from the plugin's own runtime so
 * the version Fabrikt bundles is used regardless of what the toolchain loads in the parent loader.
 *
 * Fabrikt's JUL logging is silenced for the duration of the call: its warnings are logged to stderr,
 * which the Toolchain surface as build errors even when generation succeeds.
 */
private fun runFabrikt(fabriktClasspath: Classpath, args: List<String>) {
    val urls = fabriktClasspath.resolvedFiles.map { it.toUri().toURL() }.toTypedArray()
    val loggers = listOf(Logger.getLogger("com.cjbooms.fabrikt"), Logger.getGlobal())
    val previousLevels = loggers.associateWith { it.level }
    loggers.forEach { it.level = Level.SEVERE }
    URLClassLoader(urls, ClassLoader.getPlatformClassLoader()).use { classLoader ->
        val main = classLoader.loadClass("io.fabrikt.cli.CodeGen").getDeclaredMethod("main", Array<String>::class.java)
        try {
            main.invoke(null, args.toTypedArray())
        } catch (e: InvocationTargetException) {
            error("Fabrikt generation failed: ${e.cause}")
        } finally {
            previousLevels.forEach { (logger, level) -> logger.level = level }
        }
    }
}
