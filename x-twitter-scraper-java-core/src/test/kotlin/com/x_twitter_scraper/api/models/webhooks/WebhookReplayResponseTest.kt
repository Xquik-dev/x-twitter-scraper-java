// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.webhooks

import com.fasterxml.jackson.module.kotlin.jacksonTypeRef
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class WebhookReplayResponseTest {

    @Test
    fun roundtrip() {
        val response =
            WebhookReplayResponse.builder()
                .queued(3L)
                .putAdditionalProperty("future", JsonValue.from("value"))
                .build()

        val roundtripped =
            jsonMapper()
                .readValue(
                    jsonMapper().writeValueAsString(response),
                    jacksonTypeRef<WebhookReplayResponse>(),
                )

        assertThat(roundtripped.validate().queued()).isEqualTo(3L)
        assertThat(roundtripped).isEqualTo(response)
        assertThat(roundtripped.hashCode()).isEqualTo(response.hashCode())
        assertThat(roundtripped.toString()).isEqualTo(response.toString())
        assertThat(roundtripped.toBuilder().build()).isEqualTo(response)
        assertThat(roundtripped.toBuilder().queued(4L).build()).isNotEqualTo(response)
    }

    @Test
    fun validateRejectsAMissingCount() {
        val response = jsonMapper().readValue("{}", jacksonTypeRef<WebhookReplayResponse>())

        assertThat(response.isValid()).isFalse()
        assertThrows<XTwitterScraperInvalidDataException> { response.queued() }
    }
}
