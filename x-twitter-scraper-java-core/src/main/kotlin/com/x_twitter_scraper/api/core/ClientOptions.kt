// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core

import com.fasterxml.jackson.databind.json.JsonMapper
import com.x_twitter_scraper.api.core.http.AsyncPaymentHandler
import com.x_twitter_scraper.api.core.http.AsyncStreamResponse
import com.x_twitter_scraper.api.core.http.Headers
import com.x_twitter_scraper.api.core.http.HttpClient
import com.x_twitter_scraper.api.core.http.HttpRequest
import com.x_twitter_scraper.api.core.http.HttpResponse
import com.x_twitter_scraper.api.core.http.LoggingHttpClient
import com.x_twitter_scraper.api.core.http.PaymentHandler
import com.x_twitter_scraper.api.core.http.PhantomReachableClosingHttpClient
import com.x_twitter_scraper.api.core.http.QueryParams
import com.x_twitter_scraper.api.core.http.RetryingHttpClient
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import java.io.IOException
import java.net.IDN
import java.net.InetAddress
import java.net.URI
import java.net.URISyntaxException
import java.time.Clock
import java.time.Duration
import java.util.Optional
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.atomic.AtomicLong
import kotlin.jvm.optionals.getOrNull

/** A class representing the SDK client configuration. */
class ClientOptions
private constructor(
    private val originalHttpClient: HttpClient,
    transport: HttpClient,
    /**
     * Whether to throw an exception if any of the Jackson versions detected at runtime are
     * incompatible with the SDK's minimum supported Jackson version (2.13.4).
     *
     * Defaults to true. There is no guarantee that the SDK will work correctly when using an
     * incompatible Jackson version.
     */
    @get:JvmName("checkJacksonVersionCompatibility") val checkJacksonVersionCompatibility: Boolean,
    /**
     * The Jackson JSON mapper to use for serializing and deserializing JSON.
     *
     * Defaults to [com.x_twitter_scraper.api.core.jsonMapper].
     */
    @get:JvmName("jsonMapper") val jsonMapper: JsonMapper,
    /**
     * The executor to use for running [AsyncStreamResponse.Handler] callbacks.
     *
     * Defaults to a dedicated cached thread pool.
     *
     * This class takes ownership of the executor and shuts it down, if possible, when closed.
     */
    @get:JvmName("streamHandlerExecutor") val streamHandlerExecutor: Executor,
    /**
     * The interface to use for delaying execution, like during retries.
     *
     * Defaults to real execution delays.
     *
     * This class takes ownership of the sleeper and closes it when closed.
     */
    @get:JvmName("sleeper") val sleeper: Sleeper,
    /**
     * The clock to use for operations that require timing, like retries.
     *
     * Defaults to [Clock.systemUTC].
     */
    @get:JvmName("clock") val clock: Clock,
    private val baseUrl: String?,
    /** Headers to send with the request. */
    @get:JvmName("headers") val headers: Headers,
    /** Query params to send with the request. */
    @get:JvmName("queryParams") val queryParams: QueryParams,
    /**
     * Whether to call `validate` on every response before returning it.
     *
     * Setting this to `true` is _not_ forwards compatible with new types from the API for existing
     * fields.
     *
     * Defaults to false, which means the shape of the response will not be validated upfront.
     * Instead, validation will only occur for the parts of the response that are accessed.
     */
    @get:JvmName("responseValidation") val responseValidation: Boolean,
    /**
     * Sets the maximum time allowed for various parts of an HTTP call's lifecycle, excluding
     * retries.
     *
     * Defaults to [Timeout.default].
     */
    @get:JvmName("timeout") val timeout: Timeout,
    /**
     * The maximum number of times to retry failed requests, with a short exponential backoff
     * between requests.
     *
     * Only the following error types are retried:
     * - Connection errors
     * - 408 Request Timeout
     * - 409 Conflict
     * - 429 Rate Limit
     * - 5xx Internal
     *
     * The API may also explicitly instruct the SDK to retry or not retry a request.
     *
     * Defaults to 2.
     */
    @get:JvmName("maxRetries") val maxRetries: Int,
    /**
     * The level at which to log request and response information.
     *
     * [fromEnv] will set the level from environment variables. See [LogLevel.fromEnv].
     *
     * Defaults to [LogLevel.fromEnv].
     */
    @get:JvmName("logLevel") val logLevel: LogLevel,
    private val apiKey: String?,
    private val bearerToken: String?,
    private val paymentHandler: PaymentHandler?,
    private val asyncPaymentHandler: AsyncPaymentHandler?,
    private val maxUsdPerCall: Double?,
) {

    private val origin = httpOrigin(baseUrl())

    /**
     * The HTTP client to use in the SDK.
     *
     * This class takes ownership of the client and closes it when closed.
     */
    @get:JvmName("httpClient")
    val httpClient: HttpClient =
        object : HttpClient {
            override fun execute(
                request: HttpRequest,
                requestOptions: RequestOptions,
            ): HttpResponse = transport.execute(checkOrigin(request), requestOptions)

            override fun executeAsync(
                request: HttpRequest,
                requestOptions: RequestOptions,
            ): CompletableFuture<HttpResponse> =
                transport.executeAsync(checkOrigin(request), requestOptions)

            override fun close() = transport.close()
        }

    @JvmSynthetic
    internal fun checkOrigin(request: HttpRequest): HttpRequest {
        if (
            origin != null &&
                (request.baseUrl == baseUrl() || httpOrigin(request.baseUrl) == origin)
        ) {
            return request
        }
        request.body?.close()
        throw XTwitterScraperInvalidDataException(
            "Request URL must match the configured base URL origin."
        )
    }

    init {
        if (checkJacksonVersionCompatibility) {
            checkJacksonVersionCompatibility()
        }
    }

    /**
     * The base URL to use for every request.
     *
     * Defaults to the production environment: `https://xquik.com/api/v1`.
     */
    fun baseUrl(): String = baseUrl ?: PRODUCTION_URL

    fun apiKey(): Optional<String> = Optional.ofNullable(apiKey)

    /** OAuth 2.1 access token */
    fun bearerToken(): Optional<String> = Optional.ofNullable(bearerToken)

    /** Synchronous payment handler invoked on HTTP 402 responses. */
    fun paymentHandler(): Optional<PaymentHandler> = Optional.ofNullable(paymentHandler)

    /** Asynchronous payment handler invoked on HTTP 402 responses. */
    fun asyncPaymentHandler(): Optional<AsyncPaymentHandler> =
        Optional.ofNullable(asyncPaymentHandler)

    /** Optional per-call USD spend cap passed to payment handlers. */
    fun maxUsdPerCall(): Optional<Double> = Optional.ofNullable(maxUsdPerCall)

    fun toBuilder() = Builder().from(this)

    companion object {

        const val PRODUCTION_URL = "https://xquik.com/api/v1"

        /**
         * Returns a mutable builder for constructing an instance of [ClientOptions].
         *
         * The following fields are required:
         * ```java
         * .httpClient()
         * ```
         */
        @JvmStatic fun builder() = Builder()

        /**
         * Returns options configured using system properties and environment variables.
         *
         * @see Builder.fromEnv
         */
        @JvmStatic fun fromEnv(): ClientOptions = builder().fromEnv().build()
    }

    /** A builder for [ClientOptions]. */
    class Builder internal constructor() {

        private var httpClient: HttpClient? = null
        private var checkJacksonVersionCompatibility: Boolean = true
        private var jsonMapper: JsonMapper = jsonMapper()
        private var streamHandlerExecutor: Executor? = null
        private var sleeper: Sleeper? = null
        private var clock: Clock = Clock.systemUTC()
        private var baseUrl: String? = null
        private var headers: Headers.Builder = Headers.builder()
        private var queryParams: QueryParams.Builder = QueryParams.builder()
        private var responseValidation: Boolean = false
        private var timeout: Timeout = Timeout.default()
        private var maxRetries: Int = 2
        private var logLevel: LogLevel = LogLevel.fromEnv()
        private var apiKey: String? = null
        private var bearerToken: String? = null
        private var paymentHandler: PaymentHandler? = null
        private var asyncPaymentHandler: AsyncPaymentHandler? = null
        private var maxUsdPerCall: Double? = null

        @JvmSynthetic
        internal fun from(clientOptions: ClientOptions) = apply {
            httpClient = clientOptions.originalHttpClient
            checkJacksonVersionCompatibility = clientOptions.checkJacksonVersionCompatibility
            jsonMapper = clientOptions.jsonMapper
            streamHandlerExecutor = clientOptions.streamHandlerExecutor
            sleeper = clientOptions.sleeper
            clock = clientOptions.clock
            baseUrl = clientOptions.baseUrl
            headers = clientOptions.headers.toBuilder()
            queryParams = clientOptions.queryParams.toBuilder()
            responseValidation = clientOptions.responseValidation
            timeout = clientOptions.timeout
            maxRetries = clientOptions.maxRetries
            logLevel = clientOptions.logLevel
            apiKey = clientOptions.apiKey
            bearerToken = clientOptions.bearerToken
            paymentHandler = clientOptions.paymentHandler
            asyncPaymentHandler = clientOptions.asyncPaymentHandler
            maxUsdPerCall = clientOptions.maxUsdPerCall
        }

        /**
         * The HTTP client to use in the SDK.
         *
         * This class takes ownership of the client and closes it when closed.
         */
        fun httpClient(httpClient: HttpClient) = apply {
            this.httpClient = PhantomReachableClosingHttpClient(httpClient)
        }

        /**
         * Whether to throw an exception if any of the Jackson versions detected at runtime are
         * incompatible with the SDK's minimum supported Jackson version (2.13.4).
         *
         * Defaults to true. There is no guarantee that the SDK will work correctly when using an
         * incompatible Jackson version.
         */
        fun checkJacksonVersionCompatibility(checkJacksonVersionCompatibility: Boolean) = apply {
            this.checkJacksonVersionCompatibility = checkJacksonVersionCompatibility
        }

        /**
         * The Jackson JSON mapper to use for serializing and deserializing JSON.
         *
         * Defaults to [com.x_twitter_scraper.api.core.jsonMapper].
         */
        fun jsonMapper(jsonMapper: JsonMapper) = apply { this.jsonMapper = jsonMapper }

        /**
         * The executor to use for running [AsyncStreamResponse.Handler] callbacks.
         *
         * Defaults to a dedicated cached thread pool.
         *
         * This class takes ownership of the executor and shuts it down, if possible, when closed.
         */
        fun streamHandlerExecutor(streamHandlerExecutor: Executor) = apply {
            this.streamHandlerExecutor =
                if (streamHandlerExecutor is ExecutorService)
                    PhantomReachableExecutorService(streamHandlerExecutor)
                else streamHandlerExecutor
        }

        /**
         * The interface to use for delaying execution, like during retries.
         *
         * Defaults to real execution delays.
         *
         * This class takes ownership of the sleeper and closes it when closed.
         */
        fun sleeper(sleeper: Sleeper) = apply { this.sleeper = PhantomReachableSleeper(sleeper) }

        /**
         * The clock to use for operations that require timing, like retries.
         *
         * Defaults to [Clock.systemUTC].
         */
        fun clock(clock: Clock) = apply { this.clock = clock }

        /**
         * The base URL to use for every request.
         *
         * Defaults to the production environment: `https://xquik.com/api/v1`.
         */
        fun baseUrl(baseUrl: String?) = apply { this.baseUrl = baseUrl }

        /** Alias for calling [Builder.baseUrl] with `baseUrl.orElse(null)`. */
        fun baseUrl(baseUrl: Optional<String>) = baseUrl(baseUrl.getOrNull())

        /**
         * Whether to call `validate` on every response before returning it.
         *
         * Setting this to `true` is _not_ forwards compatible with new types from the API for
         * existing fields.
         *
         * Defaults to false, which means the shape of the response will not be validated upfront.
         * Instead, validation will only occur for the parts of the response that are accessed.
         */
        fun responseValidation(responseValidation: Boolean) = apply {
            this.responseValidation = responseValidation
        }

        /**
         * Sets the maximum time allowed for various parts of an HTTP call's lifecycle, excluding
         * retries.
         *
         * Defaults to [Timeout.default].
         */
        fun timeout(timeout: Timeout) = apply { this.timeout = timeout }

        /**
         * Sets the maximum time allowed for a complete HTTP call, not including retries.
         *
         * See [Timeout.request] for more details.
         */
        fun timeout(timeout: Duration) = timeout(Timeout.builder().request(timeout).build())

        /**
         * The maximum number of times to retry failed requests, with a short exponential backoff
         * between requests.
         *
         * Only the following error types are retried:
         * - Connection errors
         * - 408 Request Timeout
         * - 409 Conflict
         * - 429 Rate Limit
         * - 5xx Internal
         *
         * The API may also explicitly instruct the SDK to retry or not retry a request.
         *
         * Defaults to 2.
         */
        fun maxRetries(maxRetries: Int) = apply { this.maxRetries = maxRetries }

        /**
         * The level at which to log request and response information.
         *
         * [fromEnv] will set the level from environment variables. See [LogLevel.fromEnv].
         *
         * Defaults to [LogLevel.fromEnv].
         */
        fun logLevel(logLevel: LogLevel) = apply { this.logLevel = logLevel }

        fun apiKey(apiKey: String?) = apply { this.apiKey = apiKey }

        /** Alias for calling [Builder.apiKey] with `apiKey.orElse(null)`. */
        fun apiKey(apiKey: Optional<String>) = apiKey(apiKey.getOrNull())

        /** OAuth 2.1 access token */
        fun bearerToken(bearerToken: String?) = apply { this.bearerToken = bearerToken }

        /** Alias for calling [Builder.bearerToken] with `bearerToken.orElse(null)`. */
        fun bearerToken(bearerToken: Optional<String>) = bearerToken(bearerToken.getOrNull())

        /** Sets the synchronous HTTP 402 payment handler. */
        fun paymentHandler(paymentHandler: PaymentHandler?) = apply {
            this.paymentHandler = paymentHandler
        }

        /** Sets the asynchronous HTTP 402 payment handler. */
        fun asyncPaymentHandler(asyncPaymentHandler: AsyncPaymentHandler?) = apply {
            this.asyncPaymentHandler = asyncPaymentHandler
        }

        /** Sets the per-call USD spend cap passed to HTTP 402 payment handlers. */
        fun maxUsdPerCall(maxUsdPerCall: Double?) = apply { this.maxUsdPerCall = maxUsdPerCall }

        fun headers(headers: Headers) = apply {
            this.headers.clear()
            putAllHeaders(headers)
        }

        fun headers(headers: Map<String, Iterable<String>>) = apply {
            this.headers.clear()
            putAllHeaders(headers)
        }

        fun putHeader(name: String, value: String) = apply { headers.put(name, value) }

        fun putHeaders(name: String, values: Iterable<String>) = apply { headers.put(name, values) }

        fun putAllHeaders(headers: Headers) = apply { this.headers.putAll(headers) }

        fun putAllHeaders(headers: Map<String, Iterable<String>>) = apply {
            this.headers.putAll(headers)
        }

        fun replaceHeaders(name: String, value: String) = apply { headers.replace(name, value) }

        fun replaceHeaders(name: String, values: Iterable<String>) = apply {
            headers.replace(name, values)
        }

        fun replaceAllHeaders(headers: Headers) = apply { this.headers.replaceAll(headers) }

        fun replaceAllHeaders(headers: Map<String, Iterable<String>>) = apply {
            this.headers.replaceAll(headers)
        }

        fun removeHeaders(name: String) = apply { headers.remove(name) }

        fun removeAllHeaders(names: Set<String>) = apply { headers.removeAll(names) }

        fun queryParams(queryParams: QueryParams) = apply {
            this.queryParams.clear()
            putAllQueryParams(queryParams)
        }

        fun queryParams(queryParams: Map<String, Iterable<String>>) = apply {
            this.queryParams.clear()
            putAllQueryParams(queryParams)
        }

        fun putQueryParam(key: String, value: String) = apply { queryParams.put(key, value) }

        fun putQueryParams(key: String, values: Iterable<String>) = apply {
            queryParams.put(key, values)
        }

        fun putAllQueryParams(queryParams: QueryParams) = apply {
            this.queryParams.putAll(queryParams)
        }

        fun putAllQueryParams(queryParams: Map<String, Iterable<String>>) = apply {
            this.queryParams.putAll(queryParams)
        }

        fun replaceQueryParams(key: String, value: String) = apply {
            queryParams.replace(key, value)
        }

        fun replaceQueryParams(key: String, values: Iterable<String>) = apply {
            queryParams.replace(key, values)
        }

        fun replaceAllQueryParams(queryParams: QueryParams) = apply {
            this.queryParams.replaceAll(queryParams)
        }

        fun replaceAllQueryParams(queryParams: Map<String, Iterable<String>>) = apply {
            this.queryParams.replaceAll(queryParams)
        }

        fun removeQueryParams(key: String) = apply { queryParams.remove(key) }

        fun removeAllQueryParams(keys: Set<String>) = apply { queryParams.removeAll(keys) }

        fun timeout(): Timeout = timeout

        /**
         * Updates configuration using system properties and environment variables.
         *
         * See this table for the available options:
         *
         * |Setter       |System property              |Environment variable            |Required|Default value               |
         * |-------------|-----------------------------|--------------------------------|--------|----------------------------|
         * |`apiKey`     |`xtwitterscraper.apiKey`     |`X_TWITTER_SCRAPER_API_KEY`     |false   |-                           |
         * |`bearerToken`|`xtwitterscraper.bearerToken`|`X_TWITTER_SCRAPER_BEARER_TOKEN`|false   |-                           |
         * |`baseUrl`    |`xtwitterscraper.baseUrl`    |`X_TWITTER_SCRAPER_BASE_URL`    |true    |`"https://xquik.com/api/v1"`|
         *
         * System properties take precedence over environment variables.
         */
        fun fromEnv() = apply {
            logLevel(LogLevel.fromEnv())
            (System.getProperty("xtwitterscraper.baseUrl")
                    ?: System.getenv("X_TWITTER_SCRAPER_BASE_URL"))
                ?.let { baseUrl(it) }
            (System.getProperty("xtwitterscraper.apiKey")
                    ?: System.getenv("X_TWITTER_SCRAPER_API_KEY"))
                ?.let { apiKey(it) }
            (System.getProperty("xtwitterscraper.bearerToken")
                    ?: System.getenv("X_TWITTER_SCRAPER_BEARER_TOKEN"))
                ?.let { bearerToken(it) }
            System.getenv("X_TWITTER_SCRAPER_CUSTOM_HEADERS")?.let { customHeadersEnv ->
                for (line in customHeadersEnv.split("\n")) {
                    val colon = line.indexOf(':')
                    if (colon >= 0) {
                        putHeader(line.substring(0, colon).trim(), line.substring(colon + 1).trim())
                    }
                }
            }
        }

        /**
         * Returns an immutable instance of [ClientOptions].
         *
         * Further updates to this [Builder] will not mutate the returned instance.
         *
         * The following fields are required:
         * ```java
         * .httpClient()
         * ```
         *
         * @throws IllegalStateException if any required field is unset or HTTP headers reject a
         *   credential.
         */
        fun build(): ClientOptions {
            val httpClient = checkRequired("httpClient", httpClient)
            val streamHandlerExecutor =
                streamHandlerExecutor
                    ?: PhantomReachableExecutorService(
                        Executors.newCachedThreadPool(StreamHandlerThreadFactory())
                    )
            val sleeper = sleeper ?: PhantomReachableSleeper(DefaultSleeper())

            val headers = Headers.builder()
            val queryParams = QueryParams.builder()
            headers.put("X-Stainless-Lang", "java")
            headers.put("X-Xquik-SDK", "java")
            headers.put("X-Stainless-Arch", getOsArch())
            headers.put("X-Stainless-OS", getOsName())
            headers.put("X-Stainless-OS-Version", getOsVersion())
            headers.put("X-Stainless-Package-Version", getPackageVersion())
            headers.put("X-Stainless-Runtime", "JRE")
            headers.put("X-Stainless-Runtime-Version", getJavaVersion())
            headers.put("X-Stainless-Kotlin-Version", KotlinVersion.CURRENT.toString())
            headers.replaceAll(this.headers.build())
            queryParams.replaceAll(this.queryParams.build())

            return ClientOptions(
                httpClient,
                RetryingHttpClient.builder()
                    .httpClient(
                        LoggingHttpClient.builder()
                            .httpClient(httpClient)
                            .clock(clock)
                            .level(logLevel)
                            .build()
                    )
                    .sleeper(sleeper)
                    .clock(clock)
                    .maxRetries(maxRetries)
                    .idempotencyHeader("Idempotency-Key")
                    .paymentHandler(paymentHandler)
                    .asyncPaymentHandler(asyncPaymentHandler)
                    .maxUsdPerCall(maxUsdPerCall)
                    .build(),
                checkJacksonVersionCompatibility,
                jsonMapper,
                streamHandlerExecutor,
                sleeper,
                clock,
                baseUrl,
                headers.build(),
                queryParams.build(),
                responseValidation,
                timeout,
                maxRetries,
                logLevel,
                checkCredential("apiKey", apiKey),
                checkCredential("bearerToken", bearerToken),
                paymentHandler,
                asyncPaymentHandler,
                maxUsdPerCall,
            )
        }
    }

    /** Closes these client options, relinquishing any underlying resources. */
    fun close() {
        httpClient.close()
        (streamHandlerExecutor as? ExecutorService)?.shutdown()
        sleeper.close()
    }

    @JvmSynthetic
    internal fun securityHeaders(security: SecurityOptions): Headers {
        val headers = Headers.builder()
        if (security.apiKey) {
            apiKey?.let {
                if (!it.isEmpty()) {
                    headers.replace("x-api-key", it)
                }
            }
        }
        if (security.oauthBearer) {
            bearerToken?.let {
                if (!it.isEmpty()) {
                    headers.replace("Authorization", "Bearer $it")
                }
            }
        }
        return headers.build()
    }
}

private data class HttpOrigin(val scheme: String, val host: String, val port: Int)

private fun httpOrigin(url: String): HttpOrigin? {
    try {
        val uri = URI(url)
        val scheme = uri.scheme?.lowercase() ?: return null
        if (scheme != "http" && scheme != "https") return null
        val authority = uri.rawAuthority ?: return null
        if ('@' in authority || '%' in authority) return null

        val parsed = uri.toURL()
        val host = parsed.host
        val port = if (parsed.port == -1) parsed.defaultPort else parsed.port
        if (host.isEmpty() || port !in 1..65535 || (parsed.port == -1 && authority != host)) {
            return null
        }
        val canonicalHost =
            when {
                host.startsWith("[") -> InetAddress.getByName(host).hostAddress
                host.all { it.code < 128 } -> IDN.toUnicode(host.lowercase())
                else -> host
            }
        return HttpOrigin(scheme, canonicalHost, port)
    } catch (_: URISyntaxException) {
        return null
    } catch (_: IOException) {
        return null
    }
}

private class StreamHandlerThreadFactory : ThreadFactory {

    private val threadFactory: ThreadFactory = Executors.defaultThreadFactory()
    private val count = AtomicLong(0)

    override fun newThread(runnable: Runnable): Thread =
        threadFactory.newThread(runnable).also {
            it.name = "xquik-stream-handler-thread-${count.getAndIncrement()}"
        }
}
