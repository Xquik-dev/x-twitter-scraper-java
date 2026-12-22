// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.compose

import com.fasterxml.jackson.module.kotlin.jacksonTypeRef
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.jsonMapper
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse.ComposeGenerationResult
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse.ComposeWritingResult
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse.DetectorScores
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse.OriginalScores
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse.VerifiedDraft
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class ComposeDraftResultsTest {

    private val draftJson =
        """
        {
          "detectorScores": {"deberta": 91.5, "modernbert": 88.25, "roberta": 93.5},
          "humanScore": 91.25,
          "text": "The planner picked a sort because the index did not cover the filter.",
          "voiceGate": {"passed": true, "score": 97.5}
        }
        """
            .trimIndent()

    private val draft =
        VerifiedDraft.builder()
            .detectorScores(scores(91.5, 88.25, 93.5))
            .humanScore(91.25)
            .text("The planner picked a sort because the index did not cover the filter.")
            .voiceGate(VerifiedDraft.VoiceGate.builder().score(97.5).build())
            .build()

    private fun scores(deberta: Double, modernbert: Double, roberta: Double) =
        DetectorScores.builder().deberta(deberta).modernbert(modernbert).roberta(roberta).build()

    private fun read(json: String): ComposeCreateResponse =
        jsonMapper().readValue(json, jacksonTypeRef<ComposeCreateResponse>())

    private fun assertRoundtrips(response: ComposeCreateResponse, json: String) {
        val read = read(json)

        assertThat(jsonMapper().readTree(jsonMapper().writeValueAsString(response)))
            .isEqualTo(jsonMapper().readTree(json))
        assertThat(read.validate()).isEqualTo(response)
        assertThat(read.isValid()).isTrue()
        assertThat(read.hashCode()).isEqualTo(response.hashCode())
        assertThat(read.toString()).isEqualTo(response.toString())
        assertThat(read(jsonMapper().writeValueAsString(read))).isEqualTo(response)
    }

    @Test
    fun humanizeReadsTheScoresBeforeTheRewrite() {
        val writing =
            ComposeWritingResult.builder()
                .step(ComposeWritingResult.Step.HUMANIZE)
                .generated(true)
                .creditsCharged(1L)
                .addDraft(draft)
                .before(
                    OriginalScores.builder()
                        .detectorScores(scores(12.5, 20.5, 8.5))
                        .humanScore(13.75)
                        .build()
                )
                .build()

        val response = ComposeCreateResponse.ofWritingResult(writing)

        assertRoundtrips(
            response,
            """
            {
              "step": "humanize",
              "generated": true,
              "creditsCharged": 1,
              "drafts": [$draftJson],
              "before": {
                "detectorScores": {"deberta": 12.5, "modernbert": 20.5, "roberta": 8.5},
                "humanScore": 13.75
              }
            }
            """,
        )
        assertThat(response.isWritingResult()).isTrue()
        assertThat(response.isGenerationResult()).isFalse()
        assertThat(response.writingResult()).contains(writing)
        assertThat(response.generationResult()).isEmpty()
        assertThat(writing.before().get().humanScore()).isEqualTo(13.75)
        assertThat(writing.before().get().detectorScores().roberta()).isEqualTo(8.5)
        assertThat(writing.fallbackReason()).isEmpty()
        assertThat(writing.toBuilder().build()).isEqualTo(writing)
    }

    @ParameterizedTest
    @ValueSource(strings = ["reply", "quote", "humanize", "thread", "hooks"])
    fun aFailedWritingStepReadsAsAFreeWritingResult(step: String) {
        val writing =
            ComposeWritingResult.builder()
                .step(ComposeWritingResult.Step.of(step))
                .generated(false)
                .creditsCharged(0L)
                .drafts(listOf())
                .fallbackReason(ComposeWritingResult.FallbackReason.ALL_CANDIDATES_REJECTED)
                .build()

        assertRoundtrips(
            ComposeCreateResponse.ofWritingResult(writing),
            """{"step":"$step","generated":false,"creditsCharged":0,"drafts":[],"fallbackReason":"all_candidates_rejected"}""",
        )
        assertThat(writing.step().known().name).isEqualTo(step.uppercase())
        assertThat(writing.step().value().name).isEqualTo(step.uppercase())
    }

    @ParameterizedTest
    @ValueSource(
        strings =
            [
                "unconfigured",
                "inference_unavailable",
                "detector_unavailable",
                "voice_gate_unavailable",
                "all_candidates_rejected",
            ]
    )
    fun fallbackReasonReadsEveryKnownValue(wire: String) {
        val reason = ComposeWritingResult.FallbackReason.of(wire)

        assertThat(reason.known().name).isEqualTo(wire.uppercase())
        assertThat(reason.value().name).isEqualTo(wire.uppercase())
        assertThat(reason.isValid()).isTrue()
    }

    @Test
    fun aNewWritingStepKeepsItsDrafts() {
        val response =
            read(
                """{"step":"summary","generated":true,"creditsCharged":1,"drafts":[$draftJson],"fallbackReason":"busy"}"""
            )

        val writing = response.asWritingResult()
        assertThat(writing.drafts()).containsExactly(draft)
        assertThat(writing.step().value()).isEqualTo(ComposeWritingResult.Step.Value._UNKNOWN)
        assertThat(writing.fallbackReason().get().value())
            .isEqualTo(ComposeWritingResult.FallbackReason.Value._UNKNOWN)
        assertThat(response.isValid()).isFalse()
    }

    @Test
    fun generationKeepsEachDraftAndItsNextStep() {
        val generation =
            ComposeGenerationResult.builder()
                .generated(true)
                .creditsCharged(1L)
                .drafts(listOf(draft))
                .nextStep("Pick a draft.")
                .build()

        val response = ComposeCreateResponse.ofGenerationResult(generation)

        assertRoundtrips(
            response,
            """{"generated":true,"creditsCharged":1,"drafts":[$draftJson],"nextStep":"Pick a draft."}""",
        )
        assertThat(response.isGenerationResult()).isTrue()
        assertThat(response.isWritingResult()).isFalse()
        assertThat(response.generationResult()).contains(generation)
        assertThat(response.writingResult()).isEmpty()
        assertThat(generation.fallbackReason()).isEmpty()
        assertThat(generation.toBuilder().build()).isEqualTo(generation)
        assertThat(draft.toBuilder().build()).isEqualTo(draft)
        assertThat(draft.detectorScores().deberta()).isEqualTo(91.5)
        assertThat(draft.detectorScores().modernbert()).isEqualTo(88.25)
        assertThat(draft.voiceGate().score()).isEqualTo(97.5)
        assertThat(draft.voiceGate()._passed()).isEqualTo(JsonValue.from(true))
    }

    @Test
    fun anEmptyGenerationWithTheFreeGuidanceStaysAGenerationResult() {
        val rules = List(10) { """{"rule":"Rule $it"}""" }.joinToString()
        val signals = List(26) { """{"action":"Signal $it","multiplier":"1"}""" }.joinToString()

        val response =
            read(
                """
                {
                  "contentRules": [$rules],
                  "engagementMultipliers": [$signals],
                  "followUpQuestions": ["Who reads it?"],
                  "savedStyles": [{"tweetCount": 20, "username": "example_user"}],
                  "creditsCharged": 0,
                  "drafts": [],
                  "fallbackReason": "all_candidates_rejected",
                  "generated": false,
                  "intentUrl": "https://x.com/intent/tweet?text=Query%20plans",
                  "nextStep": "Refine the topic."
                }
                """
            )

        val generation = response.validate().asGenerationResult()
        assertThat(response.isPrepareResult()).isFalse()
        assertThat(generation.generated()).isFalse()
        assertThat(generation.creditsCharged()).isEqualTo(0L)
        assertThat(generation.drafts()).isEmpty()
        assertThat(generation.fallbackReason()).contains("all_candidates_rejected")
        assertThat(generation.nextStep()).isEqualTo("Refine the topic.")
        assertThat(generation._additionalProperties()).containsKeys("contentRules", "savedStyles")
    }

    @Test
    fun anEmptyRefinementWithTheFreeGuidanceStaysAGenerationResult() {
        val guidance = List(20) { "\"Guidance $it\"" }.joinToString()

        val response =
            read(
                """
                {
                  "compositionGuidance": [$guidance],
                  "examplePatterns": [],
                  "creditsCharged": 0,
                  "drafts": [],
                  "fallbackReason": "detector_unavailable",
                  "generated": false,
                  "intentUrl": "https://x.com/intent/tweet?text=Query%20plans",
                  "nextStep": "Refine the topic."
                }
                """
            )

        val generation = response.validate().asGenerationResult()
        assertThat(response.isRefineResult()).isFalse()
        assertThat(generation.drafts()).isEmpty()
        assertThat(generation.fallbackReason()).contains("detector_unavailable")
        assertThat(generation._additionalProperties()).containsKey("compositionGuidance")
    }

    @Test
    fun generatedDraftsWithManyStyleExamplesStayAGenerationResult() {
        val examples = List(50) { "\"Example $it\"" }.joinToString()

        val response =
            read(
                """{"generated":true,"creditsCharged":1,"drafts":[$draftJson],"nextStep":"Pick a draft.","intentUrl":"https://x.com/intent/tweet","styleTweets":[$examples]}"""
            )

        assertThat(response.validate().asGenerationResult().drafts()).containsExactly(draft)
    }

    @Test
    fun wholeNumberScoresAndExtraDraftFieldsRead() {
        val response =
            read(
                """
                {
                  "generated": true,
                  "creditsCharged": 1,
                  "drafts": [
                    {
                      "detectorScores": {"deberta": 91, "modernbert": 88, "roberta": 100},
                      "humanScore": 93,
                      "rank": 1,
                      "text": "The planner picked a sort because the index did not cover the filter.",
                      "voiceGate": {"passed": true, "score": 100, "tier": "clean"}
                    }
                  ],
                  "nextStep": "Pick a draft."
                }
                """
            )

        val read = response.validate().asGenerationResult().drafts().single()
        assertThat(read.humanScore()).isEqualTo(93.0)
        assertThat(read.detectorScores().roberta()).isEqualTo(100.0)
        assertThat(read._additionalProperties()).containsKey("rank")
        assertThat(read.voiceGate()._additionalProperties()).containsKey("tier")
    }

    @Test
    fun aDraftThatFailedTheVoiceCheckIsInvalid() {
        val failed =
            draft
                .toBuilder()
                .voiceGate(
                    VerifiedDraft.VoiceGate.builder()
                        .passed(JsonValue.from(false))
                        .score(12.5)
                        .build()
                )
                .build()

        assertThat(failed.isValid()).isFalse()
        val e = assertThrows<XTwitterScraperInvalidDataException> { failed.validate() }
        assertThat(e).hasMessage("'passed' is invalid, received false")
    }

    @Test
    fun incompleteScoresAreInvalid() {
        val mapper = jsonMapper()

        assertThat(mapper.readValue("{}", jacksonTypeRef<DetectorScores>()).isValid()).isFalse()
        assertThat(mapper.readValue("{}", jacksonTypeRef<OriginalScores>()).isValid()).isFalse()
        assertThat(mapper.readValue("{}", jacksonTypeRef<VerifiedDraft>()).isValid()).isFalse()
        assertThat(read("""{"generated":true}""").isValid()).isFalse()
        assertThat(read("""{"generated":true,"step":"reply"}""").isValid()).isFalse()
    }

    @Test
    fun anEarlierVisitorReadsNewResultsAsUnknown() {
        val visitor =
            object : ComposeCreateResponse.Visitor<String> {
                override fun visitPrepareResult(
                    prepareResult: ComposeCreateResponse.ComposePrepareResult
                ) = "prepare"

                override fun visitRefineResult(
                    refineResult: ComposeCreateResponse.ComposeRefineResult
                ) = "refine"

                override fun visitScoreResult(
                    scoreResult: ComposeCreateResponse.ComposeScoreResult
                ) = "score"

                override fun unknown(json: JsonValue?) = "unknown"
            }

        assertThat(read("""{"step":"reply","generated":false}""").accept(visitor))
            .isEqualTo("unknown")
        assertThat(read("""{"generated":false}""").accept(visitor)).isEqualTo("unknown")
    }
}
