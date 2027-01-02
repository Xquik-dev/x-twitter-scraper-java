// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api

import com.github.tomakehurst.wiremock.client.WireMock.delete
import com.github.tomakehurst.wiremock.client.WireMock.deleteRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.stubFor
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.verify
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo
import com.github.tomakehurst.wiremock.junit5.WireMockTest
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClientAsync
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.models.CommunityAnalyticsMetric
import com.x_twitter_scraper.api.models.EmbeddedTweet
import com.x_twitter_scraper.api.models.Error
import com.x_twitter_scraper.api.models.PaginatedTweets
import com.x_twitter_scraper.api.models.SearchTweet
import com.x_twitter_scraper.api.models.UserProfile
import com.x_twitter_scraper.api.models.account.AccountClearXIdentityParams
import com.x_twitter_scraper.api.models.account.AccountRetrieveResponse
import com.x_twitter_scraper.api.models.credits.CreditRetrieveTopupStatusResponse
import com.x_twitter_scraper.api.models.credits.CreditTopupBalanceResponse
import com.x_twitter_scraper.api.models.draws.DrawExportParams
import com.x_twitter_scraper.api.models.events.Event
import com.x_twitter_scraper.api.models.events.EventDetail
import com.x_twitter_scraper.api.models.extractions.ExtractionExportResultsParams
import com.x_twitter_scraper.api.models.x.XGetArticleResponse
import com.x_twitter_scraper.api.models.x.accounts.AccountReauthParams
import com.x_twitter_scraper.api.models.x.communities.CommunityRetrieveInfoResponse
import com.x_twitter_scraper.api.models.x.sports.SportsGamePosts
import com.x_twitter_scraper.api.models.x.tweets.TweetAuthor
import com.x_twitter_scraper.api.models.x.tweets.TweetCreateResponse
import com.x_twitter_scraper.api.models.x.tweets.TweetDetail
import com.x_twitter_scraper.api.models.x.tweets.TweetGetInsightsResponse
import com.x_twitter_scraper.api.models.x.tweets.TweetGetRepliesResponse
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchResponse
import com.x_twitter_scraper.api.models.x.users.FollowerAudit
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock

@WireMockTest
@ResourceLock("https://github.com/wiremock/wiremock/issues/169")
internal class OpenApiParityModelsTest {

    private fun <T> parse(json: String, type: Class<T>): T = jsonMapper().readValue(json, type)

    @Test
    fun clearXIdentity_syncAndAsyncOverloadsAndRawResponses(wmRuntimeInfo: WireMockRuntimeInfo) {
        stubFor(
            delete(urlPathEqualTo("/account/x-identity")).willReturn(okJson("{\"success\":true}"))
        )

        val syncClient =
            XTwitterScraperOkHttpClient.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("test-key")
                .build()
        val asyncClient =
            XTwitterScraperOkHttpClientAsync.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("test-key")
                .build()
        try {
            val params = AccountClearXIdentityParams.none()
            val options = RequestOptions.none()
            val expected = JsonValue.from(true)
            val syncAccount = syncClient.account()
            val asyncAccount = asyncClient.account()

            assertThat(syncAccount.clearXIdentity()._success()).isEqualTo(expected)
            assertThat(syncAccount.clearXIdentity(params)._success()).isEqualTo(expected)
            assertThat(syncAccount.clearXIdentity(options)._success()).isEqualTo(expected)
            assertThat(syncAccount.clearXIdentity(params, options)._success()).isEqualTo(expected)
            syncAccount.withRawResponse().clearXIdentity().use {
                assertThat(it.parse()._success()).isEqualTo(expected)
            }
            syncAccount.withRawResponse().clearXIdentity(params).use {
                assertThat(it.parse()._success()).isEqualTo(expected)
            }
            syncAccount.withRawResponse().clearXIdentity(options).use {
                assertThat(it.parse()._success()).isEqualTo(expected)
            }

            assertThat(asyncAccount.clearXIdentity().get()._success()).isEqualTo(expected)
            assertThat(asyncAccount.clearXIdentity(params).get()._success()).isEqualTo(expected)
            assertThat(asyncAccount.clearXIdentity(options).get()._success()).isEqualTo(expected)
            assertThat(asyncAccount.clearXIdentity(params, options).get()._success())
                .isEqualTo(expected)
            asyncAccount.withRawResponse().clearXIdentity().get().use {
                assertThat(it.parse()._success()).isEqualTo(expected)
            }
            asyncAccount.withRawResponse().clearXIdentity(params).get().use {
                assertThat(it.parse()._success()).isEqualTo(expected)
            }
            asyncAccount.withRawResponse().clearXIdentity(options).get().use {
                assertThat(it.parse()._success()).isEqualTo(expected)
            }

            verify(14, deleteRequestedFor(urlPathEqualTo("/account/x-identity")))
        } finally {
            syncClient.close()
            asyncClient.close()
        }
    }

    @Test
    fun parityFields_roundTripAcrossModelsAndParams() {
        val billingJson = """{"creditsPerMonitorHour":{"account":"5","keyword":"2","post":"3"}}"""
        val monitorBilling = parse(billingJson, AccountRetrieveResponse.MonitorBilling::class.java)
        assertThat(monitorBilling.creditsPerMonitorHour()).isPresent()
        assertThat(monitorBilling.creditsPerMonitorHour().get().account()).isEqualTo("5")

        val reauthParams =
            AccountReauthParams.builder()
                .id("acc_1")
                .password("pw")
                .manualUnlockConfirmed(true)
                .build()
        assertThat(reauthParams.manualUnlockConfirmed()).contains(true)

        assertThat(DrawExportParams.Format.HTML.asString()).isEqualTo("html")
        assertThat(ExtractionExportResultsParams.Format.HTML.asString()).isEqualTo("html")

        val topupJson =
            """{"status_url":"/credits/topup/t1","status":"processing","poll_after_seconds":null,"maxPollAttempts":10,"grantVisible":false}"""
        val topup = parse(topupJson, CreditTopupBalanceResponse::class.java)
        assertThat(topup.statusUrl()).contains("/credits/topup/t1")
        assertThat(topup.status()).contains(CreditTopupBalanceResponse.Status.PROCESSING)
        assertThat(topup.pollAfterSeconds()).isEmpty()
        assertThat(topup.maxPollAttempts()).contains(10L)
        assertThat(topup.grantVisible()).contains(false)

        val topupStatusJson =
            """{"status":"settled","poll_after_seconds":null,"maxPollAttempts":0,"grantVisible":true}"""
        val topupStatus = parse(topupStatusJson, CreditRetrieveTopupStatusResponse::class.java)
        assertThat(topupStatus.pollAfterSeconds()).isEmpty()
        assertThat(topupStatus.maxPollAttempts()).contains(0L)
        assertThat(topupStatus.grantVisible()).contains(true)

        val metricJson = """{"bucket":"2026-11-08","count":null}"""
        val metricNull = parse(metricJson, CommunityAnalyticsMetric::class.java)
        assertThat(metricNull.count()).isEmpty()

        val insightsJson =
            """{"insights":{"engagements":null,"metrics":{"likes":null,"views":100.0}}}"""
        val insights = parse(insightsJson, TweetGetInsightsResponse::class.java)
        assertThat(insights.insights().engagements()).isEmpty()
        assertThat(insights.insights().metrics().likes()).isEmpty()
        assertThat(insights.insights().metrics().views()).contains(100.0)

        val legacyErr = parse("""{"error":"window_unread"}""", Error::class.java)
        val expectedLegacy = Error.InnerError.LegacyErrorCode.WINDOW_UNREAD
        assertThat(legacyErr.error().legacyErrorCode()).contains(expectedLegacy)
        assertThat(Error.InnerError.LegacyErrorCode.X_DM_ENCRYPTION_REQUIRED.asString())
            .isEqualTo("x_dm_encryption_required")
        assertThat(Error.InnerError.LegacyErrorCode.X_DM_PASSCODE_REQUIRED.asString())
            .isEqualTo("x_dm_passcode_required")
        assertThat(Error.InnerError.LegacyErrorCode.X_NO_FREE_CONNECTION.asString())
            .isEqualTo("x_no_free_connection")

        val structuredJson =
            """{"error":{"code":"x_no_free_connection","message":"busy","type":"api_error","retry_after":30}}"""
        val structuredErr = parse(structuredJson, Error::class.java)
        val expectedCode = Error.InnerError.StructuredError.Code.X_NO_FREE_CONNECTION
        assertThat(structuredErr.error().structured().get().code()).isEqualTo(expectedCode)
        assertThat(structuredErr.error().structured().get().retryAfter()).contains(30L)

        val completeTrueJson =
            """{"tweets":[],"has_next_page":false,"next_cursor":"","complete":true}"""
        val completeFalseJson =
            """{"tweets":[],"has_next_page":false,"next_cursor":"","complete":false}"""
        val paginated = parse(completeTrueJson, PaginatedTweets::class.java)
        assertThat(paginated.complete()).contains(true)

        val replies = parse(completeFalseJson, TweetGetRepliesResponse::class.java)
        assertThat(replies.complete()).contains(false)
        assertThat(replies.toPaginatedTweets().complete()).contains(false)

        val coverage =
            parse(completeTrueJson, TweetSearchResponse.TweetSearchCoverageResponse::class.java)
        assertThat(coverage.complete()).contains(true)
        assertThat(coverage.toPaginatedTweets().complete()).contains(true)

        val sports = parse(completeTrueJson, SportsGamePosts::class.java)
        assertThat(sports.complete()).contains(true)

        val embeddedJson = """{"isCopy":true,"failedFields":["media"]}"""
        val embedded = parse(embeddedJson, EmbeddedTweet::class.java)
        assertThat(embedded.isCopy()).contains(true)
        assertThat(embedded.failedFields().get()).containsExactly("media")

        val searchJson = """{"isCopy":false,"failedFields":["card"]}"""
        val searchTweet = parse(searchJson, SearchTweet::class.java)
        assertThat(searchTweet.isCopy()).contains(false)
        assertThat(searchTweet.failedFields().get()).containsExactly("card")

        val detailJson = """{"isCopy":true,"failedFields":["author"]}"""
        val tweetDetail = parse(detailJson, TweetDetail::class.java)
        assertThat(tweetDetail.isCopy()).contains(true)
        assertThat(tweetDetail.failedFields().get()).containsExactly("author")

        val eventDataJson =
            """{"isCopy":true,"failedFields":["metrics"],"author":{"failedFields":["bio"]}}"""
        val eventData = parse(eventDataJson, Event.Data::class.java)
        assertThat(eventData.isCopy()).contains(true)
        assertThat(eventData.failedFields().get()).containsExactly("metrics")
        assertThat(eventData.author().get().failedFields().get()).containsExactly("bio")

        val eventDetailJson = """{"isCopy":false,"failedFields":["poll"]}"""
        val eventDetailData = parse(eventDetailJson, EventDetail.Data::class.java)
        assertThat(eventDetailData.isCopy()).contains(false)
        assertThat(eventDetailData.failedFields().get()).containsExactly("poll")

        val profile = parse("""{"failedFields":["location"]}""", UserProfile::class.java)
        assertThat(profile.failedFields().get()).containsExactly("location")

        val authorJson = """{"id":"1","username":"ada","name":"Ada","failedFields":["banner"]}"""
        val author = parse(authorJson, TweetAuthor::class.java)
        assertThat(author.failedFields().get()).containsExactly("banner")
        assertThat(author.toUserProfile().failedFields().get()).containsExactly("banner")

        val creatorJson = """{"failedFields":["bio"]}"""
        val creator =
            parse(creatorJson, CommunityRetrieveInfoResponse.Community.Creator::class.java)
        assertThat(creator.failedFields().get()).containsExactly("bio")

        val articleJson = """{"failedFields":["coverImage"]}"""
        val article = parse(articleJson, XGetArticleResponse.Article::class.java)
        assertThat(article.failedFields().get()).containsExactly("coverImage")

        val writeBillingJson = """{"signInCredits":"10"}"""
        val writeBilling = parse(writeBillingJson, TweetCreateResponse.Billing::class.java)
        assertThat(writeBilling.signInCredits()).contains("10")

        val targetJson =
            """{"username":"ada","name":"Ada","profilePicture":"https://example.com/a.jpg","isBlueVerified":true,"verifiedType":"blue"}"""
        val writeTarget = parse(targetJson, TweetCreateResponse.Target::class.java)
        assertThat(writeTarget.username()).contains("ada")
        assertThat(writeTarget.isBlueVerified()).contains(true)

        val signalJson = """{"unknownCounts":["followers","posts"]}"""
        val auditSignal = parse(signalJson, FollowerAudit.Signal::class.java)
        assertThat(auditSignal.unknownCounts().get())
            .containsExactly(
                FollowerAudit.Signal.UnknownCount.FOLLOWERS,
                FollowerAudit.Signal.UnknownCount.POSTS,
            )

        val followerJson = """{"unknownCounts":["following","likes"]}"""
        val auditedFollower = parse(followerJson, FollowerAudit.AuditedFollower::class.java)
        assertThat(auditedFollower.unknownCounts().get())
            .containsExactly(
                FollowerAudit.AuditedFollower.UnknownCount.FOLLOWING,
                FollowerAudit.AuditedFollower.UnknownCount.LIKES,
            )
    }
}
