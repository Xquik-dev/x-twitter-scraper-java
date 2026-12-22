// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.services.async

import com.x_twitter_scraper.api.core.ClientOptions
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.core.http.HttpResponseFor
import com.x_twitter_scraper.api.models.compose.ComposeCreateParams
import com.x_twitter_scraper.api.models.compose.ComposeCreateResponse
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

/** AI tweet composition, drafts, writing styles, and radar */
interface ComposeServiceAsync {

    /**
     * Returns a view of this service that provides access to raw HTTP responses for each method.
     */
    fun withRawResponse(): WithRawResponse

    /**
     * Returns a view of this service with the given option modifications applied.
     *
     * The original service is not modified.
     */
    fun withOptions(modifier: Consumer<ClientOptions.Builder>): ComposeServiceAsync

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
    fun create(params: ComposeCreateParams): CompletableFuture<ComposeCreateResponse> =
        create(params, RequestOptions.none())

    /** @see create */
    fun create(
        params: ComposeCreateParams,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse>

    /** @see create */
    fun create(
        body: ComposeCreateParams.Body,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(ComposeCreateParams.builder().body(body).build(), requestOptions)

    /** @see create */
    fun create(body: ComposeCreateParams.Body): CompletableFuture<ComposeCreateResponse> =
        create(body, RequestOptions.none())

    /** @see create */
    fun create(
        composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(
            ComposeCreateParams.Body.ofComposePrepareRequest(composePrepareRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest
    ): CompletableFuture<ComposeCreateResponse> =
        create(composePrepareRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(
            ComposeCreateParams.Body.ofComposeRefineRequest(composeRefineRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest
    ): CompletableFuture<ComposeCreateResponse> =
        create(composeRefineRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(ComposeCreateParams.Body.ofComposeScoreRequest(composeScoreRequest), requestOptions)

    /** @see create */
    fun create(
        composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest
    ): CompletableFuture<ComposeCreateResponse> = create(composeScoreRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(
            ComposeCreateParams.Body.ofComposeTargetTextRequest(composeTargetTextRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest
    ): CompletableFuture<ComposeCreateResponse> =
        create(composeTargetTextRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(
            ComposeCreateParams.Body.ofComposeTargetIdRequest(composeTargetIdRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest
    ): CompletableFuture<ComposeCreateResponse> =
        create(composeTargetIdRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(
            ComposeCreateParams.Body.ofComposeHumanizeRequest(composeHumanizeRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest
    ): CompletableFuture<ComposeCreateResponse> =
        create(composeHumanizeRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(
            ComposeCreateParams.Body.ofComposeThreadRequest(composeThreadRequest),
            requestOptions,
        )

    /** @see create */
    fun create(
        composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest
    ): CompletableFuture<ComposeCreateResponse> =
        create(composeThreadRequest, RequestOptions.none())

    /** @see create */
    fun create(
        composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<ComposeCreateResponse> =
        create(ComposeCreateParams.Body.ofComposeHooksRequest(composeHooksRequest), requestOptions)

    /** @see create */
    fun create(
        composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest
    ): CompletableFuture<ComposeCreateResponse> = create(composeHooksRequest, RequestOptions.none())

    /**
     * A view of [ComposeServiceAsync] that provides access to raw HTTP responses for each method.
     */
    interface WithRawResponse {

        /**
         * Returns a view of this service with the given option modifications applied.
         *
         * The original service is not modified.
         */
        fun withOptions(
            modifier: Consumer<ClientOptions.Builder>
        ): ComposeServiceAsync.WithRawResponse

        /**
         * Returns a raw HTTP response for `post /compose`, but is otherwise the same as
         * [ComposeServiceAsync.create].
         */
        fun create(
            params: ComposeCreateParams
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(params, RequestOptions.none())

        /** @see create */
        fun create(
            params: ComposeCreateParams,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>>

        /** @see create */
        fun create(
            body: ComposeCreateParams.Body,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(ComposeCreateParams.builder().body(body).build(), requestOptions)

        /** @see create */
        fun create(
            body: ComposeCreateParams.Body
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(body, RequestOptions.none())

        /** @see create */
        fun create(
            composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposePrepareRequest(composePrepareRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composePrepareRequest: ComposeCreateParams.Body.ComposePrepareRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composePrepareRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeRefineRequest(composeRefineRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeRefineRequest: ComposeCreateParams.Body.ComposeRefineRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeRefineRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeScoreRequest(composeScoreRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeScoreRequest: ComposeCreateParams.Body.ComposeScoreRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeScoreRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeTargetTextRequest(composeTargetTextRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeTargetTextRequest: ComposeCreateParams.Body.ComposeTargetTextRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeTargetTextRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeTargetIdRequest(composeTargetIdRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeTargetIdRequest: ComposeCreateParams.Body.ComposeTargetIdRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeTargetIdRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeHumanizeRequest(composeHumanizeRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeHumanizeRequest: ComposeCreateParams.Body.ComposeHumanizeRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeHumanizeRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeThreadRequest(composeThreadRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeThreadRequest: ComposeCreateParams.Body.ComposeThreadRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeThreadRequest, RequestOptions.none())

        /** @see create */
        fun create(
            composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(
                ComposeCreateParams.Body.ofComposeHooksRequest(composeHooksRequest),
                requestOptions,
            )

        /** @see create */
        fun create(
            composeHooksRequest: ComposeCreateParams.Body.ComposeHooksRequest
        ): CompletableFuture<HttpResponseFor<ComposeCreateResponse>> =
            create(composeHooksRequest, RequestOptions.none())
    }
}
