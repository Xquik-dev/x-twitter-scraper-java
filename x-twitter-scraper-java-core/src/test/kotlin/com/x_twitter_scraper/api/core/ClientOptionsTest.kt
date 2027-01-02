// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core

import com.x_twitter_scraper.api.core.http.AsyncPaymentHandler
import com.x_twitter_scraper.api.core.http.Headers
import com.x_twitter_scraper.api.core.http.HttpClient
import com.x_twitter_scraper.api.core.http.HttpMethod
import com.x_twitter_scraper.api.core.http.HttpRequest
import com.x_twitter_scraper.api.core.http.HttpResponse
import com.x_twitter_scraper.api.core.http.PaymentHandler
import java.io.ByteArrayInputStream
import java.io.InputStream
import java.util.concurrent.CompletableFuture
import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify

@ExtendWith(MockitoExtension::class)
internal class ClientOptionsTest {

    private val httpClient = mock<HttpClient>()

    @Test
    fun putHeader_canOverwriteDefaultHeader() {
        val clientOptions =
            ClientOptions.builder()
                .httpClient(httpClient)
                .putHeader("User-Agent", "My User Agent")
                .apiKey("My API Key")
                .bearerToken("My Bearer Token")
                .build()

        assertThat(clientOptions.headers.values("User-Agent")).containsExactly("My User Agent")
    }

    @Test
    fun toBuilder_whenOriginalClientOptionsGarbageCollected_doesNotCloseOriginalClient() {
        var clientOptions =
            ClientOptions.builder()
                .httpClient(httpClient)
                .apiKey("My API Key")
                .bearerToken("My Bearer Token")
                .build()
        verify(httpClient, never()).close()

        clientOptions = clientOptions.toBuilder().build()
        System.gc()
        Thread.sleep(100)

        verify(httpClient, never()).close()
        assertThat(clientOptions).isEqualTo(clientOptions)
    }

    @Test
    fun streamHandlerExecutor_defaultsToANamedThreadPoolThatCloseShutsDown() {
        val clientOptions =
            ClientOptions.builder().httpClient(httpClient).apiKey("My API Key").build()
        val threadName =
            CompletableFuture.supplyAsync(
                    { Thread.currentThread().name },
                    clientOptions.streamHandlerExecutor,
                )
                .get(10, TimeUnit.SECONDS)

        clientOptions.close()

        assertThat(threadName).startsWith("xquik-stream-handler-thread-")
        assertThat((clientOptions.streamHandlerExecutor as ExecutorService).isShutdown).isTrue()
    }

    @Test
    fun streamHandlerExecutor_usesTheGivenExecutorAndKeepsItOnCopies() {
        val executor = Executor { it.run() }
        val clientOptions =
            ClientOptions.builder()
                .httpClient(httpClient)
                .apiKey("My API Key")
                .streamHandlerExecutor(executor)
                .build()

        clientOptions.close()

        assertThat(clientOptions.streamHandlerExecutor).isSameAs(executor)
        assertThat(clientOptions.toBuilder().build().streamHandlerExecutor).isSameAs(executor)
    }

    @Test
    fun streamHandlerExecutor_shutsDownAGivenExecutorServiceOnClose() {
        val executorService = Executors.newSingleThreadExecutor()
        val clientOptions =
            ClientOptions.builder()
                .httpClient(httpClient)
                .apiKey("My API Key")
                .streamHandlerExecutor(executorService)
                .build()

        clientOptions.close()

        assertThat(executorService.isShutdown).isTrue()
    }

    @Test
    fun httpClient_sendsUuid4IdempotencyKeyOnPostAndOmitsOnGet() {
        val captured = mutableListOf<HttpRequest>()
        val recordingClient =
            object : HttpClient {
                override fun execute(
                    request: HttpRequest,
                    requestOptions: RequestOptions,
                ): HttpResponse {
                    captured.add(request)
                    return object : HttpResponse {
                        override fun statusCode(): Int = 200

                        override fun headers(): Headers = Headers.builder().build()

                        override fun body(): InputStream = ByteArrayInputStream(ByteArray(0))

                        override fun close() {}
                    }
                }

                override fun executeAsync(
                    request: HttpRequest,
                    requestOptions: RequestOptions,
                ): CompletableFuture<HttpResponse> =
                    CompletableFuture.completedFuture(execute(request, requestOptions))

                override fun close() {}
            }

        val clientOptions =
            ClientOptions.builder()
                .httpClient(recordingClient)
                .baseUrl("https://api.example.test/v1")
                .apiKey("My API Key")
                .build()

        val safeMethods =
            listOf(HttpMethod.GET, HttpMethod.HEAD, HttpMethod.OPTIONS, HttpMethod.TRACE)
        for (method in safeMethods) {
            clientOptions.httpClient.execute(
                HttpRequest.builder()
                    .method(method)
                    .baseUrl("https://api.example.test/v1")
                    .addPathSegment("account")
                    .build()
            )
        }
        clientOptions.httpClient.execute(
            HttpRequest.builder()
                .method(HttpMethod.POST)
                .baseUrl("https://api.example.test/v1")
                .addPathSegment("draws")
                .build()
        )

        for (index in 0..3) {
            assertThat(captured[index].headers.values("Idempotency-Key")).isEmpty()
        }
        assertThat(captured[4].headers.values("Idempotency-Key")).hasSize(1)
        assertThat(captured[4].headers.values("Idempotency-Key")[0])
            .matches("^[0-9a-f]{8}-[0-9a-f]{4}-4[0-9a-f]{3}-[89ab][0-9a-f]{3}-[0-9a-f]{12}$")
    }

    @Test
    fun paymentOptions_roundTripThroughToBuilder() {
        val syncHandler = PaymentHandler { null }
        val asyncHandler = AsyncPaymentHandler { CompletableFuture.completedFuture(null) }
        val options =
            ClientOptions.builder()
                .httpClient(httpClient)
                .apiKey("My API Key")
                .paymentHandler(syncHandler)
                .asyncPaymentHandler(asyncHandler)
                .maxUsdPerCall(0.25)
                .build()

        val copied = options.toBuilder().build()

        assertThat(options.paymentHandler()).containsSame(syncHandler)
        assertThat(options.asyncPaymentHandler()).containsSame(asyncHandler)
        assertThat(options.maxUsdPerCall()).contains(0.25)
        assertThat(copied.paymentHandler()).containsSame(syncHandler)
        assertThat(copied.asyncPaymentHandler()).containsSame(asyncHandler)
        assertThat(copied.maxUsdPerCall()).contains(0.25)
    }
}
