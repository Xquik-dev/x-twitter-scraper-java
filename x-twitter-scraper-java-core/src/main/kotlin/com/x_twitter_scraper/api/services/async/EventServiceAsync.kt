// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.services.async

import com.x_twitter_scraper.api.core.ClientOptions
import com.x_twitter_scraper.api.core.RequestOptions
import com.x_twitter_scraper.api.core.http.AsyncCursorAutoPager
import com.x_twitter_scraper.api.core.http.AsyncStreamResponse
import com.x_twitter_scraper.api.core.http.HttpResponseFor
import com.x_twitter_scraper.api.core.http.StreamResponse
import com.x_twitter_scraper.api.core.http.toCursorPage
import com.x_twitter_scraper.api.models.events.Event
import com.x_twitter_scraper.api.models.events.EventDetail
import com.x_twitter_scraper.api.models.events.EventListParams
import com.x_twitter_scraper.api.models.events.EventListResponse
import com.x_twitter_scraper.api.models.events.EventRetrieveParams
import com.x_twitter_scraper.api.models.events.EventStreamParams
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer

/** Activity events from monitored accounts */
interface EventServiceAsync {

    /**
     * Returns a view of this service that provides access to raw HTTP responses for each method.
     */
    fun withRawResponse(): WithRawResponse

    /**
     * Returns a view of this service with the given option modifications applied.
     *
     * The original service is not modified.
     */
    fun withOptions(modifier: Consumer<ClientOptions.Builder>): EventServiceAsync

    /** Get event */
    fun retrieve(id: String): CompletableFuture<EventDetail> =
        retrieve(id, EventRetrieveParams.none())

    /** @see retrieve */
    fun retrieve(
        id: String,
        params: EventRetrieveParams = EventRetrieveParams.none(),
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<EventDetail> = retrieve(params.toBuilder().id(id).build(), requestOptions)

    /** @see retrieve */
    fun retrieve(
        id: String,
        params: EventRetrieveParams = EventRetrieveParams.none(),
    ): CompletableFuture<EventDetail> = retrieve(id, params, RequestOptions.none())

    /** @see retrieve */
    fun retrieve(
        params: EventRetrieveParams,
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<EventDetail>

    /** @see retrieve */
    fun retrieve(params: EventRetrieveParams): CompletableFuture<EventDetail> =
        retrieve(params, RequestOptions.none())

    /** @see retrieve */
    fun retrieve(id: String, requestOptions: RequestOptions): CompletableFuture<EventDetail> =
        retrieve(id, EventRetrieveParams.none(), requestOptions)

    /** List events */
    fun list(): CompletableFuture<EventListResponse> = list(EventListParams.none())

    /** @see list */
    fun list(
        params: EventListParams = EventListParams.none(),
        requestOptions: RequestOptions = RequestOptions.none(),
    ): CompletableFuture<EventListResponse>

    /** @see list */
    fun list(
        params: EventListParams = EventListParams.none()
    ): CompletableFuture<EventListResponse> = list(params, RequestOptions.none())

    /** @see list */
    fun list(requestOptions: RequestOptions): CompletableFuture<EventListResponse> =
        list(EventListParams.none(), requestOptions)

    /**
     * Asynchronously iterates all pages of [list] following `nextCursor` while `hasMore` is true.
     */
    fun listAutoPaginate(): AsyncCursorAutoPager<Event> = listAutoPaginate(EventListParams.none())

    /** @see listAutoPaginate */
    fun listAutoPaginate(params: EventListParams): AsyncCursorAutoPager<Event> =
        listAutoPaginate(params, RequestOptions.none())

    /** @see listAutoPaginate */
    fun listAutoPaginate(
        params: EventListParams,
        requestOptions: RequestOptions,
    ): AsyncCursorAutoPager<Event> =
        AsyncCursorAutoPager(
            { list(params, requestOptions).thenApply { it.toCursorPage() } },
            { cursor ->
                list(params.toBuilder().cursor(cursor).build(), requestOptions).thenApply {
                    it.toCursorPage()
                }
            },
        )

    /**
     * Streams the account's monitor events as server-sent events, each named by its event type and
     * numbered by its event ID. A reconnect that sends Last-Event-ID first gets every event after
     * that one from the last 30 days, then each new event. A connection lasts up to 30 minutes and
     * sends a comment every 15 seconds while idle. Keep up to 5 streams open per account. Events
     * and streams cost no credits.
     */
    fun stream(): AsyncStreamResponse<Event> = stream(EventStreamParams.none())

    /** @see stream */
    fun stream(
        params: EventStreamParams = EventStreamParams.none(),
        requestOptions: RequestOptions = RequestOptions.none(),
    ): AsyncStreamResponse<Event>

    /** @see stream */
    fun stream(params: EventStreamParams = EventStreamParams.none()): AsyncStreamResponse<Event> =
        stream(params, RequestOptions.none())

    /** @see stream */
    fun stream(requestOptions: RequestOptions): AsyncStreamResponse<Event> =
        stream(EventStreamParams.none(), requestOptions)

    /** A view of [EventServiceAsync] that provides access to raw HTTP responses for each method. */
    interface WithRawResponse {

        /**
         * Returns a view of this service with the given option modifications applied.
         *
         * The original service is not modified.
         */
        fun withOptions(
            modifier: Consumer<ClientOptions.Builder>
        ): EventServiceAsync.WithRawResponse

        /**
         * Returns a raw HTTP response for `get /events/{id}`, but is otherwise the same as
         * [EventServiceAsync.retrieve].
         */
        fun retrieve(id: String): CompletableFuture<HttpResponseFor<EventDetail>> =
            retrieve(id, EventRetrieveParams.none())

        /** @see retrieve */
        fun retrieve(
            id: String,
            params: EventRetrieveParams = EventRetrieveParams.none(),
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<EventDetail>> =
            retrieve(params.toBuilder().id(id).build(), requestOptions)

        /** @see retrieve */
        fun retrieve(
            id: String,
            params: EventRetrieveParams = EventRetrieveParams.none(),
        ): CompletableFuture<HttpResponseFor<EventDetail>> =
            retrieve(id, params, RequestOptions.none())

        /** @see retrieve */
        fun retrieve(
            params: EventRetrieveParams,
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<EventDetail>>

        /** @see retrieve */
        fun retrieve(params: EventRetrieveParams): CompletableFuture<HttpResponseFor<EventDetail>> =
            retrieve(params, RequestOptions.none())

        /** @see retrieve */
        fun retrieve(
            id: String,
            requestOptions: RequestOptions,
        ): CompletableFuture<HttpResponseFor<EventDetail>> =
            retrieve(id, EventRetrieveParams.none(), requestOptions)

        /**
         * Returns a raw HTTP response for `get /events`, but is otherwise the same as
         * [EventServiceAsync.list].
         */
        fun list(): CompletableFuture<HttpResponseFor<EventListResponse>> =
            list(EventListParams.none())

        /** @see list */
        fun list(
            params: EventListParams = EventListParams.none(),
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<EventListResponse>>

        /** @see list */
        fun list(
            params: EventListParams = EventListParams.none()
        ): CompletableFuture<HttpResponseFor<EventListResponse>> =
            list(params, RequestOptions.none())

        /** @see list */
        fun list(
            requestOptions: RequestOptions
        ): CompletableFuture<HttpResponseFor<EventListResponse>> =
            list(EventListParams.none(), requestOptions)

        /**
         * Returns a raw HTTP response for `get /events/stream`, but is otherwise the same as
         * [EventServiceAsync.stream].
         */
        fun stream(): CompletableFuture<HttpResponseFor<StreamResponse<Event>>> =
            stream(EventStreamParams.none())

        /** @see stream */
        fun stream(
            params: EventStreamParams = EventStreamParams.none(),
            requestOptions: RequestOptions = RequestOptions.none(),
        ): CompletableFuture<HttpResponseFor<StreamResponse<Event>>>

        /** @see stream */
        fun stream(
            params: EventStreamParams = EventStreamParams.none()
        ): CompletableFuture<HttpResponseFor<StreamResponse<Event>>> =
            stream(params, RequestOptions.none())

        /** @see stream */
        fun stream(
            requestOptions: RequestOptions
        ): CompletableFuture<HttpResponseFor<StreamResponse<Event>>> =
            stream(EventStreamParams.none(), requestOptions)
    }
}
