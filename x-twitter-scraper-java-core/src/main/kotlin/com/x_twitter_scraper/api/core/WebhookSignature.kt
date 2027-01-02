// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core

import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** Constant-time HMAC-SHA256 verification helper for Xquik webhook deliveries. */
object WebhookSignature {

    private const val HMAC_SHA256 = "HmacSHA256"
    private const val SHA256_PREFIX = "sha256="

    /**
     * Verifies `signatureHeader` (`sha256=<hex>` or bare `<hex>`) against raw `payload` bytes using
     * HMAC-SHA256 and constant-time comparison.
     */
    @JvmStatic
    fun verify(payload: ByteArray, signatureHeader: String?, secret: String?): Boolean {
        if (signatureHeader.isNullOrBlank() || secret.isNullOrBlank()) {
            return false
        }
        val expected = decodeSignatureHex(signatureHeader) ?: return false
        val actual = computeHmacSha256(payload, secret)
        return MessageDigest.isEqual(actual, expected)
    }

    /**
     * Verifies `signatureHeader` (`sha256=<hex>` or bare `<hex>`) against UTF-8 `payload` using
     * HMAC-SHA256 and constant-time comparison.
     */
    @JvmStatic
    fun verify(payload: String, signatureHeader: String?, secret: String?): Boolean =
        verify(payload.toByteArray(StandardCharsets.UTF_8), signatureHeader, secret)

    /**
     * Verifies `signatureHeader` against the signed Xquik webhook message
     * `"<timestamp>.<nonce>.<payload>"` using HMAC-SHA256 and constant-time comparison.
     */
    @JvmStatic
    fun verify(
        payload: ByteArray,
        signatureHeader: String?,
        secret: String?,
        timestamp: String,
        nonce: String,
    ): Boolean {
        val prefix = "$timestamp.$nonce.".toByteArray(StandardCharsets.UTF_8)
        val signed = ByteArray(prefix.size + payload.size)
        System.arraycopy(prefix, 0, signed, 0, prefix.size)
        System.arraycopy(payload, 0, signed, prefix.size, payload.size)
        return verify(signed, signatureHeader, secret)
    }

    /**
     * Verifies `signatureHeader` against the signed Xquik webhook message
     * `"<timestamp>.<nonce>.<payload>"` using HMAC-SHA256 and constant-time comparison.
     */
    @JvmStatic
    fun verify(
        payload: String,
        signatureHeader: String?,
        secret: String?,
        timestamp: String,
        nonce: String,
    ): Boolean =
        verify(
            payload.toByteArray(StandardCharsets.UTF_8),
            signatureHeader,
            secret,
            timestamp,
            nonce,
        )

    private fun computeHmacSha256(message: ByteArray, secret: String): ByteArray {
        val mac = Mac.getInstance(HMAC_SHA256)
        mac.init(SecretKeySpec(secret.toByteArray(StandardCharsets.UTF_8), HMAC_SHA256))
        return mac.doFinal(message)
    }

    private fun decodeSignatureHex(header: String): ByteArray? {
        val trimmed = header.trim()
        val hex =
            if (trimmed.regionMatches(0, SHA256_PREFIX, 0, SHA256_PREFIX.length, true)) {
                trimmed.substring(SHA256_PREFIX.length)
            } else {
                trimmed
            }
        if (hex.length != 64) {
            return null
        }
        val bytes = ByteArray(32)
        for (index in 0 until 32) {
            val high = Character.digit(hex[index * 2], 16)
            val low = Character.digit(hex[index * 2 + 1], 16)
            if (high < 0 || low < 0) {
                return null
            }
            bytes[index] = ((high shl 4) or low).toByte()
        }
        return bytes
    }
}
