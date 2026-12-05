package com.bernardo.whitelabel.core.networkmock

import com.bernardo.whitelabel.core.common.result.DataResult
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive

/** Parses and validates one mock file. Errors are returned as readable reasons, never thrown. */
internal class MockParser(
    private val json: Json = Json { ignoreUnknownKeys = false },
) {

    fun parse(path: String, content: String): DataResult<LoadedMock, String> {
        val root = try {
            json.parseToJsonElement(content)
        } catch (exception: SerializationException) {
            return failure("is not valid JSON: ${exception.message}")
        }
        if (root !is JsonObject) return failure("must be a JSON object")

        val definition = try {
            json.decodeFromJsonElement(MockDefinition.serializer(), root)
        } catch (exception: SerializationException) {
            return failure("is not a valid mock: ${exception.message}")
        } catch (exception: IllegalArgumentException) {
            return failure("is not a valid mock: ${exception.message}")
        }

        val errors = validate(definition)
        if (errors.isNotEmpty()) return failure(errors.joinToString("; "))

        return DataResult.Success(LoadedMock(path, definition))
    }

    private fun validate(definition: MockDefinition): List<String> = buildList {
        val response = definition.response

        if (HTTP_METHODS.none { it.equals(definition.method, ignoreCase = true) }) {
            add("\"method\" ${definition.method} is not one of ${HTTP_METHODS.joinToString()}")
        }
        if (!isFullUrl(definition.url)) add("\"url\" must be a full URL starting with http:// or https://")
        if (definition.url.split('/').any { segment -> segment.any { it == '{' || it == '}' } && !isUrlPlaceholder(segment) }) {
            add("\"url\" may only use braces for a whole segment, such as /{id}")
        }
        if (definition.headersMatch == HeadersMatch.REGEX) {
            definition.headers.filterValues { !isValidRegex(it) }.keys.forEach {
                add("\"headers.$it\" is not a valid regex")
            }
        }
        if (definition.bodyMatch != BodyMatch.NONE && definition.body == null) {
            add("\"bodyMatch\" needs \"body\"")
        }
        if (definition.bodyMatch == BodyMatch.REGEX) {
            val pattern = (definition.body as? JsonPrimitive)?.takeIf { it.isString }?.content
            if (pattern == null || !isValidRegex(pattern)) add("\"body\" must be a valid regex string")
        }

        if (definition.failure == null && response == null) add("\"response\" is required unless \"failure\" is set")
        if (response != null) {
            if (response.statusCode !in 100..599) add("\"response.statusCode\" must be between 100 and 599")
            if (response.delayMillis < 0) add("\"response.delayMillis\" must not be negative")
        }

        val scenario = definition.scenario
        if (scenario != null && scenario.name.isNullOrBlank() &&
            (scenario.requiredState != null || scenario.newState != null)
        ) {
            add("\"scenario.name\" is required when a scenario state is set")
        }
    }

    private fun isFullUrl(url: String): Boolean =
        listOf("http://", "https://").any { url.startsWith(it, ignoreCase = true) }

    private fun isValidRegex(pattern: String): Boolean = runCatching { Regex(pattern) }.isSuccess

    private fun failure(reason: String): DataResult<Nothing, String> = DataResult.Failure("Mock file $reason")

    companion object {
        /** HTTP verbs a mock may use. Same list as the network contract; this module does not depend on it. */
        val HTTP_METHODS = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")
    }
}
