// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core.http

import com.github.tomakehurst.wiremock.client.WireMock.aResponse
import com.github.tomakehurst.wiremock.client.WireMock.absent
import com.github.tomakehurst.wiremock.client.WireMock.equalTo
import com.github.tomakehurst.wiremock.client.WireMock.get
import com.github.tomakehurst.wiremock.client.WireMock.getRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.resetAllScenarios
import com.github.tomakehurst.wiremock.client.WireMock.stubFor
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.verify
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo
import com.github.tomakehurst.wiremock.junit5.WireMockTest
import com.x_twitter_scraper.api.client.okhttp.OkHttpClient
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClientAsync
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.models.PaginatedTweets
import com.x_twitter_scraper.api.models.PaginatedUsers
import com.x_twitter_scraper.api.models.SearchTweet
import com.x_twitter_scraper.api.models.UserProfile
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchParams
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchResponse
import com.x_twitter_scraper.api.models.x.users.UserRetrieveFollowersResponse
import com.x_twitter_scraper.api.models.x.users.UserRetrieveFollowingResponse
import java.nio.charset.StandardCharsets
import java.util.concurrent.CompletableFuture
import java.util.concurrent.atomic.AtomicInteger
import java.util.stream.Collectors
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock

@WireMockTest
@ResourceLock("https://github.com/wiremock/wiremock/issues/169")
internal class PaymentRetryAndAutoPagerTest {

    private lateinit var baseUrl: String
    private lateinit var okHttpClient: OkHttpClient

    @BeforeEach
    fun beforeEach(wmRuntimeInfo: WireMockRuntimeInfo) {
        baseUrl = wmRuntimeInfo.httpBaseUrl
        okHttpClient = OkHttpClient.builder().build()
        resetAllScenarios()
    }

    @AfterEach
    fun afterEach() {
        okHttpClient.close()
    }

    @Test
    fun retryingHttpClient_syncPaymentHandlerRetriesOnceAndExposesChallenge() {
        stubFor(
            get(urlPathEqualTo("/paid"))
                .withHeader("X-Payment", absent())
                .willReturn(
                    aResponse()
                        .withStatus(402)
                        .withHeader("Payment-Required", "x402-quote")
                        .withBody("{\"amount\":\"0.01\"}")
                )
        )
        stubFor(
            get(urlPathEqualTo("/paid"))
                .withHeader("X-Payment", equalTo("proof-1"))
                .willReturn(okJson("{\"ok\":true}"))
        )

        var capturedChallenge: PaymentChallenge? = null
        val handler = PaymentHandler { challenge ->
            capturedChallenge = challenge
            PaymentAuthorization.ofHeader("X-Payment", "proof-1")
        }
        val client =
            RetryingHttpClient.builder()
                .httpClient(okHttpClient)
                .maxUsdPerCall(0.10)
                .paymentHandler(handler)
                .build()

        val response =
            client.execute(
                HttpRequest.builder()
                    .method(HttpMethod.GET)
                    .baseUrl(baseUrl)
                    .addPathSegment("paid")
                    .build()
            )
        response.use { assertThat(it.statusCode()).isEqualTo(200) }

        val challenge = checkNotNull(capturedChallenge)
        assertThat(challenge.statusCode()).isEqualTo(402)
        assertThat(challenge.request().pathSegments).containsExactly("paid")
        assertThat(challenge.headers().values("Payment-Required")).containsExactly("x402-quote")
        assertThat(challenge.maxUsdPerCall()).contains(0.10)
        val firstBody = challenge.body()
        assertThat(String(firstBody, StandardCharsets.UTF_8)).isEqualTo("{\"amount\":\"0.01\"}")
        firstBody[0] = 'X'.code.toByte()
        val copyBody = String(challenge.body(), StandardCharsets.UTF_8)
        assertThat(copyBody).isEqualTo("{\"amount\":\"0.01\"}")
        verify(2, getRequestedFor(urlPathEqualTo("/paid")))
    }

    @Test
    fun retryingHttpClient_syncPaymentDeclinedEmptyAndSingleRetryCap() {
        stubFor(
            get(urlPathEqualTo("/always-402"))
                .willReturn(aResponse().withStatus(402).withBody("{\"error\":\"needs_payment\"}"))
        )

        val request =
            HttpRequest.builder()
                .method(HttpMethod.GET)
                .baseUrl(baseUrl)
                .addPathSegment("always-402")
                .build()

        val declined = PaymentHandler { null }
        val declinedClient =
            RetryingHttpClient.builder().httpClient(okHttpClient).paymentHandler(declined).build()
        declinedClient.execute(request).use { response ->
            assertThat(response.statusCode()).isEqualTo(402)
            val text = String(response.body().readBytes(), StandardCharsets.UTF_8)
            assertThat(text).isEqualTo("{\"error\":\"needs_payment\"}")
        }

        val emptyAuth = PaymentHandler { PaymentAuthorization(emptyMap()) }
        val emptyClient =
            RetryingHttpClient.builder().httpClient(okHttpClient).paymentHandler(emptyAuth).build()
        emptyClient.execute(request).use { response ->
            assertThat(response.statusCode()).isEqualTo(402)
        }

        val calls = AtomicInteger(0)
        val badAuth = PaymentHandler {
            calls.incrementAndGet()
            PaymentAuthorization.ofHeader("X-Payment", "bad-proof")
        }
        val still402Client =
            RetryingHttpClient.builder().httpClient(okHttpClient).paymentHandler(badAuth).build()
        still402Client.execute(request).use { response ->
            assertThat(response.statusCode()).isEqualTo(402)
        }
        assertThat(calls.get()).isEqualTo(1)
    }

    @Test
    fun retryingHttpClient_asyncPaymentHandlerFallbackDeclinedAndCap() {
        stubFor(
            get(urlPathEqualTo("/async-paid"))
                .withHeader("X-Payment", absent())
                .willReturn(aResponse().withStatus(402).withBody("{\"amount\":\"0.02\"}"))
        )
        stubFor(
            get(urlPathEqualTo("/async-paid"))
                .withHeader("X-Payment", equalTo("async-proof"))
                .willReturn(okJson("{\"ok\":true}"))
        )
        stubFor(
            get(urlPathEqualTo("/async-always-402"))
                .willReturn(aResponse().withStatus(402).withBody("{\"error\":\"needs_payment\"}"))
        )

        val paidRequest =
            HttpRequest.builder()
                .method(HttpMethod.GET)
                .baseUrl(baseUrl)
                .addPathSegment("async-paid")
                .build()
        val always402Request =
            HttpRequest.builder()
                .method(HttpMethod.GET)
                .baseUrl(baseUrl)
                .addPathSegment("async-always-402")
                .build()

        val asyncProof = PaymentAuthorization.ofHeader("X-Payment", "async-proof")
        val asyncNative = AsyncPaymentHandler { CompletableFuture.completedFuture(asyncProof) }
        val asyncNativeClient =
            RetryingHttpClient.builder()
                .httpClient(okHttpClient)
                .asyncPaymentHandler(asyncNative)
                .build()
        asyncNativeClient.executeAsync(paidRequest).get().use {
            assertThat(it.statusCode()).isEqualTo(200)
        }

        val syncFallback = PaymentHandler { asyncProof }
        val syncFallbackClient =
            RetryingHttpClient.builder()
                .httpClient(okHttpClient)
                .paymentHandler(syncFallback)
                .maxRetries(0)
                .build()
        syncFallbackClient.executeAsync(paidRequest).get().use {
            assertThat(it.statusCode()).isEqualTo(200)
        }

        val asyncDeclined = AsyncPaymentHandler { CompletableFuture.completedFuture(null) }
        val asyncDeclinedClient =
            RetryingHttpClient.builder()
                .httpClient(okHttpClient)
                .asyncPaymentHandler(asyncDeclined)
                .build()
        asyncDeclinedClient.executeAsync(always402Request).get().use {
            assertThat(it.statusCode()).isEqualTo(402)
            val text = String(it.body().readBytes(), StandardCharsets.UTF_8)
            assertThat(text).isEqualTo("{\"error\":\"needs_payment\"}")
        }

        val emptyFuture = CompletableFuture.completedFuture(PaymentAuthorization(emptyMap()))
        val asyncEmpty = AsyncPaymentHandler { emptyFuture }
        val asyncEmptyClient =
            RetryingHttpClient.builder()
                .httpClient(okHttpClient)
                .asyncPaymentHandler(asyncEmpty)
                .build()
        asyncEmptyClient.executeAsync(always402Request).get().use {
            assertThat(it.statusCode()).isEqualTo(402)
        }

        val calls = AtomicInteger(0)
        val badAuth = PaymentAuthorization.ofHeader("X-Payment", "bad")
        val asyncBad = AsyncPaymentHandler {
            calls.incrementAndGet()
            CompletableFuture.completedFuture(badAuth)
        }
        val asyncCappedClient =
            RetryingHttpClient.builder()
                .httpClient(okHttpClient)
                .asyncPaymentHandler(asyncBad)
                .build()
        asyncCappedClient.executeAsync(always402Request).get().use {
            assertThat(it.statusCode()).isEqualTo(402)
        }
        assertThat(calls.get()).isEqualTo(1)
    }

    @Test
    fun cursorAutoPager_walksPagesGuardsLoopsAndThrowsWhenExhausted() {
        val pager =
            CursorAutoPager(
                { CursorPage(listOf("a", "b"), true, "c1") },
                { cursor ->
                    when (cursor) {
                        "c1" -> CursorPage(emptyList(), true, "c2")
                        "c2" -> CursorPage(listOf("c"), false, "c3")
                        else -> error("unexpected cursor: $cursor")
                    }
                },
            )

        assertThat(pager.toList()).containsExactly("a", "b", "c")
        assertThat(pager.stream().collect(Collectors.toList())).containsExactly("a", "b", "c")
        val pages = pager.pages().map { it.items() }
        assertThat(pages).containsExactly(listOf("a", "b"), emptyList(), listOf("c"))

        val repeatedCursorPager =
            CursorAutoPager(
                { CursorPage(listOf("x"), true, "loop") },
                { CursorPage(listOf("y"), true, "loop") },
            )
        assertThat(repeatedCursorPager.toList()).containsExactly("x", "y")

        val blankCursorPager =
            CursorAutoPager({ CursorPage(listOf("only"), true, "   ") }, { error("not called") })
        assertThat(blankCursorPager.toList()).containsExactly("only")

        val itemIterator = blankCursorPager.iterator()
        assertThat(itemIterator.next()).isEqualTo("only")
        assertThatThrownBy { itemIterator.next() }.isInstanceOf(NoSuchElementException::class.java)

        val pageIterator = blankCursorPager.pages().iterator()
        assertThat(pageIterator.next().items()).containsExactly("only")
        assertThatThrownBy { pageIterator.next() }.isInstanceOf(NoSuchElementException::class.java)
    }

    @Test
    fun asyncCursorAutoPager_walksPagesAndGuardsLoops() {
        val pager =
            AsyncCursorAutoPager(
                { CompletableFuture.completedFuture(CursorPage(listOf(1, 2), true, "c1")) },
                { cursor ->
                    val page =
                        when (cursor) {
                            "c1" -> CursorPage(listOf(3), true, "c1")
                            else -> error("unexpected cursor: $cursor")
                        }
                    CompletableFuture.completedFuture(page)
                },
            )

        assertThat(pager.collectAll().get()).containsExactly(1, 2, 3)

        val blankCursorPager =
            AsyncCursorAutoPager(
                { CompletableFuture.completedFuture(CursorPage(listOf(9), true, "")) },
                { error("not called") },
            )
        assertThat(blankCursorPager.collectAll().get()).containsExactly(9)

        val noNextPager =
            AsyncCursorAutoPager(
                { CompletableFuture.completedFuture(CursorPage(listOf(7), false, "unused")) },
                { error("not called") },
            )
        val collected = mutableListOf<Int>()
        noNextPager.forEach { collected.add(it) }.get()
        assertThat(collected).containsExactly(7)
    }

    @Test
    fun unionToCursorPage_handlesCoverageAndUnknownVariants() {
        val tweet =
            SearchTweet.builder()
                .id("t1")
                .bookmarkCount(0)
                .likeCount(1)
                .quoteCount(0)
                .replyCount(0)
                .retweetCount(0)
                .text("hi")
                .viewCount(10)
                .build()
        val user = UserProfile.builder().id("u1").name("Ada").username("ada").build()

        val mapper = jsonMapper()
        val searchCoverageJson =
            """{"tweets":[{"id":"t1","text":"hi","likeCount":1,"retweetCount":0,"replyCount":0,"quoteCount":0,"viewCount":10,"bookmarkCount":0}],"has_next_page":true,"next_cursor":"c1"}"""
        val searchCoverageBody =
            mapper.readValue(
                searchCoverageJson,
                TweetSearchResponse.TweetSearchCoverageResponse::class.java,
            )
        val searchCoverage = TweetSearchResponse.ofCoverage(searchCoverageBody)
        assertThat(searchCoverage.toCursorPage().items()).hasSize(1)
        assertThat(searchCoverage.toCursorPage().nextCursor()).contains("c1")

        val unknownSearch = mapper.readValue("123", TweetSearchResponse::class.java)
        assertThat(unknownSearch.toCursorPage().items()).isEmpty()
        assertThat(unknownSearch.toCursorPage().hasNextPage()).isFalse()

        val paginatedUsers =
            PaginatedUsers.builder().hasNextPage(false).nextCursor("").addUser(user).build()
        val followersPaginated = UserRetrieveFollowersResponse.ofPaginatedUsers(paginatedUsers)
        assertThat(followersPaginated.toCursorPage().items()).hasSize(1)
        val followersCoverageJson =
            """{"users":[{"id":"u1","name":"Ada","username":"ada"}],"has_next_page":true,"next_cursor":"f1"}"""
        val followersCoverageBody =
            mapper.readValue(
                followersCoverageJson,
                UserRetrieveFollowersResponse.UserListCoverageResponse::class.java,
            )
        val followersCoverage = UserRetrieveFollowersResponse.ofListCoverage(followersCoverageBody)
        assertThat(followersCoverage.toCursorPage().nextCursor()).contains("f1")
        val unknownFollowers = mapper.readValue("123", UserRetrieveFollowersResponse::class.java)
        assertThat(unknownFollowers.toCursorPage().items()).isEmpty()

        val followingPaginated = UserRetrieveFollowingResponse.ofPaginatedUsers(paginatedUsers)
        assertThat(followingPaginated.toCursorPage().items()).hasSize(1)
        val followingCoverageJson =
            """{"users":[{"id":"u1","name":"Ada","username":"ada"}],"has_next_page":true,"next_cursor":"g1"}"""
        val followingCoverageBody =
            mapper.readValue(
                followingCoverageJson,
                UserRetrieveFollowingResponse.UserListCoverageResponse::class.java,
            )
        val followingCoverage = UserRetrieveFollowingResponse.ofListCoverage(followingCoverageBody)
        assertThat(followingCoverage.toCursorPage().nextCursor()).contains("g1")
        val unknownFollowing = mapper.readValue("123", UserRetrieveFollowingResponse::class.java)
        assertThat(unknownFollowing.toCursorPage().items()).isEmpty()

        val paginatedTweets =
            PaginatedTweets.builder().hasNextPage(false).nextCursor("").addTweet(tweet).build()
        assertThat(paginatedTweets.toCursorPage().items()).hasSize(1)
    }

    @Test
    fun serviceAutoPaginators_walkMultiplePagesForBlockingAndAsyncClients() {
        val tweet1 =
            """{"id":"1","text":"one","likeCount":1,"retweetCount":0,"replyCount":0,"quoteCount":0,"viewCount":5,"bookmarkCount":0}"""
        val tweet2 =
            """{"id":"2","text":"two","likeCount":2,"retweetCount":0,"replyCount":0,"quoteCount":0,"viewCount":6,"bookmarkCount":0}"""
        val user1 = """{"id":"u1","username":"alice","name":"Alice"}"""
        val user2 = """{"id":"u2","username":"bob","name":"Bob"}"""
        val event1 =
            """{"id":"e1","type":"tweet.new","monitorId":"m1","monitorType":"account","occurredAt":"2026-11-08T12:00:00Z","data":{}}"""
        val event2 =
            """{"id":"e2","type":"tweet.new","monitorId":"m1","monitorType":"account","occurredAt":"2026-11-08T12:01:00Z","data":{}}"""

        stubTwoPages(
            "/events",
            """{"events":[$event1],"hasMore":true,"nextCursor":"p2"}""",
            """{"events":[$event2],"hasMore":false}""",
        )
        stubTwoPages(
            "/x/tweets/search",
            """{"tweets":[$tweet1],"has_next_page":true,"next_cursor":"p2"}""",
            """{"tweets":[$tweet2],"has_next_page":false,"next_cursor":""}""",
        )
        stubTwoPages(
            "/x/tweets/100/replies",
            """{"tweets":[$tweet1],"has_next_page":true,"next_cursor":"p2"}""",
            """{"tweets":[$tweet2],"has_next_page":false,"next_cursor":""}""",
        )
        stubTwoPages(
            "/x/tweets/100/quotes",
            """{"tweets":[$tweet1],"has_next_page":true,"next_cursor":"p2"}""",
            """{"tweets":[$tweet2],"has_next_page":false,"next_cursor":""}""",
        )
        stubTwoPages(
            "/x/users/42/tweets",
            """{"tweets":[$tweet1],"has_next_page":true,"next_cursor":"p2"}""",
            """{"tweets":[$tweet2],"has_next_page":false,"next_cursor":""}""",
        )
        stubTwoPages(
            "/x/users/42/followers",
            """{"users":[$user1],"has_next_page":true,"next_cursor":"p2"}""",
            """{"users":[$user2],"has_next_page":false,"next_cursor":""}""",
        )
        stubTwoPages(
            "/x/users/42/following",
            """{"users":[$user1],"has_next_page":true,"next_cursor":"p2"}""",
            """{"users":[$user2],"has_next_page":false,"next_cursor":""}""",
        )

        val syncClient =
            XTwitterScraperOkHttpClient.builder().baseUrl(baseUrl).apiKey("test-key").build()
        val asyncClient =
            XTwitterScraperOkHttpClientAsync.builder().baseUrl(baseUrl).apiKey("test-key").build()
        try {
            val searchParams = TweetSearchParams.builder().q("xquik").build()
            val syncTweets = syncClient.x().tweets()
            val syncUsers = syncClient.x().users()
            val asyncTweets = asyncClient.x().tweets()
            val asyncUsers = asyncClient.x().users()

            val syncEvents = syncClient.events().listAutoPaginate().toList().map { it.id() }
            val syncSearch = syncTweets.searchAutoPaginate(searchParams).toList().map { it.id() }
            val syncReplies = syncTweets.getRepliesAutoPaginate("100").toList().map { it.id() }
            val syncQuotes = syncTweets.getQuotesAutoPaginate("100").toList().map { it.id() }
            val syncUserTweets = syncUsers.retrieveTweetsAutoPaginate("42").toList().map { it.id() }
            val followers = syncUsers.retrieveFollowersAutoPaginate("42").toList().map { it.id() }
            val following = syncUsers.retrieveFollowingAutoPaginate("42").toList().map { it.id() }

            assertThat(syncEvents).containsExactly("e1", "e2")
            assertThat(syncSearch).containsExactly("1", "2")
            assertThat(syncReplies).containsExactly("1", "2")
            assertThat(syncQuotes).containsExactly("1", "2")
            assertThat(syncUserTweets).containsExactly("1", "2")
            assertThat(followers).containsExactly("u1", "u2")
            assertThat(following).containsExactly("u1", "u2")

            val asyncEvents = asyncClient.events().listAutoPaginate().collectAll().get()
            val asyncSearch = asyncTweets.searchAutoPaginate(searchParams).collectAll().get()
            val asyncReplies = asyncTweets.getRepliesAutoPaginate("100").collectAll().get()
            val asyncQuotes = asyncTweets.getQuotesAutoPaginate("100").collectAll().get()
            val asyncUserTweets = asyncUsers.retrieveTweetsAutoPaginate("42").collectAll().get()
            val asyncFollowers = asyncUsers.retrieveFollowersAutoPaginate("42").collectAll().get()
            val asyncFollowing = asyncUsers.retrieveFollowingAutoPaginate("42").collectAll().get()

            assertThat(asyncEvents.map { it.id() }).containsExactly("e1", "e2")
            assertThat(asyncSearch.map { it.id() }).containsExactly("1", "2")
            assertThat(asyncReplies.map { it.id() }).containsExactly("1", "2")
            assertThat(asyncQuotes.map { it.id() }).containsExactly("1", "2")
            assertThat(asyncUserTweets.map { it.id() }).containsExactly("1", "2")
            assertThat(asyncFollowers.map { it.id() }).containsExactly("u1", "u2")
            assertThat(asyncFollowing.map { it.id() }).containsExactly("u1", "u2")
        } finally {
            syncClient.close()
            asyncClient.close()
        }
    }

    private fun stubTwoPages(path: String, firstBody: String, secondBody: String) {
        stubFor(
            get(urlPathEqualTo(path))
                .withQueryParam("cursor", absent())
                .willReturn(okJson(firstBody))
        )
        stubFor(
            get(urlPathEqualTo(path))
                .withQueryParam("cursor", equalTo("p2"))
                .willReturn(okJson(secondBody))
        )
    }
}
