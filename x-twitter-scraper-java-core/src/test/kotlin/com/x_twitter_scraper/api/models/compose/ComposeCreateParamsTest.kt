// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.compose

import com.fasterxml.jackson.module.kotlin.jacksonTypeRef
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import com.x_twitter_scraper.api.models.compose.ComposeCreateParams.Body
import java.util.stream.Stream
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.Arguments.arguments
import org.junit.jupiter.params.provider.MethodSource

internal class ComposeCreateParamsTest {

    @Test
    fun create() {
        ComposeCreateParams.builder()
            .body(
                ComposeCreateParams.Body.ComposePrepareRequest.builder()
                    .topic("PostgreSQL query planning")
                    .goal(ComposeCreateParams.Body.ComposePrepareRequest.Goal.ENGAGEMENT)
                    .styleUsername("x")
                    .build()
            )
            .build()
    }

    @Test
    fun body() {
        val params =
            ComposeCreateParams.builder()
                .body(
                    ComposeCreateParams.Body.ComposePrepareRequest.builder()
                        .topic("PostgreSQL query planning")
                        .goal(ComposeCreateParams.Body.ComposePrepareRequest.Goal.ENGAGEMENT)
                        .styleUsername("x")
                        .build()
                )
                .build()

        val body = params._body()

        assertThat(body)
            .isEqualTo(
                ComposeCreateParams.Body.ofComposePrepareRequest(
                    ComposeCreateParams.Body.ComposePrepareRequest.builder()
                        .topic("PostgreSQL query planning")
                        .goal(ComposeCreateParams.Body.ComposePrepareRequest.Goal.ENGAGEMENT)
                        .styleUsername("x")
                        .build()
                )
            )
    }

    @Test
    fun bodyWithoutOptionalFields() {
        val params =
            ComposeCreateParams.builder()
                .body(
                    ComposeCreateParams.Body.ComposePrepareRequest.builder()
                        .topic("PostgreSQL query planning")
                        .build()
                )
                .build()

        val body = params._body()

        assertThat(body)
            .isEqualTo(
                ComposeCreateParams.Body.ofComposePrepareRequest(
                    ComposeCreateParams.Body.ComposePrepareRequest.builder()
                        .topic("PostgreSQL query planning")
                        .build()
                )
            )
    }

    /** A visitor written before the writing steps, which handles only the first 3 variants. */
    private object EarlierVisitor : Body.Visitor<Any> {

        override fun visitComposePrepareRequest(composePrepareRequest: Body.ComposePrepareRequest) =
            "prepare"

        override fun visitComposeRefineRequest(composeRefineRequest: Body.ComposeRefineRequest) =
            "refine"

        override fun visitComposeScoreRequest(composeScoreRequest: Body.ComposeScoreRequest) =
            "score"

        override fun unknown(json: JsonValue?): Any =
            jsonMapper().readTree(jsonMapper().writeValueAsString(json))
    }

    @ParameterizedTest
    @MethodSource("stepBodies")
    fun eachStepRoundtrips(body: Body, json: String, variant: (Body) -> Boolean) {
        val mapper = jsonMapper()
        val tree = mapper.readTree(json)

        val params = ComposeCreateParams.builder().body(body).build()
        val read = mapper.readValue(json, jacksonTypeRef<Body>())

        assertThat(mapper.readTree(mapper.writeValueAsString(params._body()))).isEqualTo(tree)
        assertThat(variant(read)).isTrue()
        assertThat(read.validate()).isEqualTo(body)
        assertThat(read.isValid()).isTrue()
        assertThat(read.hashCode()).isEqualTo(body.hashCode())
        assertThat(read.toString()).isEqualTo(body.toString())
        assertThat(mapper.readTree(mapper.writeValueAsString(read))).isEqualTo(tree)
        assertThat(params.toBuilder().build()).isEqualTo(params)
    }

    @ParameterizedTest
    @MethodSource("stepBodies")
    fun anEarlierVisitorReadsNewStepsAsUnknown(body: Body, json: String) {
        val expected =
            when {
                body.isComposePrepareRequest() -> "prepare"
                body.isComposeRefineRequest() -> "refine"
                else -> jsonMapper().readTree(json)
            }

        assertThat(body.accept(EarlierVisitor)).isEqualTo(expected)
    }

    @Test
    fun builderTakesEachWritingRequest() {
        val text = targetText().build()
        val id = targetId().build()
        val humanize = humanize().build()
        val thread = thread().build()
        val hooks = hooks().build()

        fun built(set: ComposeCreateParams.Builder.() -> ComposeCreateParams.Builder) =
            ComposeCreateParams.builder().set().build().body()

        assertThat(built { body(text) }.asComposeTargetTextRequest()).isEqualTo(text)
        assertThat(built { body(id) }.asComposeTargetIdRequest()).isEqualTo(id)
        assertThat(built { body(humanize) }.asComposeHumanizeRequest()).isEqualTo(humanize)
        assertThat(built { body(thread) }.asComposeThreadRequest()).isEqualTo(thread)
        assertThat(built { body(hooks) }.asComposeHooksRequest()).isEqualTo(hooks)
        assertThat(built { body(text) }.composeTargetTextRequest()).contains(text)
        assertThat(built { body(id) }.composeTargetIdRequest()).contains(id)
        assertThat(built { body(humanize) }.composeHumanizeRequest()).contains(humanize)
        assertThat(built { body(thread) }.composeThreadRequest()).contains(thread)
        assertThat(built { body(hooks) }.composeHooksRequest()).contains(hooks)
        assertThat(built { body(hooks) }.composeThreadRequest()).isEmpty()
    }

    @Test
    fun writingRequestsKeepTheirFields() {
        val text = targetText().build()
        val id = targetId().build()
        val humanize = humanize().build()
        val thread = thread().build()
        val hooks = hooks().build()

        assertThat(text.step()).isEqualTo(Body.ComposeTargetTextRequest.Step.REPLY)
        assertThat(text.targetText()).isEqualTo("How do you find a slow query?")
        assertThat(text.additionalContext()).contains("Compare row counts.")
        assertThat(text.styleUsername()).contains("example_user")
        assertThat(text.tone()).contains("direct")
        assertThat(id.step()).isEqualTo(Body.ComposeTargetIdRequest.Step.QUOTE)
        assertThat(id.tweetId()).isEqualTo("1900000000000000000")
        assertThat(id.additionalContext()).contains("Write in Spanish")
        assertThat(id.styleUsername()).contains("example_user")
        assertThat(id.tone()).contains("direct")
        assertThat(humanize.draft()).isEqualTo("The query spent most of its time on a sort.")
        assertThat(humanize.additionalContext()).contains("Keep the sort.")
        assertThat(humanize.styleUsername()).contains("example_user")
        assertThat(humanize.tone()).contains("direct")
        assertThat(thread.topic()).isEqualTo("Query plans")
        assertThat(thread.count()).contains(2L)
        assertThat(thread.additionalContext()).contains("Audience: engineers")
        assertThat(thread.styleUsername()).contains("example_user")
        assertThat(thread.tone()).contains("direct")
        assertThat(hooks.topic()).isEqualTo("Slow queries")
        assertThat(hooks.count()).contains(5L)
        assertThat(hooks.additionalContext()).contains("Audience: engineers")
        assertThat(hooks.styleUsername()).contains("example_user")
        assertThat(hooks.tone()).contains("direct")
        assertThat(text.toBuilder().build()).isEqualTo(text)
        assertThat(id.toBuilder().build()).isEqualTo(id)
        assertThat(humanize.toBuilder().build()).isEqualTo(humanize)
        assertThat(thread.toBuilder().build()).isEqualTo(thread)
        assertThat(hooks.toBuilder().build()).isEqualTo(hooks)
    }

    @Test
    fun prepareStepDefaultsToComposeAndTakesGenerate() {
        val compose = Body.ComposePrepareRequest.builder().topic("Query plans").build()
        val generate = compose.toBuilder().step(Body.ComposePrepareRequest.Step.GENERATE).build()

        assertThat(compose.step()).isEqualTo(Body.ComposePrepareRequest.Step.COMPOSE)
        assertThat(compose._step()).isEqualTo(JsonValue.from("compose"))
        assertThat(generate.step()).isEqualTo(Body.ComposePrepareRequest.Step.GENERATE)
        assertThat(generate._step()).isEqualTo(JsonValue.from("generate"))
        assertThat(compose.isValid()).isTrue()
        assertThat(generate.isValid()).isTrue()
    }

    @Test
    fun prepareRejectsAnUnknownStep() {
        val request =
            Body.ComposePrepareRequest.builder()
                .topic("Query plans")
                .step(JsonValue.from("plan"))
                .build()

        assertThat(request.step().value()).isEqualTo(Body.ComposePrepareRequest.Step.Value._UNKNOWN)
        val e = assertThrows<XTwitterScraperInvalidDataException> { request.validate() }
        assertThat(e).hasMessage("Unknown Step: plan")
    }

    @Test
    fun prepareRejectsAStepThatIsNotText() {
        val request =
            Body.ComposePrepareRequest.builder()
                .topic("Query plans")
                .step(JsonValue.from(7))
                .build()

        assertThat(request.isValid()).isFalse()
        val e = assertThrows<XTwitterScraperInvalidDataException> { request.step() }
        assertThat(e).hasMessage("'step' is invalid, received 7")
    }

    @Test
    fun aFixedStepRejectsAnotherValue() {
        val invalid = JsonValue.from("score")

        assertThat(humanize().step(invalid).build().isValid()).isFalse()
        assertThat(thread().step(invalid).build().isValid()).isFalse()
        assertThat(hooks().step(invalid).build().isValid()).isFalse()
    }

    @Test
    fun writingRequestsRequireTheirSource() {
        assertThrows<IllegalStateException> {
            Body.ComposeTargetTextRequest.builder()
                .step(Body.ComposeTargetTextRequest.Step.REPLY)
                .build()
        }
        assertThrows<IllegalStateException> {
            Body.ComposeTargetIdRequest.builder().tweetId("1900000000000000000").build()
        }
        assertThrows<IllegalStateException> { Body.ComposeHumanizeRequest.builder().build() }
        assertThrows<IllegalStateException> { Body.ComposeThreadRequest.builder().build() }
        assertThrows<IllegalStateException> { Body.ComposeHooksRequest.builder().build() }
    }

    companion object {

        private fun targetText() =
            Body.ComposeTargetTextRequest.builder()
                .step(Body.ComposeTargetTextRequest.Step.REPLY)
                .targetText("How do you find a slow query?")
                .additionalContext("Compare row counts.")
                .styleUsername("example_user")
                .tone("direct")

        private fun targetId() =
            Body.ComposeTargetIdRequest.builder()
                .step(Body.ComposeTargetIdRequest.Step.QUOTE)
                .tweetId("1900000000000000000")
                .additionalContext("Write in Spanish")
                .styleUsername("example_user")
                .tone("direct")

        private fun humanize() =
            Body.ComposeHumanizeRequest.builder()
                .draft("The query spent most of its time on a sort.")
                .additionalContext("Keep the sort.")
                .styleUsername("example_user")
                .tone("direct")

        private fun thread() =
            Body.ComposeThreadRequest.builder()
                .topic("Query plans")
                .count(2L)
                .additionalContext("Audience: engineers")
                .styleUsername("example_user")
                .tone("direct")

        private fun hooks() =
            Body.ComposeHooksRequest.builder()
                .topic("Slow queries")
                .count(5L)
                .additionalContext("Audience: engineers")
                .styleUsername("example_user")
                .tone("direct")

        private fun case(body: Body, json: String, variant: (Body) -> Boolean): Arguments =
            arguments(body, json, variant)

        @JvmStatic
        fun stepBodies(): Stream<Arguments> =
            Stream.of(
                case(
                    Body.ofComposePrepareRequest(
                        Body.ComposePrepareRequest.builder()
                            .step(Body.ComposePrepareRequest.Step.GENERATE)
                            .topic("Query plans")
                            .candidateCount(2L)
                            .build()
                    ),
                    """{"step":"generate","topic":"Query plans","candidateCount":2}""",
                    Body::isComposePrepareRequest,
                ),
                case(
                    Body.ofComposePrepareRequest(
                        Body.ComposePrepareRequest.builder()
                            .topic("Query plans")
                            .generate(true)
                            .candidateCount(8L)
                            .build()
                    ),
                    """{"step":"compose","topic":"Query plans","generate":true,"candidateCount":8}""",
                    Body::isComposePrepareRequest,
                ),
                case(
                    Body.ofComposeRefineRequest(
                        Body.ComposeRefineRequest.builder()
                            .topic("Query plans")
                            .goal(Body.ComposeRefineRequest.Goal.AUTHORITY)
                            .tone("direct")
                            .generate(true)
                            .candidateCount(1L)
                            .build()
                    ),
                    """{"step":"refine","topic":"Query plans","goal":"authority","tone":"direct","generate":true,"candidateCount":1}""",
                    Body::isComposeRefineRequest,
                ),
                case(
                    Body.ofComposeTargetTextRequest(targetText().build()),
                    """{"step":"reply","targetText":"How do you find a slow query?","additionalContext":"Compare row counts.","styleUsername":"example_user","tone":"direct"}""",
                    Body::isComposeTargetTextRequest,
                ),
                case(
                    Body.ofComposeTargetIdRequest(targetId().build()),
                    """{"step":"quote","tweetId":"1900000000000000000","additionalContext":"Write in Spanish","styleUsername":"example_user","tone":"direct"}""",
                    Body::isComposeTargetIdRequest,
                ),
                case(
                    Body.ofComposeHumanizeRequest(humanize().build()),
                    """{"step":"humanize","draft":"The query spent most of its time on a sort.","additionalContext":"Keep the sort.","styleUsername":"example_user","tone":"direct"}""",
                    Body::isComposeHumanizeRequest,
                ),
                case(
                    Body.ofComposeThreadRequest(thread().build()),
                    """{"step":"thread","topic":"Query plans","count":2,"additionalContext":"Audience: engineers","styleUsername":"example_user","tone":"direct"}""",
                    Body::isComposeThreadRequest,
                ),
                case(
                    Body.ofComposeHooksRequest(hooks().build()),
                    """{"step":"hooks","topic":"Slow queries","count":5,"additionalContext":"Audience: engineers","styleUsername":"example_user","tone":"direct"}""",
                    Body::isComposeHooksRequest,
                ),
            )
    }
}
