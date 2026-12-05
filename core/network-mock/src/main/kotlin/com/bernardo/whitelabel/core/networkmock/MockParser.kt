package com.bernardo.whitelabel.core.networkmock

import com.bernardo.whitelabel.core.common.result.DataResult
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.intOrNull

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

        val versionElement = root["schemaVersion"] ?: return failure("is missing \"schemaVersion\"")
        val version = (versionElement as? JsonPrimitive)?.takeUnless { it.isString }?.intOrNull
            ?: return failure("has an invalid \"schemaVersion\": $versionElement")
        if (version !in SUPPORTED_VERSIONS) {
            return failure("uses unsupported schemaVersion $version (supported: ${SUPPORTED_VERSIONS.joinToString()})")
        }

        val definition = try {
            json.decodeFromJsonElement(MockDefinition.serializer(), root)
        } catch (exception: SerializationException) {
            return failure("is not a valid mock: ${exception.message}")
        } catch (exception: IllegalArgumentException) {
            return failure("is not a valid mock: ${exception.message}")
        }

        val errors = validate(definition)
        if (errors.isNotEmpty()) return failure(errors.joinToString("; "))

        val bodyFilePath = definition.response?.bodyFile?.let { bodyFile ->
            MockPaths.resolve(path, bodyFile)
                ?: return failure("has a \"response.bodyFile\" outside mocks/: $bodyFile")
        }
        return DataResult.Success(LoadedMock(path, definition, bodyFilePath))
    }

    private fun validate(definition: MockDefinition): List<String> = buildList {
        val request = definition.request
        val response = definition.response

        if (definition.name.isBlank()) add("\"name\" must not be blank")
        if (HTTP_METHODS.none { it.equals(request.method, ignoreCase = true) }) {
            add("\"request.method\" ${request.method} is not one of ${HTTP_METHODS.joinToString()}")
        }
        if (request.url.isBlank()) add("\"request.url\" must not be blank")
        if (request.urlMatch == UrlMatch.REGEX && !isValidRegex(request.url)) {
            add("\"request.url\" is not a valid regex")
        }
        if (request.headersMatch == HeadersMatch.REGEX) {
            request.headers.filterValues { !isValidRegex(it) }.keys.forEach {
                add("\"request.headers.$it\" is not a valid regex")
            }
        }
        if (request.bodyMatch != BodyMatch.NONE && request.body == null) {
            add("\"request.bodyMatch\" needs \"request.body\"")
        }
        if (request.bodyMatch == BodyMatch.REGEX) {
            val pattern = (request.body as? JsonPrimitive)?.takeIf { it.isString }?.content
            if (pattern == null || !isValidRegex(pattern)) add("\"request.body\" must be a valid regex string")
        }

        if (definition.failure == null && response == null) add("\"response\" is required unless \"failure\" is set")
        if (response != null) {
            if (response.statusCode !in 100..599) add("\"response.statusCode\" must be between 100 and 599")
            if (response.body != null && response.bodyFile != null) {
                add("\"response.body\" and \"response.bodyFile\" cannot both be set")
            }
            if (response.bodyFile != null && !MockPaths.isBodyFile(response.bodyFile)) {
                add("\"response.bodyFile\" must end with ${MockPaths.BODY_FILE_SUFFIX}")
            }
            if (response.delayMillis < 0) add("\"response.delayMillis\" must not be negative")
        }

        val scenario = definition.scenario
        if (scenario != null && scenario.name.isNullOrBlank() &&
            (scenario.requiredState != null || scenario.newState != null)
        ) {
            add("\"scenario.name\" is required when a scenario state is set")
        }
    }

    private fun isValidRegex(pattern: String): Boolean = runCatching { Regex(pattern) }.isSuccess

    private fun failure(reason: String): DataResult<Nothing, String> = DataResult.Failure("Mock file $reason")

    companion object {
        val SUPPORTED_VERSIONS = setOf(1)

        /** HTTP verbs a mock may use. Same list as the network contract; this module does not depend on it. */
        val HTTP_METHODS = listOf("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS")
    }
}
