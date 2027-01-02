// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.errors

import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.checkRequired
import com.x_twitter_scraper.api.core.http.Headers
import com.x_twitter_scraper.api.core.jsonMapper
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

/** Exception thrown when the API responds with HTTP 402 Payment Required. */
class PaymentRequiredException
private constructor(private val headers: Headers, private val body: JsonValue, cause: Throwable?) :
    XTwitterScraperServiceException(
        "402: ${if (body.isMissing()) "Unknown" else jsonMapper().writeValueAsString(body)}",
        cause,
    ) {

    override fun statusCode(): Int = 402

    override fun headers(): Headers = headers

    override fun body(): JsonValue = body

    /**
     * Returns the first `Payment-Required` or `X-Payment-Required` response header when present.
     */
    fun paymentRequiredHeader(): Optional<String> =
        Optional.ofNullable(
            headers.values("Payment-Required").firstOrNull()
                ?: headers.values("X-Payment-Required").firstOrNull()
        )

    /** Returns the first `WWW-Authenticate` response header when present. */
    fun wwwAuthenticateHeader(): Optional<String> =
        Optional.ofNullable(headers.values("WWW-Authenticate").firstOrNull())

    fun toBuilder() = Builder().from(this)

    companion object {

        /**
         * Returns a mutable builder for constructing an instance of [PaymentRequiredException].
         *
         * The following fields are required:
         * ```java
         * .headers()
         * .body()
         * ```
         */
        @JvmStatic fun builder() = Builder()
    }

    /** A builder for [PaymentRequiredException]. */
    class Builder internal constructor() {

        private var headers: Headers? = null
        private var body: JsonValue? = null
        private var cause: Throwable? = null

        @JvmSynthetic
        internal fun from(paymentRequiredException: PaymentRequiredException) = apply {
            headers = paymentRequiredException.headers
            body = paymentRequiredException.body
            cause = paymentRequiredException.cause
        }

        fun headers(headers: Headers) = apply { this.headers = headers }

        fun body(body: JsonValue) = apply { this.body = body }

        fun cause(cause: Throwable?) = apply { this.cause = cause }

        /** Alias for calling [Builder.cause] with `cause.orElse(null)`. */
        fun cause(cause: Optional<Throwable>) = cause(cause.getOrNull())

        /**
         * Returns an immutable instance of [PaymentRequiredException].
         *
         * Further updates to this [Builder] will not mutate the returned instance.
         *
         * The following fields are required:
         * ```java
         * .headers()
         * .body()
         * ```
         *
         * @throws IllegalStateException if any required field is unset.
         */
        fun build(): PaymentRequiredException =
            PaymentRequiredException(
                checkRequired("headers", headers),
                checkRequired("body", body),
                cause,
            )
    }
}
