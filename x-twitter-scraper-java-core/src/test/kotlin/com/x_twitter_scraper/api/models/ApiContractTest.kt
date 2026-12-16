// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models

import com.fasterxml.jackson.databind.node.ObjectNode
import com.fasterxml.jackson.module.kotlin.readValue
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import com.x_twitter_scraper.api.models.monitors.keywords.KeywordCreateParams
import com.x_twitter_scraper.api.models.monitors.keywords.KeywordUpdateParams
import com.x_twitter_scraper.api.models.x.accountconnectionattempts.AccountConnectionAttemptRetrieveResponse
import com.x_twitter_scraper.api.models.x.accountconnectionchallenges.AccountConnectionChallengeSubmitResponse
import com.x_twitter_scraper.api.models.x.accounts.AccountCreateResponse
import com.x_twitter_scraper.api.models.x.accounts.AccountReauthResponse
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test

internal class ApiContractTest {
    private val mapper = jsonMapper()

    @Test
    fun challengeIdSurvivesEveryConnectionResponse() {
        val json =
            """{
            "id":"xch_123", "challengeId":"xch_123", "object":"x_account_connection_challenge",
            "status":"requires_email_code", "expiresAt":"2026-05-08T12:10:00Z",
            "message":"Enter a code", "username":"example"
        }"""
        val created = mapper.readValue<AccountCreateResponse>(json).validate()
        val reauth = mapper.readValue<AccountReauthResponse>(json).validate()
        val attempt = mapper.readValue<AccountConnectionAttemptRetrieveResponse>(json).validate()
        val submit = mapper.readValue<AccountConnectionChallengeSubmitResponse>(json).validate()

        assertThat(created.asXAccountConnectionChallenge().challengeId()).isEqualTo("xch_123")
        assertThat(reauth.asXAccountConnectionChallenge().challengeId()).isEqualTo("xch_123")
        assertThat(attempt.asRequiresEmailCode().challengeId()).isEqualTo("xch_123")
        assertThat(submit.challengeId()).contains("xch_123")
        assertThat(submit.toBuilder().build()).isEqualTo(submit)
        assertThat(mapper.readTree(mapper.writeValueAsString(submit)))
            .isEqualTo(mapper.readTree(json))
        val incomplete = mapper.readValue<ObjectNode>(json)
        incomplete.remove("challengeId")
        assertThat(
                mapper
                    .readValue<AccountConnectionChallengeSubmitResponse>(incomplete.toString())
                    .isValid()
            )
            .isFalse()
    }

    @Test
    fun failedAttemptCarriesAnOptionalDelayInMilliseconds() {
        val json =
            """{"id":"xatt_1","object":"x_account_connection_attempt","status":"failed","retryable":true,"error":"service_unavailable"}"""
        val failed =
            mapper.readValue<AccountConnectionAttemptRetrieveResponse>(json).validate().asFailed()
        assertThat(failed.retryAfterMs()).isEmpty
        for (delay in listOf(1L, 300000L, 9007199254740991L)) {
            val value = failed.toBuilder().retryAfterMs(delay).build()
            val wire = mapper.writeValueAsString(value)
            assertThat(mapper.readTree(wire)["retryAfterMs"].longValue()).isEqualTo(delay)
            assertThat(mapper.readValue<AccountConnectionAttemptRetrieveResponse>(wire).asFailed())
                .isEqualTo(value)
        }
    }

    @Test
    fun keywordFiltersUseOnlySupportedPostEvents() {
        val create =
            KeywordCreateParams.builder()
                .query("example")
                .addEventType(KeywordEventType.TWEET_QUOTE)
                .addEventType(EventType.TWEET_NEW)
                .build()
        assertThat(
                mapper.readTree(mapper.writeValueAsString(create._body()))["eventTypes"].map {
                    it.asText()
                }
            )
            .containsExactly("tweet.quote", "tweet.new")
        assertThatThrownBy {
                KeywordUpdateParams.builder().id("42").addEventType(EventType.TWEET_DELETED).build()
            }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        assertThatThrownBy {
                KeywordCreateParams.builder()
                    .query("example")
                    .eventTypes(listOf(EventType.FOLLOWER_ADDED))
                    .build()
            }
            .isInstanceOf(XTwitterScraperInvalidDataException::class.java)
        assertThat(EventType.FOLLOWER_ADDED.validate()).isEqualTo(EventType.FOLLOWER_ADDED)
        val future = mapper.readValue<KeywordEventType>("\"tweet.future\"")
        assertThat(future.value()).isEqualTo(EventType.Value._UNKNOWN)
        assertThat(future.isValid()).isFalse()
        assertThat(mapper.writeValueAsString(future)).isEqualTo("\"tweet.future\"")
    }

    @Test
    fun skippedPostEntriesNeedBothTheInputAndTheReason() {
        for (incomplete in
            listOf("""{"entry":"x.com/example"}""", """{"reason":"Profile URL"}""")) {
            val error =
                mapper.readValue<Error>("""{"error":"invalid_tweet_id","skipped":[$incomplete]}""")
            assertThat(error.isValid()).isFalse()
        }
    }

    @Test
    fun errorDetailsRoundTripInBothContracts() {
        val json =
            """{
          "error":{"type":"invalid_request_error","code":"unsupported_cursor_parameter",
            "message":"Invalid cursor","reason":"invalid_parameter","next_step":"Use cursor"},
          "parameter":"after", "required":["source","target"], "requiredPermission":"connectsXAccounts",
          "skipped":[{"entry":"x.com/example","reason":"Profile URL"}]
        }"""
        val error = mapper.readValue<Error>(json).validate()
        val details = error.error().asStructured()
        assertThat(details.reason()).contains("invalid_parameter")
        assertThat(details.nextStep()).contains("Use cursor")
        assertThat(error.parameter()).contains("after")
        assertThat(error.required().get()).containsExactly("source", "target")
        assertThat(error.requiredPermission())
            .contains(Error.RequiredPermission.CONNECTS_X_ACCOUNTS)
        val later =
            error.toBuilder().requiredPermission(Error.RequiredPermission.of("future")).build()
        assertThat(later.requiredPermission().get().asString()).isEqualTo("future")
        assertThat(later.isValid()).isFalse()
        assertThat(error.skipped().get().single().entry()).contains("x.com/example")
        assertThat(error.skipped().get().single().reason()).contains("Profile URL")
        assertThat(mapper.readTree(mapper.writeValueAsString(error.toBuilder().build())))
            .isEqualTo(mapper.readTree(json))
        for (code in listOf("unsupported_cursor_parameter", "x_username_taken")) {
            assertThat(
                    mapper
                        .readValue<Error>("""{"error":"$code"}""")
                        .validate()
                        .error()
                        .asLegacyErrorCode()
                        .asString()
                )
                .isEqualTo(code)
            assertThat(Error.InnerError.StructuredError.Code.of(code).validate().asString())
                .isEqualTo(code)
        }
    }
}
