// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.x.accountconnectionchallenges

import com.fasterxml.jackson.annotation.JsonAnyGetter
import com.fasterxml.jackson.annotation.JsonAnySetter
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.x_twitter_scraper.api.core.Enum
import com.x_twitter_scraper.api.core.ExcludeMissing
import com.x_twitter_scraper.api.core.JsonField
import com.x_twitter_scraper.api.core.JsonMissing
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.checkRequired
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import java.time.OffsetDateTime
import java.util.Collections
import java.util.Objects
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

/** The connected account or the next email challenge. */
class AccountConnectionChallengeSubmitResponse
@JsonCreator(mode = JsonCreator.Mode.DISABLED)
private constructor(
    private val id: JsonField<String>,
    private val createdAt: JsonField<OffsetDateTime>,
    private val health: JsonField<Health>,
    private val status: JsonValue,
    private val xUserId: JsonField<String>,
    private val xUsername: JsonField<String>,
    private val object_: JsonField<Object>,
    private val expiresAt: JsonField<OffsetDateTime>,
    private val message: JsonField<String>,
    private val username: JsonField<String>,
    private val challengeId: JsonField<String>,
    private val additionalProperties: MutableMap<String, JsonValue>,
) {

    @JsonCreator
    private constructor(
        @JsonProperty("id") @ExcludeMissing id: JsonField<String> = JsonMissing.of(),
        @JsonProperty("createdAt")
        @ExcludeMissing
        createdAt: JsonField<OffsetDateTime> = JsonMissing.of(),
        @JsonProperty("health") @ExcludeMissing health: JsonField<Health> = JsonMissing.of(),
        @JsonProperty("status") @ExcludeMissing status: JsonValue = JsonMissing.of(),
        @JsonProperty("xUserId") @ExcludeMissing xUserId: JsonField<String> = JsonMissing.of(),
        @JsonProperty("xUsername") @ExcludeMissing xUsername: JsonField<String> = JsonMissing.of(),
        @JsonProperty("object") @ExcludeMissing object_: JsonField<Object> = JsonMissing.of(),
        @JsonProperty("expiresAt")
        @ExcludeMissing
        expiresAt: JsonField<OffsetDateTime> = JsonMissing.of(),
        @JsonProperty("message") @ExcludeMissing message: JsonField<String> = JsonMissing.of(),
        @JsonProperty("username") @ExcludeMissing username: JsonField<String> = JsonMissing.of(),
        @JsonProperty("challengeId")
        @ExcludeMissing
        challengeId: JsonField<String> = JsonMissing.of(),
    ) : this(
        id,
        createdAt,
        health,
        status,
        xUserId,
        xUsername,
        object_,
        expiresAt,
        message,
        username,
        challengeId,
        mutableMapOf(),
    )

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun id(): String = id.getRequired("id")

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun createdAt(): OffsetDateTime = createdAt.getRequired("createdAt")

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun health(): Health = health.getRequired("health")

    /** Returns `active` or `requires_email_code`. */
    @JsonProperty("status") @ExcludeMissing fun _status(): JsonValue = status

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun xUserId(): String = xUserId.getRequired("xUserId")

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun xUsername(): String = xUsername.getRequired("xUsername")

    /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
    fun object_(): Optional<Object> = object_.getOptional("object")

    /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
    fun expiresAt(): Optional<OffsetDateTime> = expiresAt.getOptional("expiresAt")

    /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
    fun message(): Optional<String> = message.getOptional("message")

    /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
    fun username(): Optional<String> = username.getOptional("username")

    /**
     * Returns the raw JSON value of [id].
     *
     * Unlike [id], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("id") @ExcludeMissing fun _id(): JsonField<String> = id

    /**
     * Returns the raw JSON value of [createdAt].
     *
     * Unlike [createdAt], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("createdAt")
    @ExcludeMissing
    fun _createdAt(): JsonField<OffsetDateTime> = createdAt

    /**
     * Returns the raw JSON value of [health].
     *
     * Unlike [health], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("health") @ExcludeMissing fun _health(): JsonField<Health> = health

    /**
     * Returns the raw JSON value of [xUserId].
     *
     * Unlike [xUserId], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("xUserId") @ExcludeMissing fun _xUserId(): JsonField<String> = xUserId

    /**
     * Returns the raw JSON value of [xUsername].
     *
     * Unlike [xUsername], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("xUsername") @ExcludeMissing fun _xUsername(): JsonField<String> = xUsername

    /**
     * Returns the raw JSON value of [object_].
     *
     * Unlike [object_], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("object") @ExcludeMissing fun _object_(): JsonField<Object> = object_

    /**
     * Returns the raw JSON value of [expiresAt].
     *
     * Unlike [expiresAt], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("expiresAt")
    @ExcludeMissing
    fun _expiresAt(): JsonField<OffsetDateTime> = expiresAt

    /**
     * Returns the raw JSON value of [message].
     *
     * Unlike [message], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("message") @ExcludeMissing fun _message(): JsonField<String> = message

    /**
     * Returns the raw JSON value of [username].
     *
     * Unlike [username], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("username") @ExcludeMissing fun _username(): JsonField<String> = username

    fun challengeId(): Optional<String> = challengeId.getOptional("challengeId")

    @JsonProperty("challengeId") @ExcludeMissing fun _challengeId(): JsonField<String> = challengeId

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
         * [AccountConnectionChallengeSubmitResponse].
         *
         * An active account needs the fields below. A new challenge needs `id`, `challengeId`,
         * `object`, `expiresAt`, `message`, `username` and `status` set to `requires_email_code`.
         *
         * ```java
         * .id()
         * .createdAt()
         * .health()
         * .xUserId()
         * .xUsername()
         * ```
         */
        @JvmStatic fun builder() = Builder()
    }

    /** A builder for [AccountConnectionChallengeSubmitResponse]. */
    class Builder internal constructor() {

        private var id: JsonField<String>? = null
        private var createdAt: JsonField<OffsetDateTime>? = null
        private var health: JsonField<Health>? = null
        private var status: JsonValue = JsonValue.from("active")
        private var xUserId: JsonField<String>? = null
        private var xUsername: JsonField<String>? = null
        private var object_: JsonField<Object> = JsonMissing.of()
        private var expiresAt: JsonField<OffsetDateTime> = JsonMissing.of()
        private var message: JsonField<String> = JsonMissing.of()
        private var username: JsonField<String> = JsonMissing.of()
        private var challengeId: JsonField<String> = JsonMissing.of()
        private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

        @JvmSynthetic
        internal fun from(
            accountConnectionChallengeSubmitResponse: AccountConnectionChallengeSubmitResponse
        ) = apply {
            id = accountConnectionChallengeSubmitResponse.id
            createdAt = accountConnectionChallengeSubmitResponse.createdAt
            health = accountConnectionChallengeSubmitResponse.health
            status = accountConnectionChallengeSubmitResponse.status
            xUserId = accountConnectionChallengeSubmitResponse.xUserId
            xUsername = accountConnectionChallengeSubmitResponse.xUsername
            object_ = accountConnectionChallengeSubmitResponse.object_
            expiresAt = accountConnectionChallengeSubmitResponse.expiresAt
            message = accountConnectionChallengeSubmitResponse.message
            username = accountConnectionChallengeSubmitResponse.username
            challengeId = accountConnectionChallengeSubmitResponse.challengeId
            additionalProperties =
                accountConnectionChallengeSubmitResponse.additionalProperties.toMutableMap()
        }

        fun id(id: String) = id(JsonField.of(id))

        /** Sets [Builder.id] to an arbitrary JSON value. */
        fun id(id: JsonField<String>) = apply { this.id = id }

        fun createdAt(createdAt: OffsetDateTime) = createdAt(JsonField.of(createdAt))

        /** Sets [Builder.createdAt] to an arbitrary JSON value. */
        fun createdAt(createdAt: JsonField<OffsetDateTime>) = apply { this.createdAt = createdAt }

        fun health(health: Health) = health(JsonField.of(health))

        /** Sets [Builder.health] to an arbitrary JSON value. */
        fun health(health: JsonField<Health>) = apply { this.health = health }

        /**
         * Sets the field to an arbitrary JSON value.
         *
         * Defaults to the following:
         * ```java
         * JsonValue.from("active")
         * ```
         */
        fun status(status: JsonValue) = apply { this.status = status }

        fun xUserId(xUserId: String) = xUserId(JsonField.of(xUserId))

        /** Sets [Builder.xUserId] to an arbitrary JSON value. */
        fun xUserId(xUserId: JsonField<String>) = apply { this.xUserId = xUserId }

        fun xUsername(xUsername: String) = xUsername(JsonField.of(xUsername))

        /** Sets [Builder.xUsername] to an arbitrary JSON value. */
        fun xUsername(xUsername: JsonField<String>) = apply { this.xUsername = xUsername }

        fun object_(object_: Object) = object_(JsonField.of(object_))

        /** Sets [Builder.object_] to an arbitrary JSON value. */
        fun object_(object_: JsonField<Object>) = apply { this.object_ = object_ }

        fun expiresAt(expiresAt: OffsetDateTime) = expiresAt(JsonField.of(expiresAt))

        /** Sets [Builder.expiresAt] to an arbitrary JSON value. */
        fun expiresAt(expiresAt: JsonField<OffsetDateTime>) = apply { this.expiresAt = expiresAt }

        fun message(message: String) = message(JsonField.of(message))

        /** Sets [Builder.message] to an arbitrary JSON value. */
        fun message(message: JsonField<String>) = apply { this.message = message }

        fun username(username: String) = username(JsonField.of(username))

        /** Sets [Builder.username] to an arbitrary JSON value. */
        fun username(username: JsonField<String>) = apply { this.username = username }

        fun challengeId(challengeId: String) = challengeId(JsonField.of(challengeId))

        fun challengeId(challengeId: JsonField<String>) = apply { this.challengeId = challengeId }

        fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
            this.additionalProperties.clear()
            putAllAdditionalProperties(additionalProperties)
        }

        fun putAdditionalProperty(key: String, value: JsonValue) = apply {
            additionalProperties.put(key, value)
        }

        fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
            this.additionalProperties.putAll(additionalProperties)
        }

        fun removeAdditionalProperty(key: String) = apply { additionalProperties.remove(key) }

        fun removeAllAdditionalProperties(keys: Set<String>) = apply {
            keys.forEach(::removeAdditionalProperty)
        }

        /**
         * Returns an immutable instance of [AccountConnectionChallengeSubmitResponse].
         *
         * Further updates to this [Builder] will not mutate the returned instance.
         *
         * An active account needs the fields below. A new challenge needs `id`, `challengeId`,
         * `object`, `expiresAt`, `message`, `username` and `status` set to `requires_email_code`.
         *
         * ```java
         * .id()
         * .createdAt()
         * .health()
         * .xUserId()
         * .xUsername()
         * ```
         *
         * @throws IllegalStateException if any required field is unset.
         */
        fun build(): AccountConnectionChallengeSubmitResponse {
            val challenge = status == JsonValue.from("requires_email_code")
            return AccountConnectionChallengeSubmitResponse(
                    checkRequired("id", id),
                    if (challenge) createdAt ?: JsonMissing.of()
                    else checkRequired("createdAt", createdAt),
                    if (challenge) health ?: JsonMissing.of() else checkRequired("health", health),
                    status,
                    if (challenge) xUserId ?: JsonMissing.of()
                    else checkRequired("xUserId", xUserId),
                    if (challenge) xUsername ?: JsonMissing.of()
                    else checkRequired("xUsername", xUsername),
                    object_,
                    expiresAt,
                    message,
                    username,
                    challengeId,
                    additionalProperties.toMutableMap(),
                )
                .also { if (challenge) it.validate() }
        }
    }

    private var validated: Boolean = false

    /**
     * Validates that the types of all values in this object match their expected types recursively.
     *
     * This method is _not_ forwards compatible with new types from the API for existing fields.
     *
     * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't match
     *   its expected type.
     */
    fun validate(): AccountConnectionChallengeSubmitResponse = apply {
        if (validated) {
            return@apply
        }

        id()
        when (_status()) {
            JsonValue.from("active") -> {
                createdAt()
                health().validate()
                xUserId()
                xUsername()
                object_().ifPresent { it.validate() }
                expiresAt()
                message()
                username()
                challengeId()
            }
            JsonValue.from("requires_email_code") -> {
                object_.getRequired("object").validate()
                expiresAt.getRequired("expiresAt")
                message.getRequired("message")
                username.getRequired("username")
                challengeId.getRequired("challengeId")
            }
            else ->
                throw XTwitterScraperInvalidDataException(
                    "Invalid challenge submission status $status"
                )
        }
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
        (if (challengeId.asKnown().isPresent) 1 else 0) +
            (if (id.asKnown().isPresent) 1 else 0) +
            (if (createdAt.asKnown().isPresent) 1 else 0) +
            (health.asKnown().getOrNull()?.validity() ?: 0) +
            status.let {
                if (it == JsonValue.from("active") || it == JsonValue.from("requires_email_code")) 1
                else 0
            } +
            (if (xUserId.asKnown().isPresent) 1 else 0) +
            (if (xUsername.asKnown().isPresent) 1 else 0) +
            (object_.asKnown().getOrNull()?.validity() ?: 0) +
            (if (expiresAt.asKnown().isPresent) 1 else 0) +
            (if (message.asKnown().isPresent) 1 else 0) +
            (if (username.asKnown().isPresent) 1 else 0)

    class Health @JsonCreator private constructor(private val value: JsonField<String>) : Enum {

        /** Returns this class instance's raw value. */
        @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

        companion object {

            @JvmField val HEALTHY = of("healthy")

            @JvmField val LOCKED = of("locked")

            @JvmField val NEEDS_REAUTH = of("needsReauth")

            @JvmField val RECOVERING = of("recovering")

            @JvmField val SUSPENDED = of("suspended")

            @JvmField val TEMPORARY_ISSUE = of("temporaryIssue")

            @JvmStatic fun of(value: String) = Health(JsonField.of(value))
        }

        /** An enum containing [Health]'s known values. */
        enum class Known {
            HEALTHY,
            LOCKED,
            NEEDS_REAUTH,
            RECOVERING,
            SUSPENDED,
            TEMPORARY_ISSUE,
        }

        /**
         * An enum containing [Health]'s known values, as well as an [_UNKNOWN] member.
         *
         * An instance of [Health] can contain an unknown value in a couple of cases:
         * - It was deserialized from data that doesn't match any known member. For example, if the
         *   SDK is on an older version than the API, then the API may respond with new members that
         *   the SDK is unaware of.
         * - It was constructed with an arbitrary value using the [of] method.
         */
        enum class Value {
            HEALTHY,
            LOCKED,
            NEEDS_REAUTH,
            RECOVERING,
            SUSPENDED,
            TEMPORARY_ISSUE,
            /** An enum member indicating that [Health] was instantiated with an unknown value. */
            _UNKNOWN,
        }

        /**
         * Returns an enum member corresponding to this class instance's value, or [Value._UNKNOWN]
         * if the class was instantiated with an unknown value.
         */
        fun value(): Value =
            when (this) {
                HEALTHY -> Value.HEALTHY
                LOCKED -> Value.LOCKED
                NEEDS_REAUTH -> Value.NEEDS_REAUTH
                RECOVERING -> Value.RECOVERING
                SUSPENDED -> Value.SUSPENDED
                TEMPORARY_ISSUE -> Value.TEMPORARY_ISSUE
                else -> Value._UNKNOWN
            }

        /**
         * Returns an enum member corresponding to this class instance's value.
         *
         * @throws XTwitterScraperInvalidDataException if this class instance's value is a not a
         *   known member.
         */
        fun known(): Known =
            when (this) {
                HEALTHY -> Known.HEALTHY
                LOCKED -> Known.LOCKED
                NEEDS_REAUTH -> Known.NEEDS_REAUTH
                RECOVERING -> Known.RECOVERING
                SUSPENDED -> Known.SUSPENDED
                TEMPORARY_ISSUE -> Known.TEMPORARY_ISSUE
                else -> throw XTwitterScraperInvalidDataException("Unknown Health: $value")
            }

        /**
         * Returns this class instance's primitive wire representation.
         *
         * @throws XTwitterScraperInvalidDataException if this class instance's value does not have
         *   the expected primitive type.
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
         * This method is _not_ forwards compatible with new types from the API for existing fields.
         *
         * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
         *   match its expected type.
         */
        fun validate(): Health = apply {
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

            return other is Health && value == other.value
        }

        override fun hashCode() = value.hashCode()

        override fun toString() = value.toString()
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is AccountConnectionChallengeSubmitResponse &&
            id == other.id &&
            createdAt == other.createdAt &&
            health == other.health &&
            status == other.status &&
            xUserId == other.xUserId &&
            xUsername == other.xUsername &&
            object_ == other.object_ &&
            expiresAt == other.expiresAt &&
            message == other.message &&
            username == other.username &&
            challengeId == other.challengeId &&
            additionalProperties == other.additionalProperties
    }

    private val hashCode: Int by lazy {
        Objects.hash(
            id,
            createdAt,
            health,
            status,
            xUserId,
            xUsername,
            object_,
            expiresAt,
            message,
            username,
            challengeId,
            additionalProperties,
        )
    }

    override fun hashCode(): Int = hashCode

    override fun toString() =
        "AccountConnectionChallengeSubmitResponse{id=$id, createdAt=$createdAt, health=$health, status=$status, xUserId=$xUserId, xUsername=$xUsername, object_=$object_, expiresAt=$expiresAt, message=$message, username=$username, challengeId=$challengeId, additionalProperties=$additionalProperties}"

    class Object @JsonCreator private constructor(private val value: JsonField<String>) : Enum {

        /** Returns this class instance's raw value. */
        @com.fasterxml.jackson.annotation.JsonValue fun _value(): JsonField<String> = value

        companion object {

            @JvmField val X_ACCOUNT_CONNECTION_CHALLENGE = of("x_account_connection_challenge")

            @JvmStatic fun of(value: String) = Object(JsonField.of(value))
        }

        /** An enum containing [Object]'s known values. */
        enum class Known {
            X_ACCOUNT_CONNECTION_CHALLENGE
        }

        /**
         * An enum containing [Object]'s known values, as well as an [_UNKNOWN] member.
         *
         * An instance of [Object] can contain an unknown value in a couple of cases:
         * - It was deserialized from data that doesn't match any known member. For example, if the
         *   SDK is on an older version than the API, then the API may respond with new members that
         *   the SDK is unaware of.
         * - It was constructed with an arbitrary value using the [of] method.
         */
        enum class Value {
            X_ACCOUNT_CONNECTION_CHALLENGE,
            /** An enum member indicating that [Object] was instantiated with an unknown value. */
            _UNKNOWN,
        }

        /**
         * Returns an enum member corresponding to this class instance's value, or [Value._UNKNOWN]
         * if the class was instantiated with an unknown value.
         */
        fun value(): Value =
            when (this) {
                X_ACCOUNT_CONNECTION_CHALLENGE -> Value.X_ACCOUNT_CONNECTION_CHALLENGE
                else -> Value._UNKNOWN
            }

        /**
         * Returns an enum member corresponding to this class instance's value.
         *
         * @throws XTwitterScraperInvalidDataException if this class instance's value is a not a
         *   known member.
         */
        fun known(): Known =
            when (this) {
                X_ACCOUNT_CONNECTION_CHALLENGE -> Known.X_ACCOUNT_CONNECTION_CHALLENGE
                else -> throw XTwitterScraperInvalidDataException("Unknown Object: $value")
            }

        /**
         * Returns this class instance's primitive wire representation.
         *
         * @throws XTwitterScraperInvalidDataException if this class instance's value does not have
         *   the expected primitive type.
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
         * This method is _not_ forwards compatible with new types from the API for existing fields.
         *
         * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
         *   match its expected type.
         */
        fun validate(): Object = apply {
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

            return other is Object && value == other.value
        }

        override fun hashCode() = value.hashCode()

        override fun toString() = value.toString()
    }
}
