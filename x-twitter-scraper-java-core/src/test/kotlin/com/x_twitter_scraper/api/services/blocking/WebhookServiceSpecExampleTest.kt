// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.services.blocking

import com.github.tomakehurst.wiremock.client.WireMock.equalToJson
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.stubFor
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.verify
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo
import com.github.tomakehurst.wiremock.junit5.WireMockTest
import com.x_twitter_scraper.api.client.XTwitterScraperClient
import com.x_twitter_scraper.api.client.XTwitterScraperClientAsync
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClientAsync
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.models.EventType
import com.x_twitter_scraper.api.models.webhooks.WebhookCreateTelegramLinkParams
import com.x_twitter_scraper.api.models.webhooks.WebhookReplayParams
import java.time.OffsetDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.parallel.ResourceLock

@WireMockTest
@ResourceLock("https://github.com/wiremock/wiremock/issues/169")
internal class WebhookServiceSpecExampleTest {

    private lateinit var client: XTwitterScraperClient
    private lateinit var asyncClient: XTwitterScraperClientAsync

    @BeforeEach
    fun beforeEach(wmRuntimeInfo: WireMockRuntimeInfo) {
        client =
            XTwitterScraperOkHttpClient.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("My API Key")
                .responseValidation(true)
                .build()
        asyncClient =
            XTwitterScraperOkHttpClientAsync.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("My API Key")
                .responseValidation(true)
                .build()
    }

    @Test
    fun createTelegramLinkParsesTheSpecExample() {
        stubFor(
            post(urlPathEqualTo("/webhooks/telegram"))
                .willReturn(
                    okJson(
                        """
                        {
                          "url": "https://t.me/XquikBot?start=Q2hhdExpbmtDb2RlRXhhbXBsZTAx",
                          "expiresAt": "2025-01-15T12:15:00.000Z"
                        }
                        """
                            .trimIndent()
                    )
                )
        )
        val params =
            WebhookCreateTelegramLinkParams.builder().addEventType(EventType.TWEET_NEW).build()

        val response = client.webhooks().createTelegramLink(params)
        val asyncResponse = asyncClient.webhooks().createTelegramLink(params).get()

        verify(
            2,
            postRequestedFor(urlPathEqualTo("/webhooks/telegram"))
                .withRequestBody(equalToJson("{\"eventTypes\": [\"tweet.new\"]}")),
        )
        assertThat(asyncResponse).isEqualTo(response)
        assertThat(response.expiresAt()).isEqualTo(OffsetDateTime.parse("2025-01-15T12:15:00.000Z"))
        assertThat(response.url())
            .isEqualTo("https://t.me/XquikBot?start=Q2hhdExpbmtDb2RlRXhhbXBsZTAx")
    }

    @Test
    fun replayParsesTheSpecExample() {
        stubFor(
            post(urlPathEqualTo("/webhooks/123/replay")).willReturn(okJson("""{"queued": 3}"""))
        )
        val window =
            WebhookReplayParams.builder()
                .from(OffsetDateTime.parse("2026-12-10T09:00:00Z"))
                .to(OffsetDateTime.parse("2026-12-10T10:00:00Z"))
                .status(WebhookReplayParams.Status.EXHAUSTED)
                .addEventType(EventType.TWEET_NEW)
                .build()
        val params = window.toBuilder().id("123").build()
        val none = RequestOptions.none()
        val service = client.webhooks()
        val asyncService = asyncClient.webhooks()

        val responses =
            listOf(
                service.replay(params),
                service.replay(params, none),
                service.replay("123", window),
                service.replay("123", window, none),
                service.withRawResponse().replay(params).use { it.parse() },
                service.withRawResponse().replay("123", window).use { it.parse() },
                service.withRawResponse().replay("123", window, none).use { it.parse() },
                asyncService.replay(params).get(),
                asyncService.replay(params, none).get(),
                asyncService.replay("123", window).get(),
                asyncService.replay("123", window, none).get(),
                asyncService.withRawResponse().replay(params).get().use { it.parse() },
                asyncService.withRawResponse().replay("123", window).get().use { it.parse() },
                asyncService.withRawResponse().replay("123", window, none).get().use { it.parse() },
            )

        verify(
            responses.size,
            postRequestedFor(urlPathEqualTo("/webhooks/123/replay"))
                .withRequestBody(
                    equalToJson(
                        """
                        {
                          "from": "2026-12-10T09:00:00Z",
                          "to": "2026-12-10T10:00:00Z",
                          "status": "exhausted",
                          "eventTypes": ["tweet.new"]
                        }
                        """
                            .trimIndent()
                    )
                ),
        )
        assertThat(responses.map { it.queued() }).containsOnly(3L)
    }

    @Test
    fun replayRequiresTheWebhookId() {
        val params =
            WebhookReplayParams.builder()
                .from(OffsetDateTime.parse("2026-12-10T09:00:00Z"))
                .to(OffsetDateTime.parse("2026-12-10T10:00:00Z"))
                .status(WebhookReplayParams.Status.ALL)
                .build()

        assertThrows<IllegalStateException> { client.webhooks().replay(params) }
        assertThrows<IllegalStateException> { asyncClient.webhooks().replay(params) }
    }
}
