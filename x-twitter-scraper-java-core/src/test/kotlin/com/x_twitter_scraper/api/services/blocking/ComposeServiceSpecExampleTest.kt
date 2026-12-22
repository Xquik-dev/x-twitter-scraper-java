// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.services.blocking

import com.github.tomakehurst.wiremock.client.WireMock.equalToJson
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.post
import com.github.tomakehurst.wiremock.client.WireMock.postRequestedFor
import com.github.tomakehurst.wiremock.client.WireMock.stubFor
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.client.WireMock.verify
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo
import com.github.tomakehurst.wiremock.junit5.WireMockTest
import com.x_twitter_scraper.api.client.XTwitterScraperClient
import com.x_twitter_scraper.api.client.XTwitterScraperClientAsync
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClientAsync
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.models.compose.ComposeCreateParams.Body
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock

@WireMockTest
@ResourceLock("https://github.com/wiremock/wiremock/issues/169")
internal class ComposeServiceSpecExampleTest {

    private lateinit var client: XTwitterScraperClient
    private lateinit var asyncClient: XTwitterScraperClientAsync

    @BeforeEach
    fun beforeEach(wmRuntimeInfo: WireMockRuntimeInfo) {
        client =
            XTwitterScraperOkHttpClient.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("My API Key")
                .responseValidation(true)
                .build()
        asyncClient =
            XTwitterScraperOkHttpClientAsync.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("My API Key")
                .responseValidation(true)
                .build()
    }

    private fun stubWriting(step: String) {
        stubFor(
            post(urlPathEqualTo("/compose"))
                .willReturn(
                    okJson(
                        """
                        {
                          "step": "$step",
                          "generated": true,
                          "creditsCharged": 1,
                          "drafts": [
                            {
                              "detectorScores": {
                                "deberta": 91.5,
                                "modernbert": 88.25,
                                "roberta": 93.5
                              },
                              "humanScore": 91.25,
                              "text": "The planner picked a sort because the index did not cover the filter.",
                              "voiceGate": {
                                "passed": true,
                                "score": 97.5
                              }
                            }
                          ]
                        }
                        """
                            .trimIndent()
                    )
                )
        )
    }

    private fun assertWriting(responses: List<ComposeCreateResponse>, step: String, sent: String) {
        verify(
            responses.size,
            postRequestedFor(urlPathEqualTo("/compose")).withRequestBody(equalToJson(sent)),
        )
        assertThat(responses.distinct()).hasSize(1)
        val writing = responses.first().asWritingResult()
        assertThat(writing.step().asString()).isEqualTo(step)
        assertThat(writing.generated()).isTrue()
        assertThat(writing.creditsCharged()).isEqualTo(1L)
        assertThat(writing.drafts().single().humanScore()).isEqualTo(91.25)
    }

    @Test
    fun replyFromText() {
        val request =
            Body.ComposeTargetTextRequest.builder()
                .step(Body.ComposeTargetTextRequest.Step.REPLY)
                .targetText("How do you find a slow query?")
                .additionalContext("Compare expected and actual row counts.")
                .build()
        val none = RequestOptions.none()
        stubWriting("reply")

        val responses =
            listOf(
                client.compose().create(request),
                client.compose().create(request, none),
                client.compose().withRawResponse().create(request).use { it.parse() },
                client.compose().withRawResponse().create(request, none).use { it.parse() },
                asyncClient.compose().create(request).get(),
                asyncClient.compose().create(request, none).get(),
                asyncClient.compose().withRawResponse().create(request).get().use { it.parse() },
                asyncClient.compose().withRawResponse().create(request, none).get().use {
                    it.parse()
                },
            )

        assertWriting(
            responses,
            "reply",
            """{"step":"reply","targetText":"How do you find a slow query?","additionalContext":"Compare expected and actual row counts."}""",
        )
    }

    @Test
    fun quoteFromSavedPost() {
        val request =
            Body.ComposeTargetIdRequest.builder()
                .step(Body.ComposeTargetIdRequest.Step.QUOTE)
                .tweetId("1900000000000000000")
                .build()
        val none = RequestOptions.none()
        stubWriting("quote")

        val responses =
            listOf(
                client.compose().create(request),
                client.compose().create(request, none),
                client.compose().withRawResponse().create(request).use { it.parse() },
                client.compose().withRawResponse().create(request, none).use { it.parse() },
                asyncClient.compose().create(request).get(),
                asyncClient.compose().create(request, none).get(),
                asyncClient.compose().withRawResponse().create(request).get().use { it.parse() },
                asyncClient.compose().withRawResponse().create(request, none).get().use {
                    it.parse()
                },
            )

        assertWriting(responses, "quote", """{"step":"quote","tweetId":"1900000000000000000"}""")
    }

    @Test
    fun humanize() {
        val request =
            Body.ComposeHumanizeRequest.builder()
                .draft("The query spent most of its time on a sort.")
                .build()
        val none = RequestOptions.none()
        stubWriting("humanize")

        val responses =
            listOf(
                client.compose().create(request),
                client.compose().create(request, none),
                client.compose().withRawResponse().create(request).use { it.parse() },
                client.compose().withRawResponse().create(request, none).use { it.parse() },
                asyncClient.compose().create(request).get(),
                asyncClient.compose().create(request, none).get(),
                asyncClient.compose().withRawResponse().create(request).get().use { it.parse() },
                asyncClient.compose().withRawResponse().create(request, none).get().use {
                    it.parse()
                },
            )

        assertWriting(
            responses,
            "humanize",
            """{"step":"humanize","draft":"The query spent most of its time on a sort."}""",
        )
    }

    @Test
    fun thread() {
        val request = Body.ComposeThreadRequest.builder().topic("Query plans").count(2L).build()
        val none = RequestOptions.none()
        stubWriting("thread")

        val responses =
            listOf(
                client.compose().create(request),
                client.compose().create(request, none),
                client.compose().withRawResponse().create(request).use { it.parse() },
                client.compose().withRawResponse().create(request, none).use { it.parse() },
                asyncClient.compose().create(request).get(),
                asyncClient.compose().create(request, none).get(),
                asyncClient.compose().withRawResponse().create(request).get().use { it.parse() },
                asyncClient.compose().withRawResponse().create(request, none).get().use {
                    it.parse()
                },
            )

        assertWriting(responses, "thread", """{"step":"thread","topic":"Query plans","count":2}""")
    }

    @Test
    fun hooks() {
        val request = Body.ComposeHooksRequest.builder().topic("Slow queries").build()
        val none = RequestOptions.none()
        stubWriting("hooks")

        val responses =
            listOf(
                client.compose().create(request),
                client.compose().create(request, none),
                client.compose().withRawResponse().create(request).use { it.parse() },
                client.compose().withRawResponse().create(request, none).use { it.parse() },
                asyncClient.compose().create(request).get(),
                asyncClient.compose().create(request, none).get(),
                asyncClient.compose().withRawResponse().create(request).get().use { it.parse() },
                asyncClient.compose().withRawResponse().create(request, none).get().use {
                    it.parse()
                },
            )

        assertWriting(responses, "hooks", """{"step":"hooks","topic":"Slow queries"}""")
    }

    @Test
    fun generateReturnsDrafts() {
        stubFor(
            post(urlPathEqualTo("/compose"))
                .willReturn(
                    okJson(
                        """
                        {
                          "generated": true,
                          "creditsCharged": 1,
                          "drafts": [
                            {
                              "detectorScores": {
                                "deberta": 91.5,
                                "modernbert": 88.25,
                                "roberta": 93.5
                              },
                              "humanScore": 91.25,
                              "text": "The planner picked a sort because the index did not cover the filter.",
                              "voiceGate": {
                                "passed": true,
                                "score": 97.5
                              }
                            }
                          ],
                          "nextStep": "Pick a draft."
                        }
                        """
                            .trimIndent()
                    )
                )
        )
        val request =
            Body.ComposePrepareRequest.builder()
                .step(Body.ComposePrepareRequest.Step.GENERATE)
                .topic("PostgreSQL query planning")
                .candidateCount(1L)
                .build()

        val response = client.compose().create(request)
        val asyncResponse = asyncClient.compose().create(request).get()

        verify(
            2,
            postRequestedFor(urlPathEqualTo("/compose"))
                .withRequestBody(
                    equalToJson(
                        """{"step":"generate","topic":"PostgreSQL query planning","candidateCount":1}"""
                    )
                ),
        )
        assertThat(asyncResponse).isEqualTo(response)
        val generation = response.asGenerationResult()
        assertThat(generation.nextStep()).isEqualTo("Pick a draft.")
        assertThat(generation.drafts().single().text())
            .isEqualTo("The planner picked a sort because the index did not cover the filter.")
    }
}
