// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.errors

import com.x_twitter_scraper.api.core.JsonMissing
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.http.Headers
import java.util.Optional
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

internal class PaymentRequiredExceptionTest {

    @Test
    fun builderAndChallengeHeaderAccessors() {
        val cause = IllegalStateException("billing")
        val headers =
            Headers.builder()
                .put("Payment-Required", "x402-primary")
                .put("X-Payment-Required", "x402-legacy")
                .put("WWW-Authenticate", "Payment realm=\"xquik\"")
                .build()
        val body = JsonValue.from(mapOf("error" to "payment_required"))

        val exception =
            PaymentRequiredException.builder()
                .headers(headers)
                .body(body)
                .cause(Optional.of(cause))
                .build()
        val rebuilt = exception.toBuilder().build()

        assertThat(exception.statusCode()).isEqualTo(402)
        assertThat(exception.headers()).isEqualTo(headers)
        assertThat(exception.body()).isEqualTo(body)
        assertThat(exception.cause).isSameAs(cause)
        assertThat(exception.message).contains("402:").contains("payment_required")
        assertThat(exception.paymentRequiredHeader()).contains("x402-primary")
        assertThat(exception.wwwAuthenticateHeader()).contains("Payment realm=\"xquik\"")
        assertThat(rebuilt.statusCode()).isEqualTo(402)
        assertThat(rebuilt.headers()).isEqualTo(headers)
        assertThat(rebuilt.body()).isEqualTo(body)
        assertThat(rebuilt.cause).isSameAs(cause)
    }

    @Test
    fun legacyHeaderFallbackAndMissingBodyMessage() {
        val legacyHeaders = Headers.builder().put("X-Payment-Required", "x402-legacy").build()
        val legacy =
            PaymentRequiredException.builder()
                .headers(legacyHeaders)
                .body(JsonMissing.of())
                .cause(null as Throwable?)
                .build()
        val empty =
            PaymentRequiredException.builder()
                .headers(Headers.builder().build())
                .body(JsonMissing.of())
                .build()

        assertThat(legacy.message).isEqualTo("402: Unknown")
        assertThat(legacy.paymentRequiredHeader()).contains("x402-legacy")
        assertThat(legacy.wwwAuthenticateHeader()).isEmpty()
        assertThat(empty.paymentRequiredHeader()).isEmpty()
        assertThat(empty.wwwAuthenticateHeader()).isEmpty()
    }
}
