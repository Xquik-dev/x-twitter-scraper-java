// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.services.blocking

import com.google.errorprone.annotations.MustBeClosed
import com.x_twitter_scraper.api.core.ClientOptions
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.core.http.HttpResponseFor
import com.x_twitter_scraper.api.models.compose.ComposeCreateParams
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse
import java.util.function.Consumer

/** AI tweet composition, drafts, writing styles, and radar */
interface ComposeService {

    /**
     * Returns a view of this service that provides access to raw HTTP responses for each method.
     */
    fun withRawResponse(): WithRawResponse

    /**
     * Returns a view of this service with the given option modifications applied.
     *
     * The original service is not modified.
     */
    fun withOptions(modifier: Consumer<ClientOptions.Builder>): ComposeService

    /**
     * Compose and refine posts with facts from xai-org/x-algorithm. The score step checks text. It
     * never predicts reach or engagement.
     *
     * Use reply or quote with targetText or a saved tweetId. Compose checks your gallery and
     * monitor events first and never fetches from X. Use humanize to rewrite a draft. Use thread
     * for 2 to 7 posts or hooks for 3 to 5 openings. Use generate, or set generate to true on
     * compose or refine, to request drafts. Otherwise compose and refine return free guidance.
     *
     * Compose, generate and refine drop failing drafts and return the rest. Reply, quote, humanize,
     * thread and hooks return every post or none. A request costs 1 credit if you receive any
     * drafts. If no draft passes or the service fails, drafts is empty and free.
     */
    fun create(params: ComposeCreateParams): ComposeCreateResponse =
        create(params, RequestOptions.none())

    /** @see create */
    fun create(
        params: ComposeCreateParams,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse

    /** @see create */
    fun create(
        body: ComposeCreateParams.Body,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(ComposeCreateParams.builder().body(body).build(), requestOptions)

    /** @see create */
    fun create(body: ComposeCreateParams.Body): ComposeCreateResponse =
        create(body, RequestOptions.none())

    /** @see create */
    fun create(
        composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(
            ComposeCreateParams.Body.ofComposePrepareRequest(composePrepareRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest
    ): ComposeCreateResponse = create(composePrepareRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(
            ComposeCreateParams.Body.ofComposeRefineRequest(composeRefineRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest
    ): ComposeCreateResponse = create(composeRefineRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(ComposeCreateParams.Body.ofComposeScoreRequest(composeScoreRequest), requestOptions)

    /** @see create */
    fun create(
        composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest
    ): ComposeCreateResponse = create(composeScoreRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(
            ComposeCreateParams.Body.ofComposeTargetTextRequest(composeTargetTextRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest
    ): ComposeCreateResponse = create(composeTargetTextRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(
            ComposeCreateParams.Body.ofComposeTargetIdRequest(composeTargetIdRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest
    ): ComposeCreateResponse = create(composeTargetIdRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(
            ComposeCreateParams.Body.ofComposeHumanizeRequest(composeHumanizeRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest
    ): ComposeCreateResponse = create(composeHumanizeRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(
            ComposeCreateParams.Body.ofComposeThreadRequest(composeThreadRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest
    ): ComposeCreateResponse = create(composeThreadRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): ComposeCreateResponse =
        create(ComposeCreateParams.Body.ofComposeHooksRequest(composeHooksRequest), requestOptions)

    /** @see create */
    fun create(
        composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest
    ): ComposeCreateResponse = create(composeHooksRequest, RequestOptions.none())

    /** A view of [ComposeService] that provides access to raw HTTP responses for each method. */
    interface WithRawResponse {

        /**
         * Returns a view of this service with the given option modifications applied.
         *
         * The original service is not modified.
         */
        fun withOptions(modifier: Consumer<ClientOptions.Builder>): ComposeService.WithRawResponse

        /**
         * Returns a raw HTTP response for `post /compose`, but is otherwise the same as
         * [ComposeService.create].
         */
        @MustBeClosed
        fun create(params: ComposeCreateParams): HttpResponseFor<ComposeCreateResponse> =
            create(params, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            params: ComposeCreateParams,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse>

        /** @see create */
        @MustBeClosed
        fun create(
            body: ComposeCreateParams.Body,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(ComposeCreateParams.builder().body(body).build(), requestOptions)

        /** @see create */
        @MustBeClosed
        fun create(body: ComposeCreateParams.Body): HttpResponseFor<ComposeCreateResponse> =
            create(body, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposePrepareRequest(composePrepareRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composePrepareRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeRefineRequest(composeRefineRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeRefineRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeScoreRequest(composeScoreRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeScoreRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeTargetTextRequest(composeTargetTextRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeTargetTextRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeTargetIdRequest(composeTargetIdRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeTargetIdRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeHumanizeRequest(composeHumanizeRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeHumanizeRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeThreadRequest(composeThreadRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeThreadRequest, RequestOptions.none())

        /** @see create */
        @MustBeClosed
        fun create(
            composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): HttpResponseFor<ComposeCreateResponse> =
            create(
                ComposeCreateParams.Body.ofComposeHooksRequest(composeHooksRequest),
                requestOptions,
            )

        /** @see create */
        @MustBeClosed
        fun create(
            composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest
        ): HttpResponseFor<ComposeCreateResponse> =
            create(composeHooksRequest, RequestOptions.none())
    }
}
