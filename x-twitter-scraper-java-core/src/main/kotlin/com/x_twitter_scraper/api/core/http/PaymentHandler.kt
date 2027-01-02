// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core.http

import java.util.Collections
import java.util.Optional
import java.util.concurrent.CompletableFuture

/** Challenge context passed to a payment handler when an API call returns HTTP 402. */
class PaymentChallenge(
    private val request: HttpRequest,
    private val statusCode: Int,
    private val headers: Headers,
    private val body: ByteArray,
    private val maxUsdPerCall: Double?,
) {

    /** Original HTTP request that triggered HTTP 402. */
    fun request(): HttpRequest = request

    /** HTTP status code returned by the server. */
    fun statusCode(): Int = statusCode

    /** Response headers from the HTTP 402 challenge. */
    fun headers(): Headers = headers

    /** Raw response body bytes from the HTTP 402 challenge. */
    fun body(): ByteArray = body.clone()

    /** Optional per-call USD spend cap configured on the client. */
    fun maxUsdPerCall(): Optional<Double> = Optional.ofNullable(maxUsdPerCall)
}

/** Payment authorization headers returned by a payment handler to retry an HTTP 402 request. */
class PaymentAuthorization(headers: Map<String, String>) {

    private val headers: Map<String, String> = Collections.unmodifiableMap(LinkedHashMap(headers))

    /** Headers to attach to the retried request. */
    fun headers(): Map<String, String> = headers

    companion object {

        /** Creates a payment authorization carrying a single HTTP header. */
        @JvmStatic
        fun ofHeader(name: String, value: String): PaymentAuthorization =
            PaymentAuthorization(Collections.singletonMap(name, value))
    }
}

/** Synchronous hook invoked when the API returns HTTP 402 Payment Required. */
@FunctionalInterface
fun interface PaymentHandler {

    /**
     * Authorizes a single retry of the challenged request, or returns `null` to surface
     * [com.x_twitter_scraper.api.errors.PaymentRequiredException].
     */
    fun authorize(challenge: PaymentChallenge): PaymentAuthorization?
}

/** Asynchronous hook invoked when the API returns HTTP 402 Payment Required. */
@FunctionalInterface
fun interface AsyncPaymentHandler {

    /**
     * Asynchronously authorizes a single retry of the challenged request, or completes with `null`
     * to surface [com.x_twitter_scraper.api.errors.PaymentRequiredException].
     */
    fun authorizeAsync(challenge: PaymentChallenge): CompletableFuture<PaymentAuthorization?>
}
