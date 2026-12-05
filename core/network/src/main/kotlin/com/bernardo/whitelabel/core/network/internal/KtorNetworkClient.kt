package com.bernardo.whitelabel.core.network.internal

import com.bernardo.whitelabel.core.network.HttpMethod
import com.bernardo.whitelabel.core.network.NetworkBody
import com.bernardo.whitelabel.core.network.NetworkClient
import com.bernardo.whitelabel.core.network.NetworkConfig
import com.bernardo.whitelabel.core.network.NetworkRequest
import com.bernardo.whitelabel.core.network.NetworkResult
import com.bernardo.whitelabel.core.network.RequestInterceptor
import io.ktor.client.HttpClient
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.header
import io.ktor.client.request.request
import io.ktor.client.request.setBody
import io.ktor.client.request.url
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.content.TextContent
import io.ktor.http.isSuccess
import io.ktor.http.takeFrom
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.serializer
import kotlin.reflect.KType
import kotlin.reflect.typeOf
import io.ktor.http.HttpMethod as KtorHttpMethod

/**
 * [NetworkClient] implemented with Ktor. It is the only place that knows about Ktor types.
 *
 * Responses are decoded here with kotlinx.serialization from the response text, so any
 * [KType] can be requested.
 */
internal class KtorNetworkClient(
    private val client: HttpClient,
    private val config: NetworkConfig,
    private val interceptors: List<RequestInterceptor>,
    private val json: Json,
) : NetworkClient {

    override suspend fun <T> get(
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        execute(NetworkRequest(HttpMethod.GET, path, headers, queryParams, null, timeoutMillis), responseType)

    override suspend fun <T> post(
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        execute(NetworkRequest(HttpMethod.POST, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun <T> put(
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        execute(NetworkRequest(HttpMethod.PUT, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun <T> patch(
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        execute(NetworkRequest(HttpMethod.PATCH, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun <T> delete(
        path: String,
        responseType: KType,
        body: NetworkBody?,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        execute(NetworkRequest(HttpMethod.DELETE, path, headers, queryParams, body, timeoutMillis), responseType)

    override suspend fun head(
        path: String,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<Unit> =
        execute(NetworkRequest(HttpMethod.HEAD, path, headers, queryParams, null, timeoutMillis), typeOf<Unit>())

    override suspend fun <T> options(
        path: String,
        responseType: KType,
        queryParams: Map<String, String>,
        headers: Map<String, String>,
        timeoutMillis: Long?,
    ): NetworkResult<T> =
        execute(NetworkRequest(HttpMethod.OPTIONS, path, headers, queryParams, null, timeoutMillis), responseType)

    /** Sends [request] after the interceptors ran. Every verb function goes through here. */
    private suspend fun <T> execute(request: NetworkRequest, responseType: KType): NetworkResult<T> =
        try {
            val prepared = interceptors.fold(request) { current, interceptor -> interceptor.intercept(current) }
            val response = client.request { applyRequest(prepared) }
            response.toResult(responseType)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            throwable.toFailure()
        }

    private suspend fun <T> HttpResponse.toResult(responseType: KType): NetworkResult<T> {
        val responseHeaders = headers.entries().associate { (name, values) -> name to values }

        if (!status.isSuccess()) {
            return NetworkResult.Failure.Http(
                statusCode = status.value,
                body = runCatching { bodyAsText() }.getOrNull(),
                headers = responseHeaders,
            )
        }

        val data = try {
            decode(responseType)
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (throwable: Throwable) {
            return NetworkResult.Failure.Serialization(throwable)
        }

        @Suppress("UNCHECKED_CAST")
        return NetworkResult.Success(data as T, status.value, responseHeaders)
    }

    private suspend fun HttpResponse.decode(responseType: KType): Any? = when (responseType.classifier) {
        Unit::class -> Unit
        String::class -> bodyAsText()
        else -> json.decodeFromString(json.serializersModule.serializer(responseType), bodyAsText())
    }

    private fun HttpRequestBuilder.applyRequest(request: NetworkRequest) {
        method = KtorHttpMethod.parse(request.method.name)

        val fullUrl = resolveUrl(config.baseUrl, request.path)
        url {
            takeFrom(fullUrl)
            request.queryParams.forEach { (name, value) -> parameters.append(name, value) }
        }

        // Per-request headers win over default headers, ignoring case.
        val defaults = config.defaultHeaders.filterKeys { name ->
            request.headers.keys.none { it.equals(name, ignoreCase = true) }
        }
        (defaults + request.headers).forEach { (name, value) -> header(name, value) }

        request.timeoutMillis?.let { millis -> timeout { requestTimeoutMillis = millis } }

        when (val body = request.body) {
            null, NetworkBody.Empty -> Unit
            is NetworkBody.Text -> setBody(TextContent(body.content, ContentType.parse(body.contentType)))
            is NetworkBody.Json<*> -> setBody(TextContent(body.encode(json), ContentType.Application.Json))
        }
    }
}

private fun <T> NetworkBody.Json<T>.encode(json: Json): String = json.encodeToString(serializer, value)

/** Joins [baseUrl] and [path] unless [path] is already an absolute URL. */
internal fun resolveUrl(baseUrl: String, path: String): String = when {
    path.startsWith("http://", ignoreCase = true) || path.startsWith("https://", ignoreCase = true) -> path
    path.isEmpty() -> baseUrl
    else -> baseUrl.trimEnd('/') + "/" + path.trimStart('/')
}
