// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core

import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

internal class WebhookSignatureTest {

    private fun sign(message: String, secret: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        mac.init(SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), "HmacSHA256"))
        val digest = mac.doFinal(message.toByteArray(StandardCharsets.UTF_8))
        val hex = StringBuilder(digest.size * 2)
        for (byte in digest) {
            hex.append(String.format("%02x", byte.toInt() and 0xff))
        }
        return hex.toString()
    }

    @Test
    fun verify_acceptsRawAndPrefixedValidSignatures() {
        val payload = "{\"id\":\"evt_1\",\"type\":\"tweet.new\"}"
        val payloadBytes = payload.toByteArray(StandardCharsets.UTF_8)
        val secret = "whsec_test_secret_123"
        val digest = sign(payload, secret)

        assertThat(WebhookSignature.verify(payload, "sha256=$digest", secret)).isTrue()
        assertThat(WebhookSignature.verify(payload, "  SHA256=${digest.uppercase()}  ", secret))
            .isTrue()
        assertThat(WebhookSignature.verify(payload, digest, secret)).isTrue()
        assertThat(WebhookSignature.verify(payloadBytes, "sha256=$digest", secret)).isTrue()
    }

    @Test
    fun verify_acceptsTimestampNonceSignedEnvelope() {
        val payload = "{\"id\":\"evt_2\"}"
        val payloadBytes = payload.toByteArray(StandardCharsets.UTF_8)
        val secret = "whsec_replay_secret"
        val timestamp = "1735689600"
        val nonce = "nonce_abc"
        val digest = sign("$timestamp.$nonce.$payload", secret)

        val stringOk = WebhookSignature.verify(payload, "sha256=$digest", secret, timestamp, nonce)
        val bytesOk = WebhookSignature.verify(payloadBytes, digest, secret, timestamp, nonce)
        val wrongNonce =
            WebhookSignature.verify(payload, "sha256=$digest", secret, timestamp, "wrong")

        assertThat(stringOk).isTrue()
        assertThat(bytesOk).isTrue()
        assertThat(wrongNonce).isFalse()
    }

    @Test
    fun verify_rejectsInvalidOrMalformedInputs() {
        val payload = "{\"id\":\"evt_3\"}"
        val secret = "whsec_test_secret"
        val digest = sign(payload, secret)
        val badLowNibble = "sha256=az${"0".repeat(62)}"

        assertThat(WebhookSignature.verify("{\"id\":\"evt_tampered\"}", "sha256=$digest", secret))
            .isFalse()
        assertThat(WebhookSignature.verify(payload, "sha256=$digest", "wrong_secret")).isFalse()
        assertThat(WebhookSignature.verify(payload, null, secret)).isFalse()
        assertThat(WebhookSignature.verify(payload, "   ", secret)).isFalse()
        assertThat(WebhookSignature.verify(payload, "sha256=$digest", null)).isFalse()
        assertThat(WebhookSignature.verify(payload, "sha256=$digest", "   ")).isFalse()
        assertThat(WebhookSignature.verify(payload, "sha256=short", secret)).isFalse()
        assertThat(WebhookSignature.verify(payload, "sha256=${"z".repeat(64)}", secret)).isFalse()
        assertThat(WebhookSignature.verify(payload, badLowNibble, secret)).isFalse()
    }
}
