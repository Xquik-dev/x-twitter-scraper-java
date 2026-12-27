// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core

import com.sun.net.httpserver.Headers
import com.sun.net.httpserver.HttpServer
import com.x_twitter_scraper.api.client.XTwitterScraperClientImpl
import com.x_twitter_scraper.api.client.okhttp.OkHttpClient
import com.x_twitter_scraper.api.core.http.HttpMethod
import com.x_twitter_scraper.api.core.http.HttpRequest
import com.x_twitter_scraper.api.core.http.HttpRequestBody
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import com.x_twitter_scraper.api.models.draws.DrawExportParams
import com.x_twitter_scraper.api.models.draws.DrawListParams
import java.net.InetSocketAddress
import java.net.URI
import java.util.concurrent.ConcurrentLinkedQueue
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.assertj.core.api.Assertions.catchThrowable
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

internal class RequestUrlTest {

    private val requests = ConcurrentLinkedQueue<Pair<URI, Headers>>()
    private val server = startServer()
    private val base = "http://127.0.0.1:${server.address.port}/api/v1"
    private val transport = OkHttpClient.builder().build()
    private val options =
        ClientOptions.builder()
            .httpClient(transport)
            .baseUrl(base)
            .apiKey("test-key")
            .bearerToken("test-token")
            .maxRetries(0)
            .build()

    private fun startServer() =
        HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
            createContext("/") { exchange ->
                requests.add(exchange.requestURI to exchange.requestHeaders)
                exchange.sendResponseHeaders(200, -1)
                exchange.close()
            }
            start()
        }

    @AfterEach
    fun close() {
        options.close()
        server.stop(0)
    }

    @ParameterizedTest
    @ValueSource(
        strings =
            [
                "http://api.example.com:443",
                "https://api.example.com:444",
                "https://api.example.com.other.test",
                "//other.test",
                "https://api.example.com@other.test",
                "https://api.example.com\\@other.test",
                "https:other.test",
                "https:///other.test",
                "https://:443",
                "https://api.example.com:invalid",
                "https://api.example.com:99999",
                "https://api.example.com:0",
                "https://api.example.com:-1",
                "https://marker@api.example.com",
                "https://api.example.com%2Fother.test",
                "https://[",
                "ftp://api.example.com:443",
            ]
    )
    fun prepareRejectsForeignOrInvalidUrlsBeforeAddingCredentials(url: String) {
        val params = DrawListParams.none()
        val configured = options.toBuilder().baseUrl("https://api.example.com/v1").build()
        val request = HttpRequest.builder().method(HttpMethod.GET).baseUrl("$url/marker").build()
        assertThatThrownBy { request.prepare(configured, params) }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
            .hasMessageNotContaining("marker")
        assertThatThrownBy { request.prepareAsync(configured, params).join() }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
            .hasMessageNotContaining("marker")
    }

    @Test
    fun aProtocolRelativeClientBaseCannotAuthorizeRequests() {
        val relative = base.removePrefix("http:")
        val configured = options.toBuilder().baseUrl(relative).build()
        val request = HttpRequest.builder().method(HttpMethod.GET).baseUrl(relative).build()

        assertThatThrownBy { request.prepare(configured, DrawListParams.none()) }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        assertThatThrownBy { configured.httpClient.execute(request).close() }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        assertThat(requests).isEmpty()
    }

    @ParameterizedTest
    @CsvSource(
        "https://API.example.com/v1, HTTPS://api.example.com:443/other",
        "http://example.com:80/v1, http://EXAMPLE.com",
        "http://[::1]:8080/v1, http://[0:0:0:0:0:0:0:1]:8080/v2",
        "http://mock_server:8080/v1, http://mock_server:8080/v2",
        "https://bücher.example/v1, https://xn--bcher-kva.example/v2",
    )
    fun prepareAcceptsEquivalentOrigins(configured: String, url: String) {
        val request = HttpRequest.builder().method(HttpMethod.GET).baseUrl(url).build()
        val prepared =
            request.prepare(options.toBuilder().baseUrl(configured).build(), DrawListParams.none())

        assertThat(prepared.headers.values("x-api-key")).containsExactly("test-key")
        assertThat(prepared.headers.values("Authorization")).containsExactly("Bearer test-token")
    }

    @Test
    fun distinctInternationalizedHostsCannotShareCredentials() {
        val configured = options.toBuilder().baseUrl("https://fass.example").build()
        val request =
            HttpRequest.builder().method(HttpMethod.GET).baseUrl("https://faß.example").build()
        assertThatThrownBy { request.prepare(configured, DrawListParams.none()) }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
    }

    @Test
    fun configuredClientRejectsForeignRequestsBeforeDispatch() {
        val other = startServer()
        try {
            val authority = "127.0.0.1:${other.address.port}"
            for (url in
                listOf(
                    "http://$authority",
                    "//$authority",
                    base.replace("127.0.0.1", "localhost"),
                )) {
                val request =
                    HttpRequest.builder()
                        .method(HttpMethod.GET)
                        .baseUrl("$url/marker")
                        .putHeader("x-api-key", "test-key")
                        .putHeader("Authorization", "Bearer test-token")
                        .build()
                val sync = catchThrowable { options.httpClient.execute(request).close() }
                val async = catchThrowable {
                    options.httpClient.executeAsync(request).join().close()
                }

                assertThat(requests).isEmpty()
                for (error in listOf(sync, async)) {
                    assertThat(error)
                        .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
                        .hasMessageNotContaining("marker")
                }
            }
        } finally {
            other.stop(0)
        }
    }

    @Test
    fun rejectedRequestsCloseTheirBodies() {
        val syncBody = mock<HttpRequestBody>()
        val asyncBody = mock<HttpRequestBody>()
        val request =
            HttpRequest.builder()
                .method(HttpMethod.POST)
                .baseUrl(base.replace("127.0.0.1", "localhost"))
                .body(syncBody)
                .build()

        assertThatThrownBy { options.httpClient.execute(request).close() }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        assertThatThrownBy {
                options.httpClient
                    .executeAsync(request.toBuilder().body(asyncBody).build())
                    .join()
                    .close()
            }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        verify(syncBody).close()
        verify(asyncBody).close()
        assertThat(requests).isEmpty()
    }

    @Test
    fun configuredClientAllowsSameOriginRequestsWithADifferentPath() {
        val request =
            HttpRequest.builder()
                .method(HttpMethod.GET)
                .baseUrl(base.replace("http:", "HTTP:") + "/other")
                .addPathSegment("a/b?#%2F")
                .putQueryParam("limit", "2")
                .build()

        options.httpClient.execute(request).close()
        options.httpClient.executeAsync(request).join().close()

        val target = "/api/v1/other/a%2Fb%3F%23%252F?limit=2"
        assertThat(requests.map { it.first.toString() }).containsExactly(target, target)
    }

    @ParameterizedTest
    @ValueSource(strings = ["", ".", ".."])
    fun invalidPathIdsNeverReachTheServer(id: String) {
        val client = XTwitterScraperClientImpl(options)
        assertThatThrownBy { client.draws().retrieve(id) }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        assertThatThrownBy { client.async().draws().retrieve(id).join() }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)

        fun builder() = HttpRequest.builder().method(HttpMethod.GET).baseUrl(base)

        val sync = catchThrowable {
            val request = builder().addPathSegment("marker").addPathSegment(id).build()
            transport.execute(request).close()
        }
        val async = catchThrowable {
            val request = builder().addPathSegments("marker", id, "export").build()
            transport.executeAsync(request).join().close()
        }
        assertThat(requests).isEmpty()
        for (error in listOf(sync, async)) {
            assertThat(error)
                .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
                .hasMessageNotContaining("marker")
        }
    }

    @ParameterizedTest
    @CsvSource(
        "../other, ..%2Fother",
        "/, %2F",
        "a?b#c, a%3Fb%23c",
        "%2e%2E%2F, %252e%252E%252F",
        "a\\b, a%5Cb",
        "https://other.test/x, https:%2F%2Fother.test%2Fx",
        "//other.test/x, %2F%2Fother.test%2Fx",
    )
    fun pathIdsStayInOneSegmentOnTheWire(id: String, encoded: String) {
        val client = XTwitterScraperClientImpl(options)
        val params = DrawExportParams.builder().id(id).format(DrawExportParams.Format.CSV).build()

        client.draws().export(params).close()
        client.async().draws().export(params).join().close()

        assertThat(requests).hasSize(2)
        for ((target, headers) in requests) {
            assertThat(target.toString()).isEqualTo("/api/v1/draws/$encoded/export?format=csv")
            assertThat(headers.getFirst("x-api-key")).isEqualTo("test-key")
            assertThat(headers.getFirst("Authorization")).isEqualTo("Bearer test-token")
        }
    }
}
