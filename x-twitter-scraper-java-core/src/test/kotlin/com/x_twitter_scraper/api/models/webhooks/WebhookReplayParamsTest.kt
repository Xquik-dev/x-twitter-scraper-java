// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.webhooks

import com.fasterxml.jackson.module.kotlin.jacksonTypeRef
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import com.x_twitter_scraper.api.models.EventType
import java.time.OffsetDateTime
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.junit.jupiter.params.provider.ValueSource

internal class WebhookReplayParamsTest {

    private val from = OffsetDateTime.parse("2026-12-10T09:00:00Z")
    private val to = OffsetDateTime.parse("2026-12-10T10:00:00Z")

    private fun required() =
        WebhookReplayParams.builder()
            .id("123")
            .from(from)
            .to(to)
            .status(WebhookReplayParams.Status.EXHAUSTED)

    @Test
    fun pathParams() {
        val params = required().build()

        assertThat(params.id()).contains("123")
        assertThat(params._pathParam(0)).isEqualTo("123")
        assertThat(params._pathParam(1)).isEmpty()
    }

    @Test
    fun bodySerializesTheSpecExample() {
        val params = required().addEventType(EventType.TWEET_NEW).build()

        assertThat(params.from()).isEqualTo(from)
        assertThat(params.to()).isEqualTo(to)
        assertThat(params.status()).isEqualTo(WebhookReplayParams.Status.EXHAUSTED)
        assertThat(params.eventTypes().get()).containsExactly(EventType.TWEET_NEW)
        assertThat(jsonMapper().readTree(jsonMapper().writeValueAsString(params._body())))
            .isEqualTo(
                jsonMapper()
                    .readTree(
                        """
                        {
                          "from": "2026-12-10T09:00:00Z",
                          "status": "exhausted",
                          "to": "2026-12-10T10:00:00Z",
                          "eventTypes": ["tweet.new"]
                        }
                        """
                            .trimIndent()
                    )
            )
    }

    @Test
    fun bodyOmitsMissingEventTypes() {
        val body = required().build()._body()

        assertThat(body.eventTypes()).isEmpty()
        assertThat(jsonMapper().writeValueAsString(body)).doesNotContain("eventTypes")
    }

    @Test
    fun bodyRoundtrip() {
        val body =
            required()
                .eventTypes(listOf(EventType.TWEET_NEW, EventType.TWEET_REPLY))
                .putAdditionalBodyProperty("future", JsonValue.from("value"))
                .build()
                ._body()

        val roundtripped =
            jsonMapper()
                .readValue(
                    jsonMapper().writeValueAsString(body),
                    jacksonTypeRef<WebhookReplayParams.Body>(),
                )

        assertThat(roundtripped.validate()).isEqualTo(body)
        assertThat(roundtripped.isValid()).isTrue()
        assertThat(roundtripped.hashCode()).isEqualTo(body.hashCode())
        assertThat(roundtripped.toString()).isEqualTo(body.toString())
        assertThat(roundtripped.toBuilder().build()).isEqualTo(body)
        assertThat(roundtripped._additionalProperties())
            .containsEntry("future", JsonValue.from("value"))
    }

    @Test
    fun toBuilderKeepsEveryPart() {
        val params =
            required()
                .addEventType(EventType.TWEET_NEW)
                .putAdditionalHeader("X-Test", "header")
                .putAdditionalQueryParam("test", "query")
                .build()

        val copy = params.toBuilder().build()

        assertThat(copy).isEqualTo(params)
        assertThat(copy.hashCode()).isEqualTo(params.hashCode())
        assertThat(copy.toString()).isEqualTo(params.toString())
        assertThat(copy._headers().values("X-Test")).containsExactly("header")
        assertThat(copy._queryParams().values("test")).containsExactly("query")
        assertThat(params.toBuilder().id("456").build()).isNotEqualTo(params)
    }

    @ParameterizedTest
    @ValueSource(strings = ["from", "to", "status"])
    fun buildRequiresTheWindowAndStatus(missing: String) {
        val builder = WebhookReplayParams.builder().id("123")
        if (missing != "from") builder.from(from)
        if (missing != "to") builder.to(to)
        if (missing != "status") builder.status(WebhookReplayParams.Status.ALL)

        val e = assertThrows<IllegalStateException> { builder.build() }

        assertThat(e).hasMessage("`$missing` is required, but was not set")
    }

    @ParameterizedTest
    @CsvSource("exhausted,EXHAUSTED", "delivered,DELIVERED", "all,ALL")
    fun statusReadsEveryKnownValue(wire: String, name: String) {
        val status = WebhookReplayParams.Status.of(wire)

        assertThat(status.known()).isEqualTo(WebhookReplayParams.Status.Known.valueOf(name))
        assertThat(status.value()).isEqualTo(WebhookReplayParams.Status.Value.valueOf(name))
        assertThat(status.asString()).isEqualTo(wire)
        assertThat(status.isValid()).isTrue()
    }

    @Test
    fun statusKeepsAnUnknownValue() {
        val status = WebhookReplayParams.Status.of("queued")

        assertThat(status.value()).isEqualTo(WebhookReplayParams.Status.Value._UNKNOWN)
        assertThat(status.asString()).isEqualTo("queued")
        assertThat(status.isValid()).isFalse()
        assertThrows<XTwitterScraperInvalidDataException> { status.known() }
    }
}
