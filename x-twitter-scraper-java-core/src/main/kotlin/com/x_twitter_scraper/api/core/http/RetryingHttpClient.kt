// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core.http

import com.x_twitter_scraper.api.core.DefaultSleeper
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.core.Sleeper
import com.x_twitter_scraper.api.core.checkRequired
import com.x_twitter_scraper.api.errors.XTwitterScraperIoException
import com.x_twitter_scraper.api.errors.XTwitterScraperRetryableException
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.IOException
import java.io.InputStream
import java.time.Clock
import java.time.DateTimeException
import java.time.Duration
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Collections
import java.util.IdentityHashMap
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.CompletionException
import java.util.concurrent.ExecutionException
import java.util.concurrent.ThreadLocalRandom
import java.util.concurrent.TimeUnit
import java.util.function.Function
import kotlin.math.min
import kotlin.math.pow

class RetryingHttpClient
private constructor(
    private val httpClient: HttpClient,
    private val sleeper: Sleeper,
    private val clock: Clock,
    private val maxRetries: Int,
    private val idempotencyHeader: String?,
    private val paymentHandler: PaymentHandler?,
    private val asyncPaymentHandler: AsyncPaymentHandler?,
    private val maxUsdPerCall: Double?,
) : HttpClient {

    override fun execute(request: HttpRequest, requestOptions: RequestOptions): HttpResponse {
        var modifiedRequest = maybeAddIdempotencyHeader(request)

        val shouldSendRetryCount =
            !modifiedRequest.headers.names().contains("X-Stainless-Retry-Count")

        var retries = 0
        var paymentAttempted = false

        while (true) {
            if (shouldSendRetryCount) {
                modifiedRequest = setRetryCountHeader(modifiedRequest, retries)
            }

            if (!isRetryable(modifiedRequest)) {
                return httpClient.execute(modifiedRequest, requestOptions)
            }

            val response =
                try {
                    val response = httpClient.execute(modifiedRequest, requestOptions)
                    if (
                        response.statusCode() == 402 && !paymentAttempted && paymentHandler != null
                    ) {
                        paymentAttempted = true
                        val bodyBytes = readAndClose(response)
                        val challenge =
                            PaymentChallenge(
                                modifiedRequest,
                                402,
                                response.headers(),
                                bodyBytes,
                                maxUsdPerCall,
                            )
                        val authorization = paymentHandler.authorize(challenge)
                        if (authorization != null && authorization.headers().isNotEmpty()) {
                            modifiedRequest = applyPaymentHeaders(modifiedRequest, authorization)
                            continue
                        }
                        return bufferedResponse(402, response.headers(), bodyBytes)
                    }
                    if (++retries > maxRetries || !shouldRetry(response)) {
                        return response
                    }

                    response
                } catch (throwable: Throwable) {
                    if (++retries > maxRetries || !shouldRetry(throwable)) {
                        throw throwable
                    }

                    null
                }

            val backoffDuration = getRetryBackoffDuration(retries, response)
            response?.close()
            sleeper.sleep(backoffDuration)
        }
    }

    override fun executeAsync(
        request: HttpRequest,
        requestOptions: RequestOptions,
    ): CompletableFuture<HttpResponse> {
        val modifiedRequest = maybeAddIdempotencyHeader(request)

        val shouldSendRetryCount =
            !modifiedRequest.headers.names().contains("X-Stainless-Retry-Count")

        var retries = 0
        var paymentAttempted = false
        val effectiveAsyncPaymentHandler: AsyncPaymentHandler? =
            asyncPaymentHandler
                ?: paymentHandler?.let { syncHandler ->
                    AsyncPaymentHandler { challenge ->
                        CompletableFuture.completedFuture(syncHandler.authorize(challenge))
                    }
                }

        fun executeWithRetries(
            request: HttpRequest,
            requestOptions: RequestOptions,
        ): CompletableFuture<HttpResponse> {
            val requestWithRetryCount =
                if (shouldSendRetryCount) setRetryCountHeader(request, retries) else request

            val responseFuture = httpClient.executeAsync(requestWithRetryCount, requestOptions)
            if (!isRetryable(requestWithRetryCount)) {
                return responseFuture
            }

            return responseFuture
                .handleAsync(
                    fun(
                        response: HttpResponse?,
                        throwable: Throwable?,
                    ): CompletableFuture<HttpResponse> {
                        if (response != null) {
                            if (
                                response.statusCode() == 402 &&
                                    !paymentAttempted &&
                                    effectiveAsyncPaymentHandler != null
                            ) {
                                paymentAttempted = true
                                val bodyBytes = readAndClose(response)
                                val challenge =
                                    PaymentChallenge(
                                        requestWithRetryCount,
                                        402,
                                        response.headers(),
                                        bodyBytes,
                                        maxUsdPerCall,
                                    )
                                return effectiveAsyncPaymentHandler
                                    .authorizeAsync(challenge)
                                    .thenCompose { authorization ->
                                        if (
                                            authorization != null &&
                                                authorization.headers().isNotEmpty()
                                        ) {
                                            executeWithRetries(
                                                applyPaymentHeaders(
                                                    requestWithRetryCount,
                                                    authorization,
                                                ),
                                                requestOptions,
                                            )
                                        } else {
                                            CompletableFuture.completedFuture(
                                                bufferedResponse(402, response.headers(), bodyBytes)
                                            )
                                        }
                                    }
                            }
                            if (++retries > maxRetries || !shouldRetry(response)) {
                                return CompletableFuture.completedFuture(response)
                            }
                        } else {
                            if (++retries > maxRetries || !shouldRetry(throwable!!)) {
                                val failedFuture = CompletableFuture<HttpResponse>()
                                failedFuture.completeExceptionally(throwable)
                                return failedFuture
                            }
                        }

                        val backoffDuration = getRetryBackoffDuration(retries, response)
                        response?.close()
                        return sleeper.sleepAsync(backoffDuration).thenCompose {
                            executeWithRetries(requestWithRetryCount, requestOptions)
                        }
                    }
                ) {
                    it.run()
                }
                .thenCompose(Function.identity())
        }

        return executeWithRetries(modifiedRequest, requestOptions)
    }

    override fun close() {
        httpClient.close()
        sleeper.close()
    }

    private fun isRetryable(request: HttpRequest): Boolean = request.body?.repeatable() ?: true

    private fun setRetryCountHeader(request: HttpRequest, retries: Int): HttpRequest =
        request.toBuilder().replaceHeaders("X-Stainless-Retry-Count", retries.toString()).build()

    private fun applyPaymentHeaders(
        request: HttpRequest,
        authorization: PaymentAuthorization,
    ): HttpRequest {
        val builder = request.toBuilder()
        authorization.headers().forEach { (name, value) -> builder.replaceHeaders(name, value) }
        return builder.build()
    }

    private fun readAndClose(response: HttpResponse): ByteArray =
        response.use { res ->
            val output = ByteArrayOutputStream()
            val buffer = ByteArray(4096)
            val input = res.body()
            while (true) {
                val read = input.read(buffer)
                if (read < 0) {
                    break
                }
                output.write(buffer, 0, read)
            }
            output.toByteArray()
        }

    private fun bufferedResponse(
        statusCode: Int,
        headers: Headers,
        bodyBytes: ByteArray,
    ): HttpResponse =
        object : HttpResponse {
            override fun statusCode(): Int = statusCode

            override fun headers(): Headers = headers

            override fun body(): InputStream = ByteArrayInputStream(bodyBytes)

            override fun close() {}
        }

    private fun idempotencyKey(): String = UUID.randomUUID().toString()

    private fun isIdempotentSafeMethod(method: HttpMethod): Boolean =
        method == HttpMethod.GET ||
            method == HttpMethod.HEAD ||
            method == HttpMethod.OPTIONS ||
            method == HttpMethod.TRACE

    private fun maybeAddIdempotencyHeader(request: HttpRequest): HttpRequest {
        if (
            idempotencyHeader == null ||
                isIdempotentSafeMethod(request.method) ||
                request.headers.names().any { it.equals(idempotencyHeader, ignoreCase = true) }
        ) {
            return request
        }

        return request.toBuilder().putHeader(idempotencyHeader, idempotencyKey()).build()
    }

    private fun shouldRetry(response: HttpResponse): Boolean {
        val shouldRetryHeader = response.headers().values("X-Should-Retry").getOrNull(0)
        val statusCode = response.statusCode()

        return when {
            shouldRetryHeader == "true" -> true
            shouldRetryHeader == "false" -> false

            statusCode == 408 -> true
            statusCode == 409 -> true
            statusCode == 429 -> true
            statusCode >= 500 -> true
            else -> false
        }
    }

    private fun shouldRetry(throwable: Throwable): Boolean {
        val cause = unwrapException(throwable)
        return cause is IOException ||
            cause is XTwitterScraperIoException ||
            cause is XTwitterScraperRetryableException
    }

    private fun unwrapException(throwable: Throwable): Throwable {
        var current = throwable
        val visited = Collections.newSetFromMap(IdentityHashMap<Throwable, Boolean>())
        while (current is CompletionException || current is ExecutionException) {
            if (!visited.add(current)) {
                break
            }
            current = current.cause ?: break
        }
        return current
    }

    private fun getRetryBackoffDuration(retries: Int, response: HttpResponse?): Duration {
        response?.headers()?.let { headers ->
            val retryAfterMs =
                headers.values("Retry-After-Ms").getOrNull(0)?.let {
                    parseServerDelay(it, TimeUnit.MILLISECONDS.toNanos(1))
                }
            if (retryAfterMs != null) {
                return retryAfterMs
            }

            val retryAfter =
                headers.values("Retry-After").getOrNull(0)?.let {
                    parseServerDelay(it, TimeUnit.SECONDS.toNanos(1)) ?: parseServerDate(it)
                }
            if (retryAfter != null) {
                return retryAfter
            }
        }

        val backoffSeconds = min(0.5 * 2.0.pow(retries - 1), 8.0)

        val jitter = 1.0 - 0.25 * ThreadLocalRandom.current().nextDouble()

        return Duration.ofNanos((TimeUnit.SECONDS.toNanos(1) * backoffSeconds * jitter).toLong())
    }

    private fun parseServerDelay(value: String, nanosPerUnit: Long): Duration? {
        val amount = value.toDoubleOrNull()?.takeIf { it.isFinite() && it >= 0.0 } ?: return null
        val nanos = min(amount * nanosPerUnit, MAX_SERVER_RETRY_DELAY.toNanos().toDouble())
        return Duration.ofNanos(nanos.toLong())
    }

    private fun parseServerDate(value: String): Duration? =
        try {
            val delay =
                Duration.between(
                    OffsetDateTime.now(clock),
                    OffsetDateTime.parse(value, DateTimeFormatter.RFC_1123_DATE_TIME),
                )
            if (delay.isNegative) null else minOf(delay, MAX_SERVER_RETRY_DELAY)
        } catch (e: DateTimeException) {
            null
        }

    companion object {

        private val MAX_SERVER_RETRY_DELAY: Duration = Duration.ofSeconds(60)

        @JvmStatic fun builder() = Builder()
    }

    class Builder internal constructor() {

        private var httpClient: HttpClient? = null
        private var sleeper: Sleeper? = null
        private var clock: Clock = Clock.systemUTC()
        private var maxRetries: Int = 2
        private var idempotencyHeader: String? = null
        private var paymentHandler: PaymentHandler? = null
        private var asyncPaymentHandler: AsyncPaymentHandler? = null
        private var maxUsdPerCall: Double? = null

        fun httpClient(httpClient: HttpClient) = apply { this.httpClient = httpClient }

        fun sleeper(sleeper: Sleeper) = apply { this.sleeper = sleeper }

        fun clock(clock: Clock) = apply { this.clock = clock }

        fun maxRetries(maxRetries: Int) = apply { this.maxRetries = maxRetries }

        fun idempotencyHeader(header: String) = apply { this.idempotencyHeader = header }

        fun paymentHandler(paymentHandler: PaymentHandler?) = apply {
            this.paymentHandler = paymentHandler
        }

        fun asyncPaymentHandler(asyncPaymentHandler: AsyncPaymentHandler?) = apply {
            this.asyncPaymentHandler = asyncPaymentHandler
        }

        fun maxUsdPerCall(maxUsdPerCall: Double?) = apply { this.maxUsdPerCall = maxUsdPerCall }

        fun build(): HttpClient =
            RetryingHttpClient(
                checkRequired("httpClient", httpClient),
                sleeper ?: DefaultSleeper(),
                clock,
                maxRetries,
                idempotencyHeader,
                paymentHandler,
                asyncPaymentHandler,
                maxUsdPerCall,
            )
    }
}
