// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.compose

import com.fasterxml.jackson.annotation.JsonAnyGetter
import com.fasterxml.jackson.annotation.JsonAnySetter
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.fasterxml.jackson.core.JsonGenerator
import com.fasterxml.jackson.core.ObjectCodec
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.SerializerProvider
import com.fasterxml.jackson.databind.annotation.JsonDeserialize
import com.fasterxml.jackson.databind.annotation.JsonSerialize
import com.fasterxml.jackson.module.kotlin.jacksonTypeRef
import com.x_twitter_scraper.api.core.BaseDeserializer
import com.x_twitter_scraper.api.core.BaseSerializer
import com.x_twitter_scraper.api.core.Enum
import com.x_twitter_scraper.api.core.ExcludeMissing
import com.x_twitter_scraper.api.core.JsonField
import com.x_twitter_scraper.api.core.JsonMissing
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.Params
import com.x_twitter_scraper.api.core.allMaxBy
import com.x_twitter_scraper.api.core.checkRequired
import com.x_twitter_scraper.api.core.getOrThrow
import com.x_twitter_scraper.api.core.http.Headers
import com.x_twitter_scraper.api.core.http.QueryParams
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import java.util.Collections
import java.util.Objects
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

/**
 * Compose and refine posts with facts from xai-org/x-algorithm. The score step checks text. It
 * never predicts reach or engagement.
 *
 * Use reply or quote with targetText or a saved tweetId. Compose checks your gallery and monitor
 * events first and never fetches from X. Use humanize to rewrite a draft. Use thread for 2 to 7
 * posts or hooks for 3 to 5 openings. Use generate, or set generate to true on compose or refine,
 * to request drafts. Otherwise compose and refine return free guidance.
 *
 * Compose, generate and refine drop failing drafts and return the rest. Reply, quote, humanize,
 * thread and hooks return every post or none. A request costs 1 credit if you receive any drafts.
 * If no draft passes or the service fails, drafts is empty and free.
 */
class ComposeCreateParams
private constructor(
    private val body: Body,
    private val additionalHeaders: Headers,
    private val additionalQueryParams: QueryParams,
) : Params {

    fun body(): Body = body

    /** Additional headers to send with the request. */
    fun _additionalHeaders(): Headers = additionalHeaders

    /** Additional query param to send with the request. */
    fun _additionalQueryParams(): QueryParams = additionalQueryParams

    fun toBuilder() = Builder().from(this)

    companion object {

        /**
         * Returns a mutable builder for constructing an instance of [ComposeCreateParams].
         *
         * The following fields are required:
         * ```java
         * .body()
         * ```
         */
        @JvmStatic fun builder() = Builder()
    }

    /** A builder for [ComposeCreateParams]. */
    class Builder internal constructor() {

        private var body: Body? = null
        private var additionalHeaders: Headers.Builder = Headers.builder()
        private var additionalQueryParams: QueryParams.Builder = QueryParams.builder()

        @JvmSynthetic
        internal fun from(composeCreateParams: ComposeCreateParams) = apply {
            body = composeCreateParams.body
            additionalHeaders = composeCreateParams.additionalHeaders.toBuilder()
            additionalQueryParams = composeCreateParams.additionalQueryParams.toBuilder()
        }

        fun body(body: Body) = apply { this.body = body }

        /** Alias for calling [body] with `Body.ofComposePrepareRequest(composePrepareRequest)`. */
        fun body(composePrepareRequest: Body.ComposePrepareRequest) =
            body(Body.ofComposePrepareRequest(composePrepareRequest))

        /** Alias for calling [body] with `Body.ofComposeRefineRequest(composeRefineRequest)`. */
        fun body(composeRefineRequest: Body.ComposeRefineRequest) =
            body(Body.ofComposeRefineRequest(composeRefineRequest))

        /** Alias for calling [body] with `Body.ofComposeScoreRequest(composeScoreRequest)`. */
        fun body(composeScoreRequest: Body.ComposeScoreRequest) =
            body(Body.ofComposeScoreRequest(composeScoreRequest))

        /**
         * Alias for calling [body] with
         * `Body.ofComposeTargetTextRequest(composeTargetTextRequest)`.
         */
        fun body(composeTargetTextRequest: Body.ComposeTargetTextRequest) =
            body(Body.ofComposeTargetTextRequest(composeTargetTextRequest))

        /**
         * Alias for calling [body] with `Body.ofComposeTargetIdRequest(composeTargetIdRequest)`.
         */
        fun body(composeTargetIdRequest: Body.ComposeTargetIdRequest) =
            body(Body.ofComposeTargetIdRequest(composeTargetIdRequest))

        /**
         * Alias for calling [body] with `Body.ofComposeHumanizeRequest(composeHumanizeRequest)`.
         */
        fun body(composeHumanizeRequest: Body.ComposeHumanizeRequest) =
            body(Body.ofComposeHumanizeRequest(composeHumanizeRequest))

        /** Alias for calling [body] with `Body.ofComposeThreadRequest(composeThreadRequest)`. */
        fun body(composeThreadRequest: Body.ComposeThreadRequest) =
            body(Body.ofComposeThreadRequest(composeThreadRequest))

        /** Alias for calling [body] with `Body.ofComposeHooksRequest(composeHooksRequest)`. */
        fun body(composeHooksRequest: Body.ComposeHooksRequest) =
            body(Body.ofComposeHooksRequest(composeHooksRequest))

        fun additionalHeaders(additionalHeaders: Headers) = apply {
            this.additionalHeaders.clear()
            putAllAdditionalHeaders(additionalHeaders)
        }

        fun additionalHeaders(additionalHeaders: Map<String, Iterable<String>>) = apply {
            this.additionalHeaders.clear()
            putAllAdditionalHeaders(additionalHeaders)
        }

        fun putAdditionalHeader(name: String, value: String) = apply {
            additionalHeaders.put(name, value)
        }

        fun putAdditionalHeaders(name: String, values: Iterable<String>) = apply {
            additionalHeaders.put(name, values)
        }

        fun putAllAdditionalHeaders(additionalHeaders: Headers) = apply {
            this.additionalHeaders.putAll(additionalHeaders)
        }

        fun putAllAdditionalHeaders(additionalHeaders: Map<String, Iterable<String>>) = apply {
            this.additionalHeaders.putAll(additionalHeaders)
        }

        fun replaceAdditionalHeaders(name: String, value: String) = apply {
            additionalHeaders.replace(name, value)
        }

        fun replaceAdditionalHeaders(name: String, values: Iterable<String>) = apply {
            additionalHeaders.replace(name, values)
        }

        fun replaceAllAdditionalHeaders(additionalHeaders: Headers) = apply {
            this.additionalHeaders.replaceAll(additionalHeaders)
        }

        fun replaceAllAdditionalHeaders(additionalHeaders: Map<String, Iterable<String>>) = apply {
            this.additionalHeaders.replaceAll(additionalHeaders)
        }

        fun removeAdditionalHeaders(name: String) = apply { additionalHeaders.remove(name) }

        fun removeAllAdditionalHeaders(names: Set<String>) = apply {
            additionalHeaders.removeAll(names)
        }

        fun additionalQueryParams(additionalQueryParams: QueryParams) = apply {
            this.additionalQueryParams.clear()
            putAllAdditionalQueryParams(additionalQueryParams)
        }

        fun additionalQueryParams(additionalQueryParams: Map<String, Iterable<String>>) = apply {
            this.additionalQueryParams.clear()
            putAllAdditionalQueryParams(additionalQueryParams)
        }

        fun putAdditionalQueryParam(key: String, value: String) = apply {
            additionalQueryParams.put(key, value)
        }

        fun putAdditionalQueryParams(key: String, values: Iterable<String>) = apply {
            additionalQueryParams.put(key, values)
        }

        fun putAllAdditionalQueryParams(additionalQueryParams: QueryParams) = apply {
            this.additionalQueryParams.putAll(additionalQueryParams)
        }

        fun putAllAdditionalQueryParams(additionalQueryParams: Map<String, Iterable<String>>) =
            apply {
                this.additionalQueryParams.putAll(additionalQueryParams)
            }

        fun replaceAdditionalQueryParams(key: String, value: String) = apply {
            additionalQueryParams.replace(key, value)
        }

        fun replaceAdditionalQueryParams(key: String, values: Iterable<String>) = apply {
            additionalQueryParams.replace(key, values)
        }

        fun replaceAllAdditionalQueryParams(additionalQueryParams: QueryParams) = apply {
            this.additionalQueryParams.replaceAll(additionalQueryParams)
        }

        fun replaceAllAdditionalQueryParams(additionalQueryParams: Map<String, Iterable<String>>) =
            apply {
                this.additionalQueryParams.replaceAll(additionalQueryParams)
            }

        fun removeAdditionalQueryParams(key: String) = apply { additionalQueryParams.remove(key) }

        fun removeAllAdditionalQueryParams(keys: Set<String>) = apply {
            additionalQueryParams.removeAll(keys)
        }

        /**
         * Returns an immutable instance of [ComposeCreateParams].
         *
         * Further updates to this [Builder] will not mutate the returned instance.
         *
         * The following fields are required:
         * ```java
         * .body()
         * ```
         *
         * @throws IllegalStateException if any required field is unset.
         */
        fun build(): ComposeCreateParams =
            ComposeCreateParams(
                checkRequired("body", body),
                additionalHeaders.build(),
                additionalQueryParams.build(),
            )
    }

    fun _body(): Body = body

    override fun _headers(): Headers = additionalHeaders

    override fun _queryParams(): QueryParams = additionalQueryParams

    @JsonDeserialize(using = Body.Deserializer::class)
    @JsonSerialize(using = Body.Serializer::class)
    class Body
    private constructor(
        private val composePrepareRequest: ComposePrepareRequest? = null,
        private val composeRefineRequest: ComposeRefineRequest? = null,
        private val composeScoreRequest: ComposeScoreRequest? = null,
        private val composeTargetTextRequest: ComposeTargetTextRequest? = null,
        private val composeTargetIdRequest: ComposeTargetIdRequest? = null,
        private val composeHumanizeRequest: ComposeHumanizeRequest? = null,
        private val composeThreadRequest: ComposeThreadRequest? = null,
        private val composeHooksRequest: ComposeHooksRequest? = null,
        private val _json: JsonValue? = null,
    ) {

        fun composePrepareRequest(): Optional<ComposePrepareRequest> =
            Optional.ofNullable(composePrepareRequest)

        fun composeRefineRequest(): Optional<ComposeRefineRequest> =
            Optional.ofNullable(composeRefineRequest)

        fun composeScoreRequest(): Optional<ComposeScoreRequest> =
            Optional.ofNullable(composeScoreRequest)

        fun composeTargetTextRequest(): Optional<ComposeTargetTextRequest> =
            Optional.ofNullable(composeTargetTextRequest)

        fun composeTargetIdRequest(): Optional<ComposeTargetIdRequest> =
            Optional.ofNullable(composeTargetIdRequest)

        fun composeHumanizeRequest(): Optional<ComposeHumanizeRequest> =
            Optional.ofNullable(composeHumanizeRequest)

        fun composeThreadRequest(): Optional<ComposeThreadRequest> =
            Optional.ofNullable(composeThreadRequest)

        fun composeHooksRequest(): Optional<ComposeHooksRequest> =
            Optional.ofNullable(composeHooksRequest)

        fun isComposePrepareRequest(): Boolean = composePrepareRequest != null

        fun isComposeRefineRequest(): Boolean = composeRefineRequest != null

        fun isComposeScoreRequest(): Boolean = composeScoreRequest != null

        fun isComposeTargetTextRequest(): Boolean = composeTargetTextRequest != null

        fun isComposeTargetIdRequest(): Boolean = composeTargetIdRequest != null

        fun isComposeHumanizeRequest(): Boolean = composeHumanizeRequest != null

        fun isComposeThreadRequest(): Boolean = composeThreadRequest != null

        fun isComposeHooksRequest(): Boolean = composeHooksRequest != null

        fun asComposePrepareRequest(): ComposePrepareRequest =
            composePrepareRequest.getOrThrow("composePrepareRequest")

        fun asComposeRefineRequest(): ComposeRefineRequest =
            composeRefineRequest.getOrThrow("composeRefineRequest")

        fun asComposeScoreRequest(): ComposeScoreRequest =
            composeScoreRequest.getOrThrow("composeScoreRequest")

        fun asComposeTargetTextRequest(): ComposeTargetTextRequest =
            composeTargetTextRequest.getOrThrow("composeTargetTextRequest")

        fun asComposeTargetIdRequest(): ComposeTargetIdRequest =
            composeTargetIdRequest.getOrThrow("composeTargetIdRequest")

        fun asComposeHumanizeRequest(): ComposeHumanizeRequest =
            composeHumanizeRequest.getOrThrow("composeHumanizeRequest")

        fun asComposeThreadRequest(): ComposeThreadRequest =
            composeThreadRequest.getOrThrow("composeThreadRequest")

        fun asComposeHooksRequest(): ComposeHooksRequest =
            composeHooksRequest.getOrThrow("composeHooksRequest")

        fun _json(): Optional<JsonValue> = Optional.ofNullable(_json)

        /**
         * Maps this instance's current variant to a value of type [T] using the given [visitor].
         *
         * @throws XTwitterScraperInvalidDataException if [Visitor.unknown] is not overridden in
         *   [visitor] and the current variant is unknown.
         */
        fun <T> accept(visitor: Visitor<T>): T =
            when {
                composePrepareRequest != null ->
                    visitor.visitComposePrepareRequest(composePrepareRequest)
                composeRefineRequest != null ->
                    visitor.visitComposeRefineRequest(composeRefineRequest)
                composeScoreRequest != null -> visitor.visitComposeScoreRequest(composeScoreRequest)
                composeTargetTextRequest != null ->
                    visitor.visitComposeTargetTextRequest(composeTargetTextRequest)
                composeTargetIdRequest != null ->
                    visitor.visitComposeTargetIdRequest(composeTargetIdRequest)
                composeHumanizeRequest != null ->
                    visitor.visitComposeHumanizeRequest(composeHumanizeRequest)
                composeThreadRequest != null ->
                    visitor.visitComposeThreadRequest(composeThreadRequest)
                composeHooksRequest != null -> visitor.visitComposeHooksRequest(composeHooksRequest)
                else -> visitor.unknown(_json)
            }

        private var validated: Boolean = false

        /**
         * Validates that the types of all values in this object match their expected types
         * recursively.
         *
         * This method is _not_ forwards compatible with new types from the API for existing fields.
         *
         * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
         *   match its expected type.
         */
        fun validate(): Body = apply {
            if (validated) {
                return@apply
            }

            accept(
                object : Visitor<Unit> {
                    override fun visitComposePrepareRequest(
                        composePrepareRequest: ComposePrepareRequest
                    ) {
                        composePrepareRequest.validate()
                    }

                    override fun visitComposeRefineRequest(
                        composeRefineRequest: ComposeRefineRequest
                    ) {
                        composeRefineRequest.validate()
                    }

                    override fun visitComposeScoreRequest(
                        composeScoreRequest: ComposeScoreRequest
                    ) {
                        composeScoreRequest.validate()
                    }

                    override fun visitComposeTargetTextRequest(
                        composeTargetTextRequest: ComposeTargetTextRequest
                    ) {
                        composeTargetTextRequest.validate()
                    }

                    override fun visitComposeTargetIdRequest(
                        composeTargetIdRequest: ComposeTargetIdRequest
                    ) {
                        composeTargetIdRequest.validate()
                    }

                    override fun visitComposeHumanizeRequest(
                        composeHumanizeRequest: ComposeHumanizeRequest
                    ) {
                        composeHumanizeRequest.validate()
                    }

                    override fun visitComposeThreadRequest(
                        composeThreadRequest: ComposeThreadRequest
                    ) {
                        composeThreadRequest.validate()
                    }

                    override fun visitComposeHooksRequest(
                        composeHooksRequest: ComposeHooksRequest
                    ) {
                        composeHooksRequest.validate()
                    }
                }
            )
            validated = true
        }

        fun isValid(): Boolean =
            try {
                validate()
                true
            } catch (e: XTwitterScraperInvalidDataException) {
                false
            }

        @JvmSynthetic
        internal fun validity(): Int =
            accept(
                object : Visitor<Int> {
                    override fun visitComposePrepareRequest(
                        composePrepareRequest: ComposePrepareRequest
                    ) = composePrepareRequest.validity()

                    override fun visitComposeRefineRequest(
                        composeRefineRequest: ComposeRefineRequest
                    ) = composeRefineRequest.validity()

                    override fun visitComposeScoreRequest(
                        composeScoreRequest: ComposeScoreRequest
                    ) = composeScoreRequest.validity()

                    override fun visitComposeTargetTextRequest(
                        composeTargetTextRequest: ComposeTargetTextRequest
                    ) = composeTargetTextRequest.validity()

                    override fun visitComposeTargetIdRequest(
                        composeTargetIdRequest: ComposeTargetIdRequest
                    ) = composeTargetIdRequest.validity()

                    override fun visitComposeHumanizeRequest(
                        composeHumanizeRequest: ComposeHumanizeRequest
                    ) = composeHumanizeRequest.validity()

                    override fun visitComposeThreadRequest(
                        composeThreadRequest: ComposeThreadRequest
                    ) = composeThreadRequest.validity()

                    override fun visitComposeHooksRequest(
                        composeHooksRequest: ComposeHooksRequest
                    ) = composeHooksRequest.validity()

                    override fun unknown(json: JsonValue?) = 0
                }
            )

        override fun equals(other: Any?): Boolean {
            if (this === other) {
                return true
            }

            return other is Body &&
                composePrepareRequest == other.composePrepareRequest &&
                composeRefineRequest == other.composeRefineRequest &&
                composeScoreRequest == other.composeScoreRequest &&
                composeTargetTextRequest == other.composeTargetTextRequest &&
                composeTargetIdRequest == other.composeTargetIdRequest &&
                composeHumanizeRequest == other.composeHumanizeRequest &&
                composeThreadRequest == other.composeThreadRequest &&
                composeHooksRequest == other.composeHooksRequest
        }

        override fun hashCode(): Int =
            Objects.hash(
                composePrepareRequest,
                composeRefineRequest,
                composeScoreRequest,
                composeTargetTextRequest,
                composeTargetIdRequest,
                composeHumanizeRequest,
                composeThreadRequest,
                composeHooksRequest,
            )

        override fun toString(): String =
            when {
                composePrepareRequest != null ->
                    "Body{composePrepareRequest=$composePrepareRequest}"
                composeRefineRequest != null -> "Body{composeRefineRequest=$composeRefineRequest}"
                composeScoreRequest != null -> "Body{composeScoreRequest=$composeScoreRequest}"
                composeTargetTextRequest != null ->
                    "Body{composeTargetTextRequest=$composeTargetTextRequest}"
                composeTargetIdRequest != null ->
                    "Body{composeTargetIdRequest=$composeTargetIdRequest}"
                composeHumanizeRequest != null ->
                    "Body{composeHumanizeRequest=$composeHumanizeRequest}"
                composeThreadRequest != null -> "Body{composeThreadRequest=$composeThreadRequest}"
                composeHooksRequest != null -> "Body{composeHooksRequest=$composeHooksRequest}"
                _json != null -> "Body{_unknown=$_json}"
                else -> throw IllegalStateException("Invalid Body")
            }

        companion object {

            @JvmStatic
            fun ofComposePrepareRequest(composePrepareRequest: ComposePrepareRequest) =
                Body(composePrepareRequest = composePrepareRequest)

            @JvmStatic
            fun ofComposeRefineRequest(composeRefineRequest: ComposeRefineRequest) =
                Body(composeRefineRequest = composeRefineRequest)

            @JvmStatic
            fun ofComposeScoreRequest(composeScoreRequest: ComposeScoreRequest) =
                Body(composeScoreRequest = composeScoreRequest)

            @JvmStatic
            fun ofComposeTargetTextRequest(composeTargetTextRequest: ComposeTargetTextRequest) =
                Body(composeTargetTextRequest = composeTargetTextRequest)

            @JvmStatic
            fun ofComposeTargetIdRequest(composeTargetIdRequest: ComposeTargetIdRequest) =
                Body(composeTargetIdRequest = composeTargetIdRequest)

            @JvmStatic
            fun ofComposeHumanizeRequest(composeHumanizeRequest: ComposeHumanizeRequest) =
                Body(composeHumanizeRequest = composeHumanizeRequest)

            @JvmStatic
            fun ofComposeThreadRequest(composeThreadRequest: ComposeThreadRequest) =
                Body(composeThreadRequest = composeThreadRequest)

            @JvmStatic
            fun ofComposeHooksRequest(composeHooksRequest: ComposeHooksRequest) =
                Body(composeHooksRequest = composeHooksRequest)
        }

        /** An interface that defines how to map each variant of [Body] to a value of type [T]. */
        interface Visitor<out T> {

            fun visitComposePrepareRequest(composePrepareRequest: ComposePrepareRequest): T

            fun visitComposeRefineRequest(composeRefineRequest: ComposeRefineRequest): T

            fun visitComposeScoreRequest(composeScoreRequest: ComposeScoreRequest): T

            /**
             * Draft a reply or quote from the text of a post.
             *
             * The default implementation calls [unknown], so a visitor written before this variant
             * still compiles.
             */
            fun visitComposeTargetTextRequest(
                composeTargetTextRequest: ComposeTargetTextRequest
            ): T = unknown(JsonValue.from(composeTargetTextRequest))

            /**
             * Reply to or quote a post from your gallery or monitor events.
             *
             * The default implementation calls [unknown], so a visitor written before this variant
             * still compiles.
             */
            fun visitComposeTargetIdRequest(composeTargetIdRequest: ComposeTargetIdRequest): T =
                unknown(JsonValue.from(composeTargetIdRequest))

            /**
             * Rewrite a draft and compare its scores before and after.
             *
             * The default implementation calls [unknown], so a visitor written before this variant
             * still compiles.
             */
            fun visitComposeHumanizeRequest(composeHumanizeRequest: ComposeHumanizeRequest): T =
                unknown(JsonValue.from(composeHumanizeRequest))

            /**
             * Turn a topic into a sequence of connected posts.
             *
             * The default implementation calls [unknown], so a visitor written before this variant
             * still compiles.
             */
            fun visitComposeThreadRequest(composeThreadRequest: ComposeThreadRequest): T =
                unknown(JsonValue.from(composeThreadRequest))

            /**
             * Write several opening lines for the same topic.
             *
             * The default implementation calls [unknown], so a visitor written before this variant
             * still compiles.
             */
            fun visitComposeHooksRequest(composeHooksRequest: ComposeHooksRequest): T =
                unknown(JsonValue.from(composeHooksRequest))

            /**
             * Maps an unknown variant of [Body] to a value of type [T].
             *
             * An instance of [Body] can contain an unknown variant if it was deserialized from data
             * that doesn't match any known variant.
             *
             * @throws XTwitterScraperInvalidDataException in the default implementation.
             */
            fun unknown(json: JsonValue?): T {
                throw XTwitterScraperInvalidDataException("Unknown Body: $json")
            }
        }

        internal class Deserializer : BaseDeserializer<Body>(Body::class) {

            override fun ObjectCodec.deserialize(node: JsonNode): Body {
                val json = JsonValue.fromJsonNode(node)

                val bestMatches =
                    sequenceOf(
                            tryDeserialize(node, jacksonTypeRef<ComposePrepareRequest>())?.let {
                                Body(composePrepareRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeRefineRequest>())?.let {
                                Body(composeRefineRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeScoreRequest>())?.let {
                                Body(composeScoreRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeTargetTextRequest>())?.let {
                                Body(composeTargetTextRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeTargetIdRequest>())?.let {
                                Body(composeTargetIdRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeHumanizeRequest>())?.let {
                                Body(composeHumanizeRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeThreadRequest>())?.let {
                                Body(composeThreadRequest = it, _json = json)
                            },
                            tryDeserialize(node, jacksonTypeRef<ComposeHooksRequest>())?.let {
                                Body(composeHooksRequest = it, _json = json)
                            },
                        )
                        .filterNotNull()
                        .allMaxBy { it.validity() }
                        .toList()
                return when (bestMatches.size) {
                    0 -> Body(_json = json)
                    1 -> bestMatches.single()
                    else -> bestMatches.firstOrNull { it.isValid() } ?: bestMatches.first()
                }
            }
        }

        internal class Serializer : BaseSerializer<Body>(Body::class) {

            override fun serialize(
                value: Body,
                generator: JsonGenerator,
                provider: SerializerProvider,
            ) {
                when {
                    value.composePrepareRequest != null ->
                        generator.writeObject(value.composePrepareRequest)
                    value.composeRefineRequest != null ->
                        generator.writeObject(value.composeRefineRequest)
                    value.composeScoreRequest != null ->
                        generator.writeObject(value.composeScoreRequest)
                    value.composeTargetTextRequest != null ->
                        generator.writeObject(value.composeTargetTextRequest)
                    value.composeTargetIdRequest != null ->
                        generator.writeObject(value.composeTargetIdRequest)
                    value.composeHumanizeRequest != null ->
                        generator.writeObject(value.composeHumanizeRequest)
                    value.composeThreadRequest != null ->
                        generator.writeObject(value.composeThreadRequest)
                    value.composeHooksRequest != null ->
                        generator.writeObject(value.composeHooksRequest)
                    value._json != null -> generator.writeObject(value._json)
                    else -> throw IllegalStateException("Invalid Body")
                }
            }
        }

        class ComposePrepareRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val step: JsonValue,
            private val topic: JsonField<String>,
            private val goal: JsonField<Goal>,
            private val styleUsername: JsonField<String>,
            private val candidateCount: JsonField<Long>,
            private val generate: JsonField<Boolean>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("step") @ExcludeMissing step: JsonValue = JsonMissing.of(),
                @JsonProperty("topic") @ExcludeMissing topic: JsonField<String> = JsonMissing.of(),
                @JsonProperty("goal") @ExcludeMissing goal: JsonField<Goal> = JsonMissing.of(),
                @JsonProperty("styleUsername")
                @ExcludeMissing
                styleUsername: JsonField<String> = JsonMissing.of(),
                @JsonProperty("candidateCount")
                @ExcludeMissing
                candidateCount: JsonField<Long> = JsonMissing.of(),
                @JsonProperty("generate")
                @ExcludeMissing
                generate: JsonField<Boolean> = JsonMissing.of(),
            ) : this(step, topic, goal, styleUsername, candidateCount, generate, mutableMapOf())

            /**
             * Use compose for guidance or generate to always request drafts.
             *
             * @throws XTwitterScraperInvalidDataException if the step is not a string.
             */
            fun step(): Step =
                step
                    .asString()
                    .map { Step.of(it) }
                    .orElseThrow {
                        XTwitterScraperInvalidDataException("'step' is invalid, received $step")
                    }

            /**
             * Subject for the post.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun topic(): String = topic.getRequired("topic")

            /**
             * Editorial goal used to order the rules and questions.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun goal(): Optional<Goal> = goal.getOptional("goal")

            /**
             * Username from a style analysis saved to this account.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun styleUsername(): Optional<String> = styleUsername.getOptional("styleUsername")

            /**
             * Maximum number of drafts to return, from 1 to 8. The default is 4. You may receive
             * fewer, since drafts that fail a check are left out.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun candidateCount(): Optional<Long> = candidateCount.getOptional("candidateCount")

            /**
             * Set to true with compose to request drafts. The generate step always requests drafts.
             * Costs 1 credit if any draft passes, or 0 if all fail.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun generate(): Optional<Boolean> = generate.getOptional("generate")

            /**
             * Returns the raw JSON value of [step].
             *
             * Unlike [step], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonValue = step

            /**
             * Returns the raw JSON value of [topic].
             *
             * Unlike [topic], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("topic") @ExcludeMissing fun _topic(): JsonField<String> = topic

            /**
             * Returns the raw JSON value of [goal].
             *
             * Unlike [goal], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("goal") @ExcludeMissing fun _goal(): JsonField<Goal> = goal

            /**
             * Returns the raw JSON value of [styleUsername].
             *
             * Unlike [styleUsername], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("styleUsername")
            @ExcludeMissing
            fun _styleUsername(): JsonField<String> = styleUsername

            /**
             * Returns the raw JSON value of [candidateCount].
             *
             * Unlike [candidateCount], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("candidateCount")
            @ExcludeMissing
            fun _candidateCount(): JsonField<Long> = candidateCount

            /**
             * Returns the raw JSON value of [generate].
             *
             * Unlike [generate], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("generate") @ExcludeMissing fun _generate(): JsonField<Boolean> = generate

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of
                 * [ComposePrepareRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .topic()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposePrepareRequest]. */
            class Builder internal constructor() {

                private var step: JsonValue = JsonValue.from("compose")
                private var topic: JsonField<String>? = null
                private var goal: JsonField<Goal> = JsonMissing.of()
                private var styleUsername: JsonField<String> = JsonMissing.of()
                private var candidateCount: JsonField<Long> = JsonMissing.of()
                private var generate: JsonField<Boolean> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composePrepareRequest: ComposePrepareRequest) = apply {
                    step = composePrepareRequest.step
                    topic = composePrepareRequest.topic
                    goal = composePrepareRequest.goal
                    styleUsername = composePrepareRequest.styleUsername
                    candidateCount = composePrepareRequest.candidateCount
                    generate = composePrepareRequest.generate
                    additionalProperties = composePrepareRequest.additionalProperties.toMutableMap()
                }

                /**
                 * Sets the field to an arbitrary JSON value.
                 *
                 * Defaults to the following:
                 * ```java
                 * JsonValue.from("compose")
                 * ```
                 */
                fun step(step: JsonValue) = apply { this.step = step }

                /**
                 * Use compose for guidance or generate to always request drafts.
                 *
                 * Defaults to [Step.COMPOSE].
                 */
                fun step(step: Step) = step(JsonValue.from(step.asString()))

                /** Subject for the post. */
                fun topic(topic: String) = topic(JsonField.of(topic))

                /** Sets [Builder.topic] to an arbitrary JSON value. */
                fun topic(topic: JsonField<String>) = apply { this.topic = topic }

                /** Editorial goal used to order the rules and questions. */
                fun goal(goal: Goal) = goal(JsonField.of(goal))

                /** Sets [Builder.goal] to an arbitrary JSON value. */
                fun goal(goal: JsonField<Goal>) = apply { this.goal = goal }

                /** Username from a style analysis saved to this account. */
                fun styleUsername(styleUsername: String) =
                    styleUsername(JsonField.of(styleUsername))

                /** Sets [Builder.styleUsername] to an arbitrary JSON value. */
                fun styleUsername(styleUsername: JsonField<String>) = apply {
                    this.styleUsername = styleUsername
                }

                /**
                 * Maximum number of drafts to return, from 1 to 8. The default is 4. You may
                 * receive fewer, since drafts that fail a check are left out.
                 */
                fun candidateCount(candidateCount: Long) =
                    candidateCount(JsonField.of(candidateCount))

                /** Sets [Builder.candidateCount] to an arbitrary JSON value. */
                fun candidateCount(candidateCount: JsonField<Long>) = apply {
                    this.candidateCount = candidateCount
                }

                /**
                 * Set to true with compose to request drafts. The generate step always requests
                 * drafts. Costs 1 credit if any draft passes, or 0 if all fail.
                 */
                fun generate(generate: Boolean) = generate(JsonField.of(generate))

                /** Sets [Builder.generate] to an arbitrary JSON value. */
                fun generate(generate: JsonField<Boolean>) = apply { this.generate = generate }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposePrepareRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .topic()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposePrepareRequest =
                    ComposePrepareRequest(
                        step,
                        checkRequired("topic", topic),
                        goal,
                        styleUsername,
                        candidateCount,
                        generate,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposePrepareRequest = apply {
                if (validated) {
                    return@apply
                }

                step().validate()
                topic()
                goal().ifPresent { it.validate() }
                styleUsername()
                candidateCount()
                generate()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                step.asString().map { Step.of(it).validity() }.orElse(0) +
                    (if (topic.asKnown().isPresent) 1 else 0) +
                    (goal.asKnown().getOrNull()?.validity() ?: 0) +
                    (if (styleUsername.asKnown().isPresent) 1 else 0) +
                    (if (candidateCount.asKnown().isPresent) 1 else 0) +
                    (if (generate.asKnown().isPresent) 1 else 0)

            /** Use compose for guidance or generate to always request drafts. */
            class Step @JsonCreator private constructor(private val value: JsonField<String>) :
                Enum {

                /** Returns this class instance's raw value. */
                @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

                companion object {

                    @JvmField val COMPOSE = of("compose")

                    @JvmField val GENERATE = of("generate")

                    @JvmStatic fun of(value: String) = Step(JsonField.of(value))
                }

                /** An enum containing [Step]'s known values. */
                enum class Known {
                    COMPOSE,
                    GENERATE,
                }

                /**
                 * An enum containing [Step]'s known values, as well as an [_UNKNOWN] member.
                 *
                 * An instance of [Step] can contain an unknown value in a couple of cases:
                 * - It was deserialized from data that doesn't match any known member. For example,
                 *   if the SDK is on an older version than the API, then the API may respond with
                 *   new members that the SDK is unaware of.
                 * - It was constructed with an arbitrary value using the [of] method.
                 */
                enum class Value {
                    COMPOSE,
                    GENERATE,
                    /**
                     * An enum member indicating that [Step] was instantiated with an unknown value.
                     */
                    _UNKNOWN,
                }

                /**
                 * Returns an enum member corresponding to this class instance's value, or
                 * [Value._UNKNOWN] if the class was instantiated with an unknown value.
                 */
                fun value(): Value =
                    when (this) {
                        COMPOSE -> Value.COMPOSE
                        GENERATE -> Value.GENERATE
                        else -> Value._UNKNOWN
                    }

                /**
                 * Returns an enum member corresponding to this class instance's value.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value is a
                 *   not a known member.
                 */
                fun known(): Known =
                    when (this) {
                        COMPOSE -> Known.COMPOSE
                        GENERATE -> Known.GENERATE
                        else -> throw XTwitterScraperInvalidDataException("Unknown Step: $value")
                    }

                /**
                 * Returns this class instance's primitive wire representation.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value does
                 *   not have the expected primitive type.
                 */
                fun asString(): String =
                    _value().asString().orElseThrow {
                        XTwitterScraperInvalidDataException("Value is not a String")
                    }

                private var validated: Boolean = false

                /**
                 * Validates that the types of all values in this object match their expected types
                 * recursively.
                 *
                 * This method is _not_ forwards compatible with new types from the API for existing
                 * fields.
                 *
                 * @throws XTwitterScraperInvalidDataException if any value type in this object
                 *   doesn't match its expected type.
                 */
                fun validate(): Step = apply {
                    if (validated) {
                        return@apply
                    }

                    known()
                    validated = true
                }

                fun isValid(): Boolean =
                    try {
                        validate()
                        true
                    } catch (e: XTwitterScraperInvalidDataException) {
                        false
                    }

                @JvmSynthetic internal fun validity(): Int = if (value() == Value._UNKNOWN) 0 else 1

                override fun equals(other: Any?): Boolean {
                    if (this === other) {
                        return true
                    }

                    return other is Step && value == other.value
                }

                override fun hashCode() = value.hashCode()

                override fun toString() = value.toString()
            }

            /** Editorial goal used to order the rules and questions. */
            class Goal @JsonCreator private constructor(private val value: JsonField<String>) :
                Enum {

                /** Returns this class instance's raw value. */
                @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

                companion object {

                    @JvmField val ENGAGEMENT = of("engagement")

                    @JvmField val FOLLOWERS = of("followers")

                    @JvmField val AUTHORITY = of("authority")

                    @JvmField val CONVERSATION = of("conversation")

                    @JvmStatic fun of(value: String) = Goal(JsonField.of(value))
                }

                /** An enum containing [Goal]'s known values. */
                enum class Known {
                    ENGAGEMENT,
                    FOLLOWERS,
                    AUTHORITY,
                    CONVERSATION,
                }

                /**
                 * An enum containing [Goal]'s known values, as well as an [_UNKNOWN] member.
                 *
                 * An instance of [Goal] can contain an unknown value in a couple of cases:
                 * - It was deserialized from data that doesn't match any known member. For example,
                 *   if the SDK is on an older version than the API, then the API may respond with
                 *   new members that the SDK is unaware of.
                 * - It was constructed with an arbitrary value using the [of] method.
                 */
                enum class Value {
                    ENGAGEMENT,
                    FOLLOWERS,
                    AUTHORITY,
                    CONVERSATION,
                    /**
                     * An enum member indicating that [Goal] was instantiated with an unknown value.
                     */
                    _UNKNOWN,
                }

                /**
                 * Returns an enum member corresponding to this class instance's value, or
                 * [Value._UNKNOWN] if the class was instantiated with an unknown value.
                 */
                fun value(): Value =
                    when (this) {
                        ENGAGEMENT -> Value.ENGAGEMENT
                        FOLLOWERS -> Value.FOLLOWERS
                        AUTHORITY -> Value.AUTHORITY
                        CONVERSATION -> Value.CONVERSATION
                        else -> Value._UNKNOWN
                    }

                /**
                 * Returns an enum member corresponding to this class instance's value.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value is a
                 *   not a known member.
                 */
                fun known(): Known =
                    when (this) {
                        ENGAGEMENT -> Known.ENGAGEMENT
                        FOLLOWERS -> Known.FOLLOWERS
                        AUTHORITY -> Known.AUTHORITY
                        CONVERSATION -> Known.CONVERSATION
                        else -> throw XTwitterScraperInvalidDataException("Unknown Goal: $value")
                    }

                /**
                 * Returns this class instance's primitive wire representation.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value does
                 *   not have the expected primitive type.
                 */
                fun asString(): String =
                    _value().asString().orElseThrow {
                        XTwitterScraperInvalidDataException("Value is not a String")
                    }

                private var validated: Boolean = false

                /**
                 * Validates that the types of all values in this object match their expected types
                 * recursively.
                 *
                 * This method is _not_ forwards compatible with new types from the API for existing
                 * fields.
                 *
                 * @throws XTwitterScraperInvalidDataException if any value type in this object
                 *   doesn't match its expected type.
                 */
                fun validate(): Goal = apply {
                    if (validated) {
                        return@apply
                    }

                    known()
                    validated = true
                }

                fun isValid(): Boolean =
                    try {
                        validate()
                        true
                    } catch (e: XTwitterScraperInvalidDataException) {
                        false
                    }

                @JvmSynthetic internal fun validity(): Int = if (value() == Value._UNKNOWN) 0 else 1

                override fun equals(other: Any?): Boolean {
                    if (this === other) {
                        return true
                    }

                    return other is Goal && value == other.value
                }

                override fun hashCode() = value.hashCode()

                override fun toString() = value.toString()
            }

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposePrepareRequest &&
                    step == other.step &&
                    topic == other.topic &&
                    goal == other.goal &&
                    styleUsername == other.styleUsername &&
                    candidateCount == other.candidateCount &&
                    generate == other.generate &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    step,
                    topic,
                    goal,
                    styleUsername,
                    candidateCount,
                    generate,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposePrepareRequest{step=$step, topic=$topic, goal=$goal, styleUsername=$styleUsername, candidateCount=$candidateCount, generate=$generate, additionalProperties=$additionalProperties}"
        }

        class ComposeRefineRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val goal: JsonField<Goal>,
            private val step: JsonValue,
            private val tone: JsonField<String>,
            private val topic: JsonField<String>,
            private val additionalContext: JsonField<String>,
            private val callToAction: JsonField<String>,
            private val mediaType: JsonField<MediaType>,
            private val candidateCount: JsonField<Long>,
            private val generate: JsonField<Boolean>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("goal") @ExcludeMissing goal: JsonField<Goal> = JsonMissing.of(),
                @JsonProperty("step") @ExcludeMissing step: JsonValue = JsonMissing.of(),
                @JsonProperty("tone") @ExcludeMissing tone: JsonField<String> = JsonMissing.of(),
                @JsonProperty("topic") @ExcludeMissing topic: JsonField<String> = JsonMissing.of(),
                @JsonProperty("additionalContext")
                @ExcludeMissing
                additionalContext: JsonField<String> = JsonMissing.of(),
                @JsonProperty("callToAction")
                @ExcludeMissing
                callToAction: JsonField<String> = JsonMissing.of(),
                @JsonProperty("mediaType")
                @ExcludeMissing
                mediaType: JsonField<MediaType> = JsonMissing.of(),
                @JsonProperty("candidateCount")
                @ExcludeMissing
                candidateCount: JsonField<Long> = JsonMissing.of(),
                @JsonProperty("generate")
                @ExcludeMissing
                generate: JsonField<Boolean> = JsonMissing.of(),
            ) : this(
                goal,
                step,
                tone,
                topic,
                additionalContext,
                callToAction,
                mediaType,
                candidateCount,
                generate,
                mutableMapOf(),
            )

            /**
             * Editorial goal for the guidance.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun goal(): Goal = goal.getRequired("goal")

            /**
             * Expected to always return the following:
             * ```java
             * JsonValue.from("refine")
             * ```
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonValue = step

            /**
             * Requested writing tone.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun tone(): String = tone.getRequired("tone")

            /**
             * Subject for the post.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun topic(): String = topic.getRequired("topic")

            /**
             * Audience, constraints, sources, or other writing context.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun additionalContext(): Optional<String> =
                additionalContext.getOptional("additionalContext")

            /**
             * Specific action the draft should request.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun callToAction(): Optional<String> = callToAction.getOptional("callToAction")

            /**
             * Planned media type.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun mediaType(): Optional<MediaType> = mediaType.getOptional("mediaType")

            /**
             * Maximum number of drafts to return when you generate a revision, from 1 to 8. The
             * default is 4. You receive only the drafts that pass every check.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun candidateCount(): Optional<Long> = candidateCount.getOptional("candidateCount")

            /**
             * Set to true to generate drafts from the revised plan. Leave it false for free
             * guidance.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun generate(): Optional<Boolean> = generate.getOptional("generate")

            /**
             * Returns the raw JSON value of [goal].
             *
             * Unlike [goal], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("goal") @ExcludeMissing fun _goal(): JsonField<Goal> = goal

            /**
             * Returns the raw JSON value of [tone].
             *
             * Unlike [tone], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tone") @ExcludeMissing fun _tone(): JsonField<String> = tone

            /**
             * Returns the raw JSON value of [topic].
             *
             * Unlike [topic], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("topic") @ExcludeMissing fun _topic(): JsonField<String> = topic

            /**
             * Returns the raw JSON value of [additionalContext].
             *
             * Unlike [additionalContext], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("additionalContext")
            @ExcludeMissing
            fun _additionalContext(): JsonField<String> = additionalContext

            /**
             * Returns the raw JSON value of [callToAction].
             *
             * Unlike [callToAction], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("callToAction")
            @ExcludeMissing
            fun _callToAction(): JsonField<String> = callToAction

            /**
             * Returns the raw JSON value of [mediaType].
             *
             * Unlike [mediaType], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("mediaType")
            @ExcludeMissing
            fun _mediaType(): JsonField<MediaType> = mediaType

            /**
             * Returns the raw JSON value of [candidateCount].
             *
             * Unlike [candidateCount], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("candidateCount")
            @ExcludeMissing
            fun _candidateCount(): JsonField<Long> = candidateCount

            /**
             * Returns the raw JSON value of [generate].
             *
             * Unlike [generate], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("generate") @ExcludeMissing fun _generate(): JsonField<Boolean> = generate

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of [ComposeRefineRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .goal()
                 * .tone()
                 * .topic()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeRefineRequest]. */
            class Builder internal constructor() {

                private var goal: JsonField<Goal>? = null
                private var step: JsonValue = JsonValue.from("refine")
                private var tone: JsonField<String>? = null
                private var topic: JsonField<String>? = null
                private var additionalContext: JsonField<String> = JsonMissing.of()
                private var callToAction: JsonField<String> = JsonMissing.of()
                private var mediaType: JsonField<MediaType> = JsonMissing.of()
                private var candidateCount: JsonField<Long> = JsonMissing.of()
                private var generate: JsonField<Boolean> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeRefineRequest: ComposeRefineRequest) = apply {
                    goal = composeRefineRequest.goal
                    step = composeRefineRequest.step
                    tone = composeRefineRequest.tone
                    topic = composeRefineRequest.topic
                    additionalContext = composeRefineRequest.additionalContext
                    callToAction = composeRefineRequest.callToAction
                    mediaType = composeRefineRequest.mediaType
                    candidateCount = composeRefineRequest.candidateCount
                    generate = composeRefineRequest.generate
                    additionalProperties = composeRefineRequest.additionalProperties.toMutableMap()
                }

                /** Editorial goal for the guidance. */
                fun goal(goal: Goal) = goal(JsonField.of(goal))

                /** Sets [Builder.goal] to an arbitrary JSON value. */
                fun goal(goal: JsonField<Goal>) = apply { this.goal = goal }

                /**
                 * Sets the field to an arbitrary JSON value.
                 *
                 * Defaults to the following:
                 * ```java
                 * JsonValue.from("refine")
                 * ```
                 */
                fun step(step: JsonValue) = apply { this.step = step }

                /** Requested writing tone. */
                fun tone(tone: String) = tone(JsonField.of(tone))

                /** Sets [Builder.tone] to an arbitrary JSON value. */
                fun tone(tone: JsonField<String>) = apply { this.tone = tone }

                /** Subject for the post. */
                fun topic(topic: String) = topic(JsonField.of(topic))

                /** Sets [Builder.topic] to an arbitrary JSON value. */
                fun topic(topic: JsonField<String>) = apply { this.topic = topic }

                /** Audience, constraints, sources, or other writing context. */
                fun additionalContext(additionalContext: String) =
                    additionalContext(JsonField.of(additionalContext))

                /** Sets [Builder.additionalContext] to an arbitrary JSON value. */
                fun additionalContext(additionalContext: JsonField<String>) = apply {
                    this.additionalContext = additionalContext
                }

                /** Specific action the draft should request. */
                fun callToAction(callToAction: String) = callToAction(JsonField.of(callToAction))

                /** Sets [Builder.callToAction] to an arbitrary JSON value. */
                fun callToAction(callToAction: JsonField<String>) = apply {
                    this.callToAction = callToAction
                }

                /** Planned media type. */
                fun mediaType(mediaType: MediaType) = mediaType(JsonField.of(mediaType))

                /** Sets [Builder.mediaType] to an arbitrary JSON value. */
                fun mediaType(mediaType: JsonField<MediaType>) = apply {
                    this.mediaType = mediaType
                }

                /**
                 * Maximum number of drafts to return when you generate a revision, from 1 to 8. The
                 * default is 4. You receive only the drafts that pass every check.
                 */
                fun candidateCount(candidateCount: Long) =
                    candidateCount(JsonField.of(candidateCount))

                /** Sets [Builder.candidateCount] to an arbitrary JSON value. */
                fun candidateCount(candidateCount: JsonField<Long>) = apply {
                    this.candidateCount = candidateCount
                }

                /**
                 * Set to true to generate drafts from the revised plan. Leave it false for free
                 * guidance.
                 */
                fun generate(generate: Boolean) = generate(JsonField.of(generate))

                /** Sets [Builder.generate] to an arbitrary JSON value. */
                fun generate(generate: JsonField<Boolean>) = apply { this.generate = generate }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeRefineRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .goal()
                 * .tone()
                 * .topic()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeRefineRequest =
                    ComposeRefineRequest(
                        checkRequired("goal", goal),
                        step,
                        checkRequired("tone", tone),
                        checkRequired("topic", topic),
                        additionalContext,
                        callToAction,
                        mediaType,
                        candidateCount,
                        generate,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeRefineRequest = apply {
                if (validated) {
                    return@apply
                }

                goal().validate()
                _step().let {
                    if (it != JsonValue.from("refine")) {
                        throw XTwitterScraperInvalidDataException("'step' is invalid, received $it")
                    }
                }
                tone()
                topic()
                additionalContext()
                callToAction()
                mediaType().ifPresent { it.validate() }
                candidateCount()
                generate()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                (goal.asKnown().getOrNull()?.validity() ?: 0) +
                    step.let { if (it == JsonValue.from("refine")) 1 else 0 } +
                    (if (tone.asKnown().isPresent) 1 else 0) +
                    (if (topic.asKnown().isPresent) 1 else 0) +
                    (if (additionalContext.asKnown().isPresent) 1 else 0) +
                    (if (callToAction.asKnown().isPresent) 1 else 0) +
                    (mediaType.asKnown().getOrNull()?.validity() ?: 0) +
                    (if (candidateCount.asKnown().isPresent) 1 else 0) +
                    (if (generate.asKnown().isPresent) 1 else 0)

            /** Editorial goal for the guidance. */
            class Goal @JsonCreator private constructor(private val value: JsonField<String>) :
                Enum {

                /** Returns this class instance's raw value. */
                @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

                companion object {

                    @JvmField val ENGAGEMENT = of("engagement")

                    @JvmField val FOLLOWERS = of("followers")

                    @JvmField val AUTHORITY = of("authority")

                    @JvmField val CONVERSATION = of("conversation")

                    @JvmStatic fun of(value: String) = Goal(JsonField.of(value))
                }

                /** An enum containing [Goal]'s known values. */
                enum class Known {
                    ENGAGEMENT,
                    FOLLOWERS,
                    AUTHORITY,
                    CONVERSATION,
                }

                /**
                 * An enum containing [Goal]'s known values, as well as an [_UNKNOWN] member.
                 *
                 * An instance of [Goal] can contain an unknown value in a couple of cases:
                 * - It was deserialized from data that doesn't match any known member. For example,
                 *   if the SDK is on an older version than the API, then the API may respond with
                 *   new members that the SDK is unaware of.
                 * - It was constructed with an arbitrary value using the [of] method.
                 */
                enum class Value {
                    ENGAGEMENT,
                    FOLLOWERS,
                    AUTHORITY,
                    CONVERSATION,
                    /**
                     * An enum member indicating that [Goal] was instantiated with an unknown value.
                     */
                    _UNKNOWN,
                }

                /**
                 * Returns an enum member corresponding to this class instance's value, or
                 * [Value._UNKNOWN] if the class was instantiated with an unknown value.
                 */
                fun value(): Value =
                    when (this) {
                        ENGAGEMENT -> Value.ENGAGEMENT
                        FOLLOWERS -> Value.FOLLOWERS
                        AUTHORITY -> Value.AUTHORITY
                        CONVERSATION -> Value.CONVERSATION
                        else -> Value._UNKNOWN
                    }

                /**
                 * Returns an enum member corresponding to this class instance's value.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value is a
                 *   not a known member.
                 */
                fun known(): Known =
                    when (this) {
                        ENGAGEMENT -> Known.ENGAGEMENT
                        FOLLOWERS -> Known.FOLLOWERS
                        AUTHORITY -> Known.AUTHORITY
                        CONVERSATION -> Known.CONVERSATION
                        else -> throw XTwitterScraperInvalidDataException("Unknown Goal: $value")
                    }

                /**
                 * Returns this class instance's primitive wire representation.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value does
                 *   not have the expected primitive type.
                 */
                fun asString(): String =
                    _value().asString().orElseThrow {
                        XTwitterScraperInvalidDataException("Value is not a String")
                    }

                private var validated: Boolean = false

                /**
                 * Validates that the types of all values in this object match their expected types
                 * recursively.
                 *
                 * This method is _not_ forwards compatible with new types from the API for existing
                 * fields.
                 *
                 * @throws XTwitterScraperInvalidDataException if any value type in this object
                 *   doesn't match its expected type.
                 */
                fun validate(): Goal = apply {
                    if (validated) {
                        return@apply
                    }

                    known()
                    validated = true
                }

                fun isValid(): Boolean =
                    try {
                        validate()
                        true
                    } catch (e: XTwitterScraperInvalidDataException) {
                        false
                    }

                @JvmSynthetic internal fun validity(): Int = if (value() == Value._UNKNOWN) 0 else 1

                override fun equals(other: Any?): Boolean {
                    if (this === other) {
                        return true
                    }

                    return other is Goal && value == other.value
                }

                override fun hashCode() = value.hashCode()

                override fun toString() = value.toString()
            }

            /** Planned media type. */
            class MediaType @JsonCreator private constructor(private val value: JsonField<String>) :
                Enum {

                /** Returns this class instance's raw value. */
                @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

                companion object {

                    @JvmField val PHOTO = of("photo")

                    @JvmField val VIDEO = of("video")

                    @JvmField val NONE = of("none")

                    @JvmStatic fun of(value: String) = MediaType(JsonField.of(value))
                }

                /** An enum containing [MediaType]'s known values. */
                enum class Known {
                    PHOTO,
                    VIDEO,
                    NONE,
                }

                /**
                 * An enum containing [MediaType]'s known values, as well as an [_UNKNOWN] member.
                 *
                 * An instance of [MediaType] can contain an unknown value in a couple of cases:
                 * - It was deserialized from data that doesn't match any known member. For example,
                 *   if the SDK is on an older version than the API, then the API may respond with
                 *   new members that the SDK is unaware of.
                 * - It was constructed with an arbitrary value using the [of] method.
                 */
                enum class Value {
                    PHOTO,
                    VIDEO,
                    NONE,
                    /**
                     * An enum member indicating that [MediaType] was instantiated with an unknown
                     * value.
                     */
                    _UNKNOWN,
                }

                /**
                 * Returns an enum member corresponding to this class instance's value, or
                 * [Value._UNKNOWN] if the class was instantiated with an unknown value.
                 */
                fun value(): Value =
                    when (this) {
                        PHOTO -> Value.PHOTO
                        VIDEO -> Value.VIDEO
                        NONE -> Value.NONE
                        else -> Value._UNKNOWN
                    }

                /**
                 * Returns an enum member corresponding to this class instance's value.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value is a
                 *   not a known member.
                 */
                fun known(): Known =
                    when (this) {
                        PHOTO -> Known.PHOTO
                        VIDEO -> Known.VIDEO
                        NONE -> Known.NONE
                        else ->
                            throw XTwitterScraperInvalidDataException("Unknown MediaType: $value")
                    }

                /**
                 * Returns this class instance's primitive wire representation.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value does
                 *   not have the expected primitive type.
                 */
                fun asString(): String =
                    _value().asString().orElseThrow {
                        XTwitterScraperInvalidDataException("Value is not a String")
                    }

                private var validated: Boolean = false

                /**
                 * Validates that the types of all values in this object match their expected types
                 * recursively.
                 *
                 * This method is _not_ forwards compatible with new types from the API for existing
                 * fields.
                 *
                 * @throws XTwitterScraperInvalidDataException if any value type in this object
                 *   doesn't match its expected type.
                 */
                fun validate(): MediaType = apply {
                    if (validated) {
                        return@apply
                    }

                    known()
                    validated = true
                }

                fun isValid(): Boolean =
                    try {
                        validate()
                        true
                    } catch (e: XTwitterScraperInvalidDataException) {
                        false
                    }

                @JvmSynthetic internal fun validity(): Int = if (value() == Value._UNKNOWN) 0 else 1

                override fun equals(other: Any?): Boolean {
                    if (this === other) {
                        return true
                    }

                    return other is MediaType && value == other.value
                }

                override fun hashCode() = value.hashCode()

                override fun toString() = value.toString()
            }

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeRefineRequest &&
                    goal == other.goal &&
                    step == other.step &&
                    tone == other.tone &&
                    topic == other.topic &&
                    additionalContext == other.additionalContext &&
                    callToAction == other.callToAction &&
                    mediaType == other.mediaType &&
                    candidateCount == other.candidateCount &&
                    generate == other.generate &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    goal,
                    step,
                    tone,
                    topic,
                    additionalContext,
                    callToAction,
                    mediaType,
                    candidateCount,
                    generate,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeRefineRequest{goal=$goal, step=$step, tone=$tone, topic=$topic, additionalContext=$additionalContext, callToAction=$callToAction, mediaType=$mediaType, candidateCount=$candidateCount, generate=$generate, additionalProperties=$additionalProperties}"
        }

        class ComposeScoreRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val draft: JsonField<String>,
            private val step: JsonValue,
            private val hasLink: JsonField<Boolean>,
            private val hasMedia: JsonField<Boolean>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("draft") @ExcludeMissing draft: JsonField<String> = JsonMissing.of(),
                @JsonProperty("step") @ExcludeMissing step: JsonValue = JsonMissing.of(),
                @JsonProperty("hasLink")
                @ExcludeMissing
                hasLink: JsonField<Boolean> = JsonMissing.of(),
                @JsonProperty("hasMedia")
                @ExcludeMissing
                hasMedia: JsonField<Boolean> = JsonMissing.of(),
            ) : this(draft, step, hasLink, hasMedia, mutableMapOf())

            /**
             * Full post text for deterministic editorial checks.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun draft(): String = draft.getRequired("draft")

            /**
             * Expected to always return the following:
             * ```java
             * JsonValue.from("score")
             * ```
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonValue = step

            /**
             * True when a separate link card is attached.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun hasLink(): Optional<Boolean> = hasLink.getOptional("hasLink")

            /**
             * Accepted for backward compatibility. Text checks ignore this field.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            @Deprecated("Ignored. Remove this field. Use hasLink for a separate link card.")
            fun hasMedia(): Optional<Boolean> = hasMedia.getOptional("hasMedia")

            /**
             * Returns the raw JSON value of [draft].
             *
             * Unlike [draft], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("draft") @ExcludeMissing fun _draft(): JsonField<String> = draft

            /**
             * Returns the raw JSON value of [hasLink].
             *
             * Unlike [hasLink], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("hasLink") @ExcludeMissing fun _hasLink(): JsonField<Boolean> = hasLink

            /**
             * Returns the raw JSON value of [hasMedia].
             *
             * Unlike [hasMedia], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @Deprecated("Ignored. Remove this field. Use hasLink for a separate link card.")
            @JsonProperty("hasMedia")
            @ExcludeMissing
            fun _hasMedia(): JsonField<Boolean> = hasMedia

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of [ComposeScoreRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .draft()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeScoreRequest]. */
            class Builder internal constructor() {

                private var draft: JsonField<String>? = null
                private var step: JsonValue = JsonValue.from("score")
                private var hasLink: JsonField<Boolean> = JsonMissing.of()
                private var hasMedia: JsonField<Boolean> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeScoreRequest: ComposeScoreRequest) = apply {
                    draft = composeScoreRequest.draft
                    step = composeScoreRequest.step
                    hasLink = composeScoreRequest.hasLink
                    hasMedia = composeScoreRequest.hasMedia
                    additionalProperties = composeScoreRequest.additionalProperties.toMutableMap()
                }

                /** Full post text for deterministic editorial checks. */
                fun draft(draft: String) = draft(JsonField.of(draft))

                /** Sets [Builder.draft] to an arbitrary JSON value. */
                fun draft(draft: JsonField<String>) = apply { this.draft = draft }

                /**
                 * Sets the field to an arbitrary JSON value.
                 *
                 * Defaults to the following:
                 * ```java
                 * JsonValue.from("score")
                 * ```
                 */
                fun step(step: JsonValue) = apply { this.step = step }

                /** True when a separate link card is attached. */
                fun hasLink(hasLink: Boolean) = hasLink(JsonField.of(hasLink))

                /** Sets [Builder.hasLink] to an arbitrary JSON value. */
                fun hasLink(hasLink: JsonField<Boolean>) = apply { this.hasLink = hasLink }

                /** Accepted for backward compatibility. Text checks ignore this field. */
                @Deprecated("Ignored. Remove this field. Use hasLink for a separate link card.")
                fun hasMedia(hasMedia: Boolean) = apply {
                    this.hasMedia = JsonField.of(hasMedia)
                }

                /** Sets [Builder.hasMedia] to an arbitrary JSON value. */
                @Deprecated("Ignored. Remove this field. Use hasLink for a separate link card.")
                fun hasMedia(hasMedia: JsonField<Boolean>) = apply { this.hasMedia = hasMedia }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeScoreRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .draft()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeScoreRequest =
                    ComposeScoreRequest(
                        checkRequired("draft", draft),
                        step,
                        hasLink,
                        hasMedia,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeScoreRequest = apply {
                if (validated) {
                    return@apply
                }

                draft()
                _step().let {
                    if (it != JsonValue.from("score")) {
                        throw XTwitterScraperInvalidDataException("'step' is invalid, received $it")
                    }
                }
                hasLink()
                hasMedia.getOptional("hasMedia")
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                (if (draft.asKnown().isPresent) 1 else 0) +
                    step.let { if (it == JsonValue.from("score")) 1 else 0 } +
                    (if (hasLink.asKnown().isPresent) 1 else 0) +
                    (if (hasMedia.asKnown().isPresent) 1 else 0)

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeScoreRequest &&
                    draft == other.draft &&
                    step == other.step &&
                    hasLink == other.hasLink &&
                    hasMedia == other.hasMedia &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(draft, step, hasLink, hasMedia, additionalProperties)
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeScoreRequest{draft=$draft, step=$step, hasLink=$hasLink, hasMedia=$hasMedia, additionalProperties=$additionalProperties}"
        }

        /** Draft a reply or quote from the text of a post. */
        class ComposeTargetTextRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val step: JsonField<Step>,
            private val targetText: JsonField<String>,
            private val additionalContext: JsonField<String>,
            private val styleUsername: JsonField<String>,
            private val tone: JsonField<String>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("step") @ExcludeMissing step: JsonField<Step> = JsonMissing.of(),
                @JsonProperty("targetText")
                @ExcludeMissing
                targetText: JsonField<String> = JsonMissing.of(),
                @JsonProperty("additionalContext")
                @ExcludeMissing
                additionalContext: JsonField<String> = JsonMissing.of(),
                @JsonProperty("styleUsername")
                @ExcludeMissing
                styleUsername: JsonField<String> = JsonMissing.of(),
                @JsonProperty("tone") @ExcludeMissing tone: JsonField<String> = JsonMissing.of(),
            ) : this(step, targetText, additionalContext, styleUsername, tone, mutableMapOf())

            /**
             * Use reply to answer the post or quote to quote it.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun step(): Step = step.getRequired("step")

            /**
             * Text of the post to answer or quote. Omit tweetId.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun targetText(): String = targetText.getRequired("targetText")

            /**
             * Add facts or a language note like "Write in Spanish". By default, the reply or quote
             * uses the post's language.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun additionalContext(): Optional<String> =
                additionalContext.getOptional("additionalContext")

            /**
             * Writing style saved to your account.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun styleUsername(): Optional<String> = styleUsername.getOptional("styleUsername")

            /**
             * Requested tone.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun tone(): Optional<String> = tone.getOptional("tone")

            /**
             * Returns the raw JSON value of [step].
             *
             * Unlike [step], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonField<Step> = step

            /**
             * Returns the raw JSON value of [targetText].
             *
             * Unlike [targetText], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("targetText")
            @ExcludeMissing
            fun _targetText(): JsonField<String> = targetText

            /**
             * Returns the raw JSON value of [additionalContext].
             *
             * Unlike [additionalContext], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("additionalContext")
            @ExcludeMissing
            fun _additionalContext(): JsonField<String> = additionalContext

            /**
             * Returns the raw JSON value of [styleUsername].
             *
             * Unlike [styleUsername], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("styleUsername")
            @ExcludeMissing
            fun _styleUsername(): JsonField<String> = styleUsername

            /**
             * Returns the raw JSON value of [tone].
             *
             * Unlike [tone], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tone") @ExcludeMissing fun _tone(): JsonField<String> = tone

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of
                 * [ComposeTargetTextRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .step()
                 * .targetText()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeTargetTextRequest]. */
            class Builder internal constructor() {

                private var step: JsonField<Step>? = null
                private var targetText: JsonField<String>? = null
                private var additionalContext: JsonField<String> = JsonMissing.of()
                private var styleUsername: JsonField<String> = JsonMissing.of()
                private var tone: JsonField<String> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeTargetTextRequest: ComposeTargetTextRequest) = apply {
                    step = composeTargetTextRequest.step
                    targetText = composeTargetTextRequest.targetText
                    additionalContext = composeTargetTextRequest.additionalContext
                    styleUsername = composeTargetTextRequest.styleUsername
                    tone = composeTargetTextRequest.tone
                    additionalProperties =
                        composeTargetTextRequest.additionalProperties.toMutableMap()
                }

                /** Use reply to answer the post or quote to quote it. */
                fun step(step: Step) = step(JsonField.of(step))

                /** Sets [Builder.step] to an arbitrary JSON value. */
                fun step(step: JsonField<Step>) = apply { this.step = step }

                /** Text of the post to answer or quote. Omit tweetId. */
                fun targetText(targetText: String) = targetText(JsonField.of(targetText))

                /** Sets [Builder.targetText] to an arbitrary JSON value. */
                fun targetText(targetText: JsonField<String>) = apply {
                    this.targetText = targetText
                }

                /**
                 * Add facts or a language note like "Write in Spanish". By default, the reply or
                 * quote uses the post's language.
                 */
                fun additionalContext(additionalContext: String) =
                    additionalContext(JsonField.of(additionalContext))

                /** Sets [Builder.additionalContext] to an arbitrary JSON value. */
                fun additionalContext(additionalContext: JsonField<String>) = apply {
                    this.additionalContext = additionalContext
                }

                /** Writing style saved to your account. */
                fun styleUsername(styleUsername: String) =
                    styleUsername(JsonField.of(styleUsername))

                /** Sets [Builder.styleUsername] to an arbitrary JSON value. */
                fun styleUsername(styleUsername: JsonField<String>) = apply {
                    this.styleUsername = styleUsername
                }

                /** Requested tone. */
                fun tone(tone: String) = tone(JsonField.of(tone))

                /** Sets [Builder.tone] to an arbitrary JSON value. */
                fun tone(tone: JsonField<String>) = apply { this.tone = tone }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeTargetTextRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .step()
                 * .targetText()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeTargetTextRequest =
                    ComposeTargetTextRequest(
                        checkRequired("step", step),
                        checkRequired("targetText", targetText),
                        additionalContext,
                        styleUsername,
                        tone,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeTargetTextRequest = apply {
                if (validated) {
                    return@apply
                }

                step().validate()
                targetText()
                additionalContext()
                styleUsername()
                tone()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                (step.asKnown().getOrNull()?.validity() ?: 0) +
                    (if (targetText.asKnown().isPresent) 1 else 0) +
                    (if (additionalContext.asKnown().isPresent) 1 else 0) +
                    (if (styleUsername.asKnown().isPresent) 1 else 0) +
                    (if (tone.asKnown().isPresent) 1 else 0)

            /** Use reply to answer the post or quote to quote it. */
            class Step @JsonCreator private constructor(private val value: JsonField<String>) :
                Enum {

                /** Returns this class instance's raw value. */
                @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

                companion object {

                    @JvmField val REPLY = of("reply")

                    @JvmField val QUOTE = of("quote")

                    @JvmStatic fun of(value: String) = Step(JsonField.of(value))
                }

                /** An enum containing [Step]'s known values. */
                enum class Known {
                    REPLY,
                    QUOTE,
                }

                /**
                 * An enum containing [Step]'s known values, as well as an [_UNKNOWN] member.
                 *
                 * An instance of [Step] can contain an unknown value in a couple of cases:
                 * - It was deserialized from data that doesn't match any known member. For example,
                 *   if the SDK is on an older version than the API, then the API may respond with
                 *   new members that the SDK is unaware of.
                 * - It was constructed with an arbitrary value using the [of] method.
                 */
                enum class Value {
                    REPLY,
                    QUOTE,
                    /**
                     * An enum member indicating that [Step] was instantiated with an unknown value.
                     */
                    _UNKNOWN,
                }

                /**
                 * Returns an enum member corresponding to this class instance's value, or
                 * [Value._UNKNOWN] if the class was instantiated with an unknown value.
                 */
                fun value(): Value =
                    when (this) {
                        REPLY -> Value.REPLY
                        QUOTE -> Value.QUOTE
                        else -> Value._UNKNOWN
                    }

                /**
                 * Returns an enum member corresponding to this class instance's value.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value is a
                 *   not a known member.
                 */
                fun known(): Known =
                    when (this) {
                        REPLY -> Known.REPLY
                        QUOTE -> Known.QUOTE
                        else -> throw XTwitterScraperInvalidDataException("Unknown Step: $value")
                    }

                /**
                 * Returns this class instance's primitive wire representation.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value does
                 *   not have the expected primitive type.
                 */
                fun asString(): String =
                    _value().asString().orElseThrow {
                        XTwitterScraperInvalidDataException("Value is not a String")
                    }

                private var validated: Boolean = false

                /**
                 * Validates that the types of all values in this object match their expected types
                 * recursively.
                 *
                 * This method is _not_ forwards compatible with new types from the API for existing
                 * fields.
                 *
                 * @throws XTwitterScraperInvalidDataException if any value type in this object
                 *   doesn't match its expected type.
                 */
                fun validate(): Step = apply {
                    if (validated) {
                        return@apply
                    }

                    known()
                    validated = true
                }

                fun isValid(): Boolean =
                    try {
                        validate()
                        true
                    } catch (e: XTwitterScraperInvalidDataException) {
                        false
                    }

                @JvmSynthetic internal fun validity(): Int = if (value() == Value._UNKNOWN) 0 else 1

                override fun equals(other: Any?): Boolean {
                    if (this === other) {
                        return true
                    }

                    return other is Step && value == other.value
                }

                override fun hashCode() = value.hashCode()

                override fun toString() = value.toString()
            }

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeTargetTextRequest &&
                    step == other.step &&
                    targetText == other.targetText &&
                    additionalContext == other.additionalContext &&
                    styleUsername == other.styleUsername &&
                    tone == other.tone &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    step,
                    targetText,
                    additionalContext,
                    styleUsername,
                    tone,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeTargetTextRequest{step=$step, targetText=$targetText, additionalContext=$additionalContext, styleUsername=$styleUsername, tone=$tone, additionalProperties=$additionalProperties}"
        }

        /** Reply to or quote a post from your gallery or monitor events. */
        class ComposeTargetIdRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val step: JsonField<Step>,
            private val tweetId: JsonField<String>,
            private val additionalContext: JsonField<String>,
            private val styleUsername: JsonField<String>,
            private val tone: JsonField<String>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("step") @ExcludeMissing step: JsonField<Step> = JsonMissing.of(),
                @JsonProperty("tweetId")
                @ExcludeMissing
                tweetId: JsonField<String> = JsonMissing.of(),
                @JsonProperty("additionalContext")
                @ExcludeMissing
                additionalContext: JsonField<String> = JsonMissing.of(),
                @JsonProperty("styleUsername")
                @ExcludeMissing
                styleUsername: JsonField<String> = JsonMissing.of(),
                @JsonProperty("tone") @ExcludeMissing tone: JsonField<String> = JsonMissing.of(),
            ) : this(step, tweetId, additionalContext, styleUsername, tone, mutableMapOf())

            /**
             * Use reply to answer the post or quote to quote it.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun step(): Step = step.getRequired("step")

            /**
             * ID of a post in your gallery or monitor events. Omit targetText. For other posts,
             * send only the text in targetText.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun tweetId(): String = tweetId.getRequired("tweetId")

            /**
             * Add context or a language note like "Write in Spanish". By default, the reply or
             * quote uses the saved post's language.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun additionalContext(): Optional<String> =
                additionalContext.getOptional("additionalContext")

            /**
             * Username whose saved style guides your response.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun styleUsername(): Optional<String> = styleUsername.getOptional("styleUsername")

            /**
             * How the reply or quote should sound.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun tone(): Optional<String> = tone.getOptional("tone")

            /**
             * Returns the raw JSON value of [step].
             *
             * Unlike [step], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonField<Step> = step

            /**
             * Returns the raw JSON value of [tweetId].
             *
             * Unlike [tweetId], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tweetId") @ExcludeMissing fun _tweetId(): JsonField<String> = tweetId

            /**
             * Returns the raw JSON value of [additionalContext].
             *
             * Unlike [additionalContext], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("additionalContext")
            @ExcludeMissing
            fun _additionalContext(): JsonField<String> = additionalContext

            /**
             * Returns the raw JSON value of [styleUsername].
             *
             * Unlike [styleUsername], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("styleUsername")
            @ExcludeMissing
            fun _styleUsername(): JsonField<String> = styleUsername

            /**
             * Returns the raw JSON value of [tone].
             *
             * Unlike [tone], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tone") @ExcludeMissing fun _tone(): JsonField<String> = tone

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of
                 * [ComposeTargetIdRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .step()
                 * .tweetId()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeTargetIdRequest]. */
            class Builder internal constructor() {

                private var step: JsonField<Step>? = null
                private var tweetId: JsonField<String>? = null
                private var additionalContext: JsonField<String> = JsonMissing.of()
                private var styleUsername: JsonField<String> = JsonMissing.of()
                private var tone: JsonField<String> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeTargetIdRequest: ComposeTargetIdRequest) = apply {
                    step = composeTargetIdRequest.step
                    tweetId = composeTargetIdRequest.tweetId
                    additionalContext = composeTargetIdRequest.additionalContext
                    styleUsername = composeTargetIdRequest.styleUsername
                    tone = composeTargetIdRequest.tone
                    additionalProperties =
                        composeTargetIdRequest.additionalProperties.toMutableMap()
                }

                /** Use reply to answer the post or quote to quote it. */
                fun step(step: Step) = step(JsonField.of(step))

                /** Sets [Builder.step] to an arbitrary JSON value. */
                fun step(step: JsonField<Step>) = apply { this.step = step }

                /**
                 * ID of a post in your gallery or monitor events. Omit targetText. For other posts,
                 * send only the text in targetText.
                 */
                fun tweetId(tweetId: String) = tweetId(JsonField.of(tweetId))

                /** Sets [Builder.tweetId] to an arbitrary JSON value. */
                fun tweetId(tweetId: JsonField<String>) = apply { this.tweetId = tweetId }

                /**
                 * Add context or a language note like "Write in Spanish". By default, the reply or
                 * quote uses the saved post's language.
                 */
                fun additionalContext(additionalContext: String) =
                    additionalContext(JsonField.of(additionalContext))

                /** Sets [Builder.additionalContext] to an arbitrary JSON value. */
                fun additionalContext(additionalContext: JsonField<String>) = apply {
                    this.additionalContext = additionalContext
                }

                /** Username whose saved style guides your response. */
                fun styleUsername(styleUsername: String) =
                    styleUsername(JsonField.of(styleUsername))

                /** Sets [Builder.styleUsername] to an arbitrary JSON value. */
                fun styleUsername(styleUsername: JsonField<String>) = apply {
                    this.styleUsername = styleUsername
                }

                /** How the reply or quote should sound. */
                fun tone(tone: String) = tone(JsonField.of(tone))

                /** Sets [Builder.tone] to an arbitrary JSON value. */
                fun tone(tone: JsonField<String>) = apply { this.tone = tone }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeTargetIdRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .step()
                 * .tweetId()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeTargetIdRequest =
                    ComposeTargetIdRequest(
                        checkRequired("step", step),
                        checkRequired("tweetId", tweetId),
                        additionalContext,
                        styleUsername,
                        tone,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeTargetIdRequest = apply {
                if (validated) {
                    return@apply
                }

                step().validate()
                tweetId()
                additionalContext()
                styleUsername()
                tone()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                (step.asKnown().getOrNull()?.validity() ?: 0) +
                    (if (tweetId.asKnown().isPresent) 1 else 0) +
                    (if (additionalContext.asKnown().isPresent) 1 else 0) +
                    (if (styleUsername.asKnown().isPresent) 1 else 0) +
                    (if (tone.asKnown().isPresent) 1 else 0)

            /** Use reply to answer the post or quote to quote it. */
            class Step @JsonCreator private constructor(private val value: JsonField<String>) :
                Enum {

                /** Returns this class instance's raw value. */
                @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

                companion object {

                    @JvmField val REPLY = of("reply")

                    @JvmField val QUOTE = of("quote")

                    @JvmStatic fun of(value: String) = Step(JsonField.of(value))
                }

                /** An enum containing [Step]'s known values. */
                enum class Known {
                    REPLY,
                    QUOTE,
                }

                /**
                 * An enum containing [Step]'s known values, as well as an [_UNKNOWN] member.
                 *
                 * An instance of [Step] can contain an unknown value in a couple of cases:
                 * - It was deserialized from data that doesn't match any known member. For example,
                 *   if the SDK is on an older version than the API, then the API may respond with
                 *   new members that the SDK is unaware of.
                 * - It was constructed with an arbitrary value using the [of] method.
                 */
                enum class Value {
                    REPLY,
                    QUOTE,
                    /**
                     * An enum member indicating that [Step] was instantiated with an unknown value.
                     */
                    _UNKNOWN,
                }

                /**
                 * Returns an enum member corresponding to this class instance's value, or
                 * [Value._UNKNOWN] if the class was instantiated with an unknown value.
                 */
                fun value(): Value =
                    when (this) {
                        REPLY -> Value.REPLY
                        QUOTE -> Value.QUOTE
                        else -> Value._UNKNOWN
                    }

                /**
                 * Returns an enum member corresponding to this class instance's value.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value is a
                 *   not a known member.
                 */
                fun known(): Known =
                    when (this) {
                        REPLY -> Known.REPLY
                        QUOTE -> Known.QUOTE
                        else -> throw XTwitterScraperInvalidDataException("Unknown Step: $value")
                    }

                /**
                 * Returns this class instance's primitive wire representation.
                 *
                 * @throws XTwitterScraperInvalidDataException if this class instance's value does
                 *   not have the expected primitive type.
                 */
                fun asString(): String =
                    _value().asString().orElseThrow {
                        XTwitterScraperInvalidDataException("Value is not a String")
                    }

                private var validated: Boolean = false

                /**
                 * Validates that the types of all values in this object match their expected types
                 * recursively.
                 *
                 * This method is _not_ forwards compatible with new types from the API for existing
                 * fields.
                 *
                 * @throws XTwitterScraperInvalidDataException if any value type in this object
                 *   doesn't match its expected type.
                 */
                fun validate(): Step = apply {
                    if (validated) {
                        return@apply
                    }

                    known()
                    validated = true
                }

                fun isValid(): Boolean =
                    try {
                        validate()
                        true
                    } catch (e: XTwitterScraperInvalidDataException) {
                        false
                    }

                @JvmSynthetic internal fun validity(): Int = if (value() == Value._UNKNOWN) 0 else 1

                override fun equals(other: Any?): Boolean {
                    if (this === other) {
                        return true
                    }

                    return other is Step && value == other.value
                }

                override fun hashCode() = value.hashCode()

                override fun toString() = value.toString()
            }

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeTargetIdRequest &&
                    step == other.step &&
                    tweetId == other.tweetId &&
                    additionalContext == other.additionalContext &&
                    styleUsername == other.styleUsername &&
                    tone == other.tone &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    step,
                    tweetId,
                    additionalContext,
                    styleUsername,
                    tone,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeTargetIdRequest{step=$step, tweetId=$tweetId, additionalContext=$additionalContext, styleUsername=$styleUsername, tone=$tone, additionalProperties=$additionalProperties}"
        }

        /** Rewrite a draft and compare its scores before and after. */
        class ComposeHumanizeRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val draft: JsonField<String>,
            private val step: JsonValue,
            private val additionalContext: JsonField<String>,
            private val styleUsername: JsonField<String>,
            private val tone: JsonField<String>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("draft") @ExcludeMissing draft: JsonField<String> = JsonMissing.of(),
                @JsonProperty("step") @ExcludeMissing step: JsonValue = JsonMissing.of(),
                @JsonProperty("additionalContext")
                @ExcludeMissing
                additionalContext: JsonField<String> = JsonMissing.of(),
                @JsonProperty("styleUsername")
                @ExcludeMissing
                styleUsername: JsonField<String> = JsonMissing.of(),
                @JsonProperty("tone") @ExcludeMissing tone: JsonField<String> = JsonMissing.of(),
            ) : this(draft, step, additionalContext, styleUsername, tone, mutableMapOf())

            /**
             * Draft to rewrite without changing its facts.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun draft(): String = draft.getRequired("draft")

            /**
             * Expected to always return the following:
             * ```java
             * JsonValue.from("humanize")
             * ```
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonValue = step

            /**
             * List details to keep or add a note like "Write in Spanish". By default, the rewrite
             * keeps the original draft's language.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun additionalContext(): Optional<String> =
                additionalContext.getOptional("additionalContext")

            /**
             * Username whose saved style guides the rewrite.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun styleUsername(): Optional<String> = styleUsername.getOptional("styleUsername")

            /**
             * Tone to use for the revised draft.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun tone(): Optional<String> = tone.getOptional("tone")

            /**
             * Returns the raw JSON value of [draft].
             *
             * Unlike [draft], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("draft") @ExcludeMissing fun _draft(): JsonField<String> = draft

            /**
             * Returns the raw JSON value of [additionalContext].
             *
             * Unlike [additionalContext], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("additionalContext")
            @ExcludeMissing
            fun _additionalContext(): JsonField<String> = additionalContext

            /**
             * Returns the raw JSON value of [styleUsername].
             *
             * Unlike [styleUsername], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("styleUsername")
            @ExcludeMissing
            fun _styleUsername(): JsonField<String> = styleUsername

            /**
             * Returns the raw JSON value of [tone].
             *
             * Unlike [tone], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tone") @ExcludeMissing fun _tone(): JsonField<String> = tone

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of
                 * [ComposeHumanizeRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .draft()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeHumanizeRequest]. */
            class Builder internal constructor() {

                private var draft: JsonField<String>? = null
                private var step: JsonValue = JsonValue.from("humanize")
                private var additionalContext: JsonField<String> = JsonMissing.of()
                private var styleUsername: JsonField<String> = JsonMissing.of()
                private var tone: JsonField<String> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeHumanizeRequest: ComposeHumanizeRequest) = apply {
                    draft = composeHumanizeRequest.draft
                    step = composeHumanizeRequest.step
                    additionalContext = composeHumanizeRequest.additionalContext
                    styleUsername = composeHumanizeRequest.styleUsername
                    tone = composeHumanizeRequest.tone
                    additionalProperties =
                        composeHumanizeRequest.additionalProperties.toMutableMap()
                }

                /** Draft to rewrite without changing its facts. */
                fun draft(draft: String) = draft(JsonField.of(draft))

                /** Sets [Builder.draft] to an arbitrary JSON value. */
                fun draft(draft: JsonField<String>) = apply { this.draft = draft }

                /**
                 * Sets the field to an arbitrary JSON value.
                 *
                 * Defaults to the following:
                 * ```java
                 * JsonValue.from("humanize")
                 * ```
                 */
                fun step(step: JsonValue) = apply { this.step = step }

                /**
                 * List details to keep or add a note like "Write in Spanish". By default, the
                 * rewrite keeps the original draft's language.
                 */
                fun additionalContext(additionalContext: String) =
                    additionalContext(JsonField.of(additionalContext))

                /** Sets [Builder.additionalContext] to an arbitrary JSON value. */
                fun additionalContext(additionalContext: JsonField<String>) = apply {
                    this.additionalContext = additionalContext
                }

                /** Username whose saved style guides the rewrite. */
                fun styleUsername(styleUsername: String) =
                    styleUsername(JsonField.of(styleUsername))

                /** Sets [Builder.styleUsername] to an arbitrary JSON value. */
                fun styleUsername(styleUsername: JsonField<String>) = apply {
                    this.styleUsername = styleUsername
                }

                /** Tone to use for the revised draft. */
                fun tone(tone: String) = tone(JsonField.of(tone))

                /** Sets [Builder.tone] to an arbitrary JSON value. */
                fun tone(tone: JsonField<String>) = apply { this.tone = tone }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeHumanizeRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .draft()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeHumanizeRequest =
                    ComposeHumanizeRequest(
                        checkRequired("draft", draft),
                        step,
                        additionalContext,
                        styleUsername,
                        tone,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeHumanizeRequest = apply {
                if (validated) {
                    return@apply
                }

                draft()
                _step().let {
                    if (it != JsonValue.from("humanize")) {
                        throw XTwitterScraperInvalidDataException("'step' is invalid, received $it")
                    }
                }
                additionalContext()
                styleUsername()
                tone()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                (if (draft.asKnown().isPresent) 1 else 0) +
                    step.let { if (it == JsonValue.from("humanize")) 1 else 0 } +
                    (if (additionalContext.asKnown().isPresent) 1 else 0) +
                    (if (styleUsername.asKnown().isPresent) 1 else 0) +
                    (if (tone.asKnown().isPresent) 1 else 0)

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeHumanizeRequest &&
                    draft == other.draft &&
                    step == other.step &&
                    additionalContext == other.additionalContext &&
                    styleUsername == other.styleUsername &&
                    tone == other.tone &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    draft,
                    step,
                    additionalContext,
                    styleUsername,
                    tone,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeHumanizeRequest{draft=$draft, step=$step, additionalContext=$additionalContext, styleUsername=$styleUsername, tone=$tone, additionalProperties=$additionalProperties}"
        }

        /** Turn a topic into a sequence of connected posts. */
        class ComposeThreadRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val step: JsonValue,
            private val topic: JsonField<String>,
            private val additionalContext: JsonField<String>,
            private val count: JsonField<Long>,
            private val styleUsername: JsonField<String>,
            private val tone: JsonField<String>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("step") @ExcludeMissing step: JsonValue = JsonMissing.of(),
                @JsonProperty("topic") @ExcludeMissing topic: JsonField<String> = JsonMissing.of(),
                @JsonProperty("additionalContext")
                @ExcludeMissing
                additionalContext: JsonField<String> = JsonMissing.of(),
                @JsonProperty("count") @ExcludeMissing count: JsonField<Long> = JsonMissing.of(),
                @JsonProperty("styleUsername")
                @ExcludeMissing
                styleUsername: JsonField<String> = JsonMissing.of(),
                @JsonProperty("tone") @ExcludeMissing tone: JsonField<String> = JsonMissing.of(),
            ) : this(step, topic, additionalContext, count, styleUsername, tone, mutableMapOf())

            /**
             * Expected to always return the following:
             * ```java
             * JsonValue.from("thread")
             * ```
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonValue = step

            /**
             * Subject and facts for an ordered thread.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun topic(): String = topic.getRequired("topic")

            /**
             * Add facts or a language note like "Write in Spanish". By default, every post uses the
             * topic's language.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun additionalContext(): Optional<String> =
                additionalContext.getOptional("additionalContext")

            /**
             * Number of posts in the thread, from 2 to 7. The default is 3.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun count(): Optional<Long> = count.getOptional("count")

            /**
             * Username whose saved style applies to the whole thread.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun styleUsername(): Optional<String> = styleUsername.getOptional("styleUsername")

            /**
             * Tone to maintain across the posts.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun tone(): Optional<String> = tone.getOptional("tone")

            /**
             * Returns the raw JSON value of [topic].
             *
             * Unlike [topic], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("topic") @ExcludeMissing fun _topic(): JsonField<String> = topic

            /**
             * Returns the raw JSON value of [additionalContext].
             *
             * Unlike [additionalContext], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("additionalContext")
            @ExcludeMissing
            fun _additionalContext(): JsonField<String> = additionalContext

            /**
             * Returns the raw JSON value of [count].
             *
             * Unlike [count], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("count") @ExcludeMissing fun _count(): JsonField<Long> = count

            /**
             * Returns the raw JSON value of [styleUsername].
             *
             * Unlike [styleUsername], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("styleUsername")
            @ExcludeMissing
            fun _styleUsername(): JsonField<String> = styleUsername

            /**
             * Returns the raw JSON value of [tone].
             *
             * Unlike [tone], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tone") @ExcludeMissing fun _tone(): JsonField<String> = tone

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of [ComposeThreadRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .topic()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeThreadRequest]. */
            class Builder internal constructor() {

                private var step: JsonValue = JsonValue.from("thread")
                private var topic: JsonField<String>? = null
                private var additionalContext: JsonField<String> = JsonMissing.of()
                private var count: JsonField<Long> = JsonMissing.of()
                private var styleUsername: JsonField<String> = JsonMissing.of()
                private var tone: JsonField<String> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeThreadRequest: ComposeThreadRequest) = apply {
                    step = composeThreadRequest.step
                    topic = composeThreadRequest.topic
                    additionalContext = composeThreadRequest.additionalContext
                    count = composeThreadRequest.count
                    styleUsername = composeThreadRequest.styleUsername
                    tone = composeThreadRequest.tone
                    additionalProperties = composeThreadRequest.additionalProperties.toMutableMap()
                }

                /**
                 * Sets the field to an arbitrary JSON value.
                 *
                 * Defaults to the following:
                 * ```java
                 * JsonValue.from("thread")
                 * ```
                 */
                fun step(step: JsonValue) = apply { this.step = step }

                /** Subject and facts for an ordered thread. */
                fun topic(topic: String) = topic(JsonField.of(topic))

                /** Sets [Builder.topic] to an arbitrary JSON value. */
                fun topic(topic: JsonField<String>) = apply { this.topic = topic }

                /**
                 * Add facts or a language note like "Write in Spanish". By default, every post uses
                 * the topic's language.
                 */
                fun additionalContext(additionalContext: String) =
                    additionalContext(JsonField.of(additionalContext))

                /** Sets [Builder.additionalContext] to an arbitrary JSON value. */
                fun additionalContext(additionalContext: JsonField<String>) = apply {
                    this.additionalContext = additionalContext
                }

                /** Number of posts in the thread, from 2 to 7. The default is 3. */
                fun count(count: Long) = count(JsonField.of(count))

                /** Sets [Builder.count] to an arbitrary JSON value. */
                fun count(count: JsonField<Long>) = apply { this.count = count }

                /** Username whose saved style applies to the whole thread. */
                fun styleUsername(styleUsername: String) =
                    styleUsername(JsonField.of(styleUsername))

                /** Sets [Builder.styleUsername] to an arbitrary JSON value. */
                fun styleUsername(styleUsername: JsonField<String>) = apply {
                    this.styleUsername = styleUsername
                }

                /** Tone to maintain across the posts. */
                fun tone(tone: String) = tone(JsonField.of(tone))

                /** Sets [Builder.tone] to an arbitrary JSON value. */
                fun tone(tone: JsonField<String>) = apply { this.tone = tone }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeThreadRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .topic()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeThreadRequest =
                    ComposeThreadRequest(
                        step,
                        checkRequired("topic", topic),
                        additionalContext,
                        count,
                        styleUsername,
                        tone,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeThreadRequest = apply {
                if (validated) {
                    return@apply
                }

                _step().let {
                    if (it != JsonValue.from("thread")) {
                        throw XTwitterScraperInvalidDataException("'step' is invalid, received $it")
                    }
                }
                topic()
                additionalContext()
                count()
                styleUsername()
                tone()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                step.let { if (it == JsonValue.from("thread")) 1 else 0 } +
                    (if (topic.asKnown().isPresent) 1 else 0) +
                    (if (additionalContext.asKnown().isPresent) 1 else 0) +
                    (if (count.asKnown().isPresent) 1 else 0) +
                    (if (styleUsername.asKnown().isPresent) 1 else 0) +
                    (if (tone.asKnown().isPresent) 1 else 0)

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeThreadRequest &&
                    step == other.step &&
                    topic == other.topic &&
                    additionalContext == other.additionalContext &&
                    count == other.count &&
                    styleUsername == other.styleUsername &&
                    tone == other.tone &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    step,
                    topic,
                    additionalContext,
                    count,
                    styleUsername,
                    tone,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeThreadRequest{step=$step, topic=$topic, additionalContext=$additionalContext, count=$count, styleUsername=$styleUsername, tone=$tone, additionalProperties=$additionalProperties}"
        }

        /** Write several opening lines for the same topic. */
        class ComposeHooksRequest
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val step: JsonValue,
            private val topic: JsonField<String>,
            private val additionalContext: JsonField<String>,
            private val count: JsonField<Long>,
            private val styleUsername: JsonField<String>,
            private val tone: JsonField<String>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("step") @ExcludeMissing step: JsonValue = JsonMissing.of(),
                @JsonProperty("topic") @ExcludeMissing topic: JsonField<String> = JsonMissing.of(),
                @JsonProperty("additionalContext")
                @ExcludeMissing
                additionalContext: JsonField<String> = JsonMissing.of(),
                @JsonProperty("count") @ExcludeMissing count: JsonField<Long> = JsonMissing.of(),
                @JsonProperty("styleUsername")
                @ExcludeMissing
                styleUsername: JsonField<String> = JsonMissing.of(),
                @JsonProperty("tone") @ExcludeMissing tone: JsonField<String> = JsonMissing.of(),
            ) : this(step, topic, additionalContext, count, styleUsername, tone, mutableMapOf())

            /**
             * Expected to always return the following:
             * ```java
             * JsonValue.from("hooks")
             * ```
             */
            @JsonProperty("step") @ExcludeMissing fun _step(): JsonValue = step

            /**
             * Topic, trend or post for distinct openings.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun topic(): String = topic.getRequired("topic")

            /**
             * Add angles or a language note like "Write in Spanish". By default, every opening uses
             * the topic's language.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun additionalContext(): Optional<String> =
                additionalContext.getOptional("additionalContext")

            /**
             * Number of distinct openings, from 3 to 5. The default is 3.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun count(): Optional<Long> = count.getOptional("count")

            /**
             * Username whose saved style guides each opening.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun styleUsername(): Optional<String> = styleUsername.getOptional("styleUsername")

            /**
             * Tone for the opening lines.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun tone(): Optional<String> = tone.getOptional("tone")

            /**
             * Returns the raw JSON value of [topic].
             *
             * Unlike [topic], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("topic") @ExcludeMissing fun _topic(): JsonField<String> = topic

            /**
             * Returns the raw JSON value of [additionalContext].
             *
             * Unlike [additionalContext], this method doesn't throw if the JSON field has an
             * unexpected type.
             */
            @JsonProperty("additionalContext")
            @ExcludeMissing
            fun _additionalContext(): JsonField<String> = additionalContext

            /**
             * Returns the raw JSON value of [count].
             *
             * Unlike [count], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("count") @ExcludeMissing fun _count(): JsonField<Long> = count

            /**
             * Returns the raw JSON value of [styleUsername].
             *
             * Unlike [styleUsername], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("styleUsername")
            @ExcludeMissing
            fun _styleUsername(): JsonField<String> = styleUsername

            /**
             * Returns the raw JSON value of [tone].
             *
             * Unlike [tone], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("tone") @ExcludeMissing fun _tone(): JsonField<String> = tone

            @JsonAnySetter
            private fun putAdditionalProperty(key: String, value: JsonValue) {
                additionalProperties.put(key, value)
            }

            @JsonAnyGetter
            @ExcludeMissing
            fun _additionalProperties(): Map<String, JsonValue> =
                Collections.unmodifiableMap(additionalProperties)

            fun toBuilder() = Builder().from(this)

            companion object {

                /**
                 * Returns a mutable builder for constructing an instance of [ComposeHooksRequest].
                 *
                 * The following fields are required:
                 * ```java
                 * .topic()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [ComposeHooksRequest]. */
            class Builder internal constructor() {

                private var step: JsonValue = JsonValue.from("hooks")
                private var topic: JsonField<String>? = null
                private var additionalContext: JsonField<String> = JsonMissing.of()
                private var count: JsonField<Long> = JsonMissing.of()
                private var styleUsername: JsonField<String> = JsonMissing.of()
                private var tone: JsonField<String> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(composeHooksRequest: ComposeHooksRequest) = apply {
                    step = composeHooksRequest.step
                    topic = composeHooksRequest.topic
                    additionalContext = composeHooksRequest.additionalContext
                    count = composeHooksRequest.count
                    styleUsername = composeHooksRequest.styleUsername
                    tone = composeHooksRequest.tone
                    additionalProperties = composeHooksRequest.additionalProperties.toMutableMap()
                }

                /**
                 * Sets the field to an arbitrary JSON value.
                 *
                 * Defaults to the following:
                 * ```java
                 * JsonValue.from("hooks")
                 * ```
                 */
                fun step(step: JsonValue) = apply { this.step = step }

                /** Topic, trend or post for distinct openings. */
                fun topic(topic: String) = topic(JsonField.of(topic))

                /** Sets [Builder.topic] to an arbitrary JSON value. */
                fun topic(topic: JsonField<String>) = apply { this.topic = topic }

                /**
                 * Add angles or a language note like "Write in Spanish". By default, every opening
                 * uses the topic's language.
                 */
                fun additionalContext(additionalContext: String) =
                    additionalContext(JsonField.of(additionalContext))

                /** Sets [Builder.additionalContext] to an arbitrary JSON value. */
                fun additionalContext(additionalContext: JsonField<String>) = apply {
                    this.additionalContext = additionalContext
                }

                /** Number of distinct openings, from 3 to 5. The default is 3. */
                fun count(count: Long) = count(JsonField.of(count))

                /** Sets [Builder.count] to an arbitrary JSON value. */
                fun count(count: JsonField<Long>) = apply { this.count = count }

                /** Username whose saved style guides each opening. */
                fun styleUsername(styleUsername: String) =
                    styleUsername(JsonField.of(styleUsername))

                /** Sets [Builder.styleUsername] to an arbitrary JSON value. */
                fun styleUsername(styleUsername: JsonField<String>) = apply {
                    this.styleUsername = styleUsername
                }

                /** Tone for the opening lines. */
                fun tone(tone: String) = tone(JsonField.of(tone))

                /** Sets [Builder.tone] to an arbitrary JSON value. */
                fun tone(tone: JsonField<String>) = apply { this.tone = tone }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [ComposeHooksRequest].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .topic()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): ComposeHooksRequest =
                    ComposeHooksRequest(
                        step,
                        checkRequired("topic", topic),
                        additionalContext,
                        count,
                        styleUsername,
                        tone,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): ComposeHooksRequest = apply {
                if (validated) {
                    return@apply
                }

                _step().let {
                    if (it != JsonValue.from("hooks")) {
                        throw XTwitterScraperInvalidDataException("'step' is invalid, received $it")
                    }
                }
                topic()
                additionalContext()
                count()
                styleUsername()
                tone()
                validated = true
            }

            fun isValid(): Boolean =
                try {
                    validate()
                    true
                } catch (e: XTwitterScraperInvalidDataException) {
                    false
                }

            @JvmSynthetic
            internal fun validity(): Int =
                step.let { if (it == JsonValue.from("hooks")) 1 else 0 } +
                    (if (topic.asKnown().isPresent) 1 else 0) +
                    (if (additionalContext.asKnown().isPresent) 1 else 0) +
                    (if (count.asKnown().isPresent) 1 else 0) +
                    (if (styleUsername.asKnown().isPresent) 1 else 0) +
                    (if (tone.asKnown().isPresent) 1 else 0)

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is ComposeHooksRequest &&
                    step == other.step &&
                    topic == other.topic &&
                    additionalContext == other.additionalContext &&
                    count == other.count &&
                    styleUsername == other.styleUsername &&
                    tone == other.tone &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(
                    step,
                    topic,
                    additionalContext,
                    count,
                    styleUsername,
                    tone,
                    additionalProperties,
                )
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "ComposeHooksRequest{step=$step, topic=$topic, additionalContext=$additionalContext, count=$count, styleUsername=$styleUsername, tone=$tone, additionalProperties=$additionalProperties}"
        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is ComposeCreateParams &&
            body == other.body &&
            additionalHeaders == other.additionalHeaders &&
            additionalQueryParams == other.additionalQueryParams
    }

    override fun hashCode(): Int = Objects.hash(body, additionalHeaders, additionalQueryParams)

    override fun toString() =
        "ComposeCreateParams{body=$body, additionalHeaders=$additionalHeaders, additionalQueryParams=$additionalQueryParams}"
}
