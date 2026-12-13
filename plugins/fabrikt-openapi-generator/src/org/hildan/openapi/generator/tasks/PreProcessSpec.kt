package org.hildan.openapi.generator.tasks

import java.nio.file.Path
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.amper.plugins.Input
import org.jetbrains.amper.plugins.Output
import org.jetbrains.amper.plugins.TaskAction
import kotlin.io.path.createParentDirectories
import kotlin.io.path.readText
import kotlin.io.path.writeText

/**
 * Writes a pre-processed copy of the checked-in OpenAPI spec to [outputFile], with the operationIds
 * cleaned up (see [cleanOperationIds]).
 *
 * The output file is consumed by `generateSources`, which depends on this task automatically because
 * its input path matches this task's output.
 */
@TaskAction
fun preProcessSpec(
    @Input specFile: Path,
    @Output outputFile: Path,
) {
    val spec = Json.parseToJsonElement(specFile.readText()).jsonObject
    val preprocessedSpec = spec.transformProperty("paths") { cleanOperationIds(it.jsonObject) }
    outputFile.createParentDirectories().writeText(Json.encodeToString(JsonObject.serializer(), preprocessedSpec))
    println("Wrote pre-processed spec to $outputFile")
}

/**
 * Strips the suffix FastAPI appends to operationIds from every operation in the `paths` section,
 * leaving only the handler function name as the operationId.
 */
private fun cleanOperationIds(paths: JsonObject): JsonObject = JsonObject(
    paths.mapValues { [path, item] ->
        JsonObject(
            item.jsonObject.mapValues { [method, operation] ->
                if (method in HTTP_METHODS) cleanOperationId(operation.jsonObject, path, method) else operation
            }
        )
    }
)

/**
 * Removes the FastAPI-generated suffix from a single operation's id.
 *
 * FastAPI generates operationIds as `<handler_function_name><encoded_path>_<http_method>` where every
 * "/", "{" and "}" in the path becomes "_". Since paths start with "/", the encoded path itself starts
 * with the "_" separating it from the handler function name. The exact expected suffix is derived from
 * this operation's own path and method, so ids that don't follow the scheme are left untouched.
 */
private fun cleanOperationId(operation: JsonObject, path: String, method: String): JsonObject =
    operation.transformProperty("operationId") { operationIdElement ->
        val operationId = operationIdElement.jsonPrimitive.contentOrNull ?: return@transformProperty operationIdElement
        val fastApiSuffix = "${encodePath(path)}_$method"
        val cleanedOperationId = operationId.removeSuffix(fastApiSuffix)
        if (cleanedOperationId == operationId) {
            return@transformProperty operationIdElement
        }
        JsonPrimitive(cleanedOperationId)
    }

/**
 * Returns a copy of this object with the value of the [name] property replaced by [transform] applied to
 * its current value. If the [name] property is not present or if the [transform] returned the value as-is, this object
 * is returned unchanged.
 */
private fun JsonObject.transformProperty(name: String, transform: (JsonElement) -> JsonElement): JsonObject {
    val value = this[name] ?: return this
    val transformedValue = transform(value)
    if (transformedValue === value) {
        return this
    }
    return JsonObject(this + (name to transformedValue))
}

private fun encodePath(path: String): String = path.replace(Regex("[/{}]"), "_")

private val HTTP_METHODS =
    setOf("get", "put", "post", "delete", "options", "head", "patch", "trace")
