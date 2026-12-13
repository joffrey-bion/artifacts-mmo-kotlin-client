package org.hildan.artifactsmmo.client

import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.hildan.artifactsmmo.models.ErrorResponseSchema
import org.hildan.artifactsmmo.models.ErrorSchema

fun <T> NetworkResult<T>.orThrow(): T = when (this) {
    is NetworkResult.Success -> `data`
    is NetworkResult.Failure -> when (val e = error) {
        is NetworkError.Http -> try {
            val errorResponse = parseApiError(e)
                ?: error("Error ${e.statusCode}: ${e.statusDescription} (no extra information)")
            error("Error ${errorResponse.code}: ${errorResponse.message}")
        } catch (_: SerializationException) {
            error("HTTP ${e.statusCode} (${e.statusDescription}): ${e.body}")
        }
        is NetworkError.Serialization -> throw e.cause
        is NetworkError.Network -> throw e.cause ?: Exception("Network error without cause")
        is NetworkError.Unknown -> throw e.cause ?: Exception("Unknown error without cause")
    }
}

private fun parseApiError(e: NetworkError.Http): ErrorSchema? =
    e.body?.let { errorJson.decodeFromString<ErrorResponseSchema>(it).error }

private val errorJson = Json { ignoreUnknownKeys = true }
