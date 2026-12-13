package org.hildan.openapi.generator.tasks

import io.ktor.client.HttpClient
import io.ktor.client.engine.java.Java
import io.ktor.client.request.get
import io.ktor.client.statement.bodyAsBytes
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.coroutines.runBlocking
import org.hildan.openapi.generator.Settings
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.TaskAction
import java.nio.file.Path
import kotlin.io.path.createParentDirectories
import kotlin.io.path.exists
import kotlin.io.path.readBytes
import kotlin.io.path.readText
import kotlin.io.path.writeBytes
import kotlin.io.path.writeText

/**
 * Downloads the OpenAPI spec from [Settings.specUrl] into the checked-in spec file.
 *
 * Invoked on demand via the `updateSpec` command; not part of the build.
 */
@TaskAction
fun updateSpec(@Input specFile: Path, settings: Settings) {
    runBlocking {
        val newSpec = download(settings.specUrl)
        val isUpToDate = specFile.exists() && specFile.readText() == newSpec
        if (isUpToDate) {
            println("Spec at $specFile is already up to date")
        } else {
            specFile.createParentDirectories().writeText(newSpec)
            println("Updated spec at $specFile")
        }
    }
}

private suspend fun download(url: String): String = HttpClient(Java).use { client ->
    val response = client.get(url)
    if (!response.status.isSuccess()) {
        error("Failed to download $url: HTTP ${response.status.value}")
    }
    response.bodyAsText()
}
