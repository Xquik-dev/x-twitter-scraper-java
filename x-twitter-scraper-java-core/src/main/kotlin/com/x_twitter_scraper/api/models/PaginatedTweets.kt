// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models

import com.fasterxml.jackson.annotation.JsonAnyGetter
import com.fasterxml.jackson.annotation.JsonAnySetter
import com.fasterxml.jackson.annotation.JsonCreator
import com.fasterxml.jackson.annotation.JsonProperty
import com.x_twitter_scraper.api.core.ExcludeMissing
import com.x_twitter_scraper.api.core.JsonField
import com.x_twitter_scraper.api.core.JsonMissing
import com.x_twitter_scraper.api.core.JsonValue
import com.x_twitter_scraper.api.core.checkKnown
import com.x_twitter_scraper.api.core.checkRequired
import com.x_twitter_scraper.api.core.toImmutable
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException
import java.time.OffsetDateTime
import java.util.Collections
import java.util.Objects
import java.util.Optional
import kotlin.jvm.optionals.getOrNull

/**
 * No-mode search, user Tweet, user reply, and direct reply reads use automatic coverage. Shape,
 * filters, aliases, and billing stay compatible. Unprefixed cursors remain legacy. Follow
 * next_cursor while has_next_page is true. An empty filtered page can still have has_next_page
 * true.
 */
class PaginatedTweets
@JsonCreator(mode = JsonCreator.Mode.DISABLED)
private constructor(
    private val hasNextPage: JsonField<Boolean>,
    private val nextCursor: JsonField<String>,
    private val nextStep: JsonField<String>,
    private val tweets: JsonField<List<SearchTweet>>,
    private val filteredCount: JsonField<Long>,
    private val readBackTo: JsonField<OffsetDateTime>,
    private val searchContext: JsonField<SearchContext>,
    private val searchedQuery: JsonField<String>,
    private val hiddenTimeline: JsonField<Boolean>,
    private val endReason: JsonField<CoverageEndReason>,
    private val windowComplete: JsonField<Boolean>,
    private val skipped: JsonField<List<Skipped>>,
    private val topicFilter: JsonField<TopicFilterSummary>,
    private val imageFilter: JsonField<ImageFilterSummary>,
    private val failedIds: JsonField<List<String>>,
    private val unprocessedIds: JsonField<List<String>>,
    private val complete: JsonField<Boolean>,
    private val additionalProperties: MutableMap<String, JsonValue>,
) {

    @JsonCreator
    private constructor(
        @JsonProperty("has_next_page")
        @ExcludeMissing
        hasNextPage: JsonField<Boolean> = JsonMissing.of(),
        @JsonProperty("next_cursor")
        @ExcludeMissing
        nextCursor: JsonField<String> = JsonMissing.of(),
        @JsonProperty("next_step") @ExcludeMissing nextStep: JsonField<String> = JsonMissing.of(),
        @JsonProperty("tweets")
        @ExcludeMissing
        tweets: JsonField<List<SearchTweet>> = JsonMissing.of(),
        @JsonProperty("filtered_count")
        @ExcludeMissing
        filteredCount: JsonField<Long> = JsonMissing.of(),
        @JsonProperty("readBackTo")
        @ExcludeMissing
        readBackTo: JsonField<OffsetDateTime> = JsonMissing.of(),
        @JsonProperty("searchContext")
        @ExcludeMissing
        searchContext: JsonField<SearchContext> = JsonMissing.of(),
        @JsonProperty("searchedQuery")
        @ExcludeMissing
        searchedQuery: JsonField<String> = JsonMissing.of(),
        @JsonProperty("hiddenTimeline")
        @ExcludeMissing
        hiddenTimeline: JsonField<Boolean> = JsonMissing.of(),
        @JsonProperty("endReason")
        @ExcludeMissing
        endReason: JsonField<CoverageEndReason> = JsonMissing.of(),
        @JsonProperty("windowComplete")
        @ExcludeMissing
        windowComplete: JsonField<Boolean> = JsonMissing.of(),
        @JsonProperty("skipped")
        @ExcludeMissing
        skipped: JsonField<List<Skipped>> = JsonMissing.of(),
        @JsonProperty("topicFilter")
        @ExcludeMissing
        topicFilter: JsonField<TopicFilterSummary> = JsonMissing.of(),
        @JsonProperty("imageFilter")
        @ExcludeMissing
        imageFilter: JsonField<ImageFilterSummary> = JsonMissing.of(),
        @JsonProperty("failed_ids")
        @ExcludeMissing
        failedIds: JsonField<List<String>> = JsonMissing.of(),
        @JsonProperty("unprocessed_ids")
        @ExcludeMissing
        unprocessedIds: JsonField<List<String>> = JsonMissing.of(),
        @JsonProperty("complete") @ExcludeMissing complete: JsonField<Boolean> = JsonMissing.of(),
    ) : this(
        hasNextPage,
        nextCursor,
        nextStep,
        tweets,
        filteredCount,
        readBackTo,
        searchContext,
        searchedQuery,
        hiddenTimeline,
        endReason,
        windowComplete,
        skipped,
        topicFilter,
        imageFilter,
        failedIds,
        unprocessedIds,
        complete,
        mutableMapOf(),
    )

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun hasNextPage(): Boolean = hasNextPage.getRequired("has_next_page")

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun nextCursor(): String = nextCursor.getRequired("next_cursor")

    /**
     * What to do next. Only a page with more pages has it, and a final page leaves it out.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun nextStep(): Optional<String> = nextStep.getOptional("next_step")

    /**
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or is
     *   unexpectedly missing or null.
     */
    fun tweets(): List<SearchTweet> = tweets.getRequired("tweets")

    /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
    fun filteredCount(): Optional<Long> = filteredCount.getOptional("filtered_count")

    /**
     * How far back a filtered Latest search has read, in UTC. Xquik checked every newer post, so an
     * empty page still moves this time back.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun readBackTo(): Optional<OffsetDateTime> = readBackTo.getOptional("readBackTo")

    /**
     * What X shows beside a search's posts that is the same for every reader. Present on a search
     * for a cashtag X has a card for, such as $BTC.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun searchContext(): Optional<SearchContext> = searchContext.getOptional("searchContext")

    /**
     * Search q as X ran it, when Xquik fixed it.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun searchedQuery(): Optional<String> = searchedQuery.getOptional("searchedQuery")

    /**
     * Present on an empty last page when X shows this account's timeline to nobody. The page is
     * empty because of that, so it doesn't mean the account posted nothing. A retry returns the
     * same page.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun hiddenTimeline(): Optional<Boolean> = hiddenTimeline.getOptional("hiddenTimeline")

    /**
     * Present on a last page that X cut short. `stalled` means X returned no new results 2 times in
     * a row, 30 s apart. The list may hold more. Read it again later without cursor.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun endReason(): Optional<CoverageEndReason> = endReason.getOptional("endReason")

    /**
     * Present on a last page whose sources all read past its start time.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun windowComplete(): Optional<Boolean> = windowComplete.getOptional("windowComplete")

    /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
    fun skipped(): Optional<List<Skipped>> = skipped.getOptional("skipped")

    /**
     * Requested post IDs that failed to load, in request order. They cost nothing. Retry them.
     * Absent when every post loaded.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun failedIds(): Optional<List<String>> = failedIds.getOptional("failed_ids")

    /**
     * Requested post IDs skipped because your credits ran out, in request order. They cost nothing.
     * Retry them after adding credits. Absent when your credits covered every post.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun unprocessedIds(): Optional<List<String>> = unprocessedIds.getOptional("unprocessed_ids")

    /**
     * Present as false only on cursor pages when X search was busy and the page ended early.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun complete(): Optional<Boolean> = complete.getOptional("complete")

    /**
     * Returns the raw JSON value of [hasNextPage].
     *
     * Unlike [hasNextPage], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("has_next_page")
    @ExcludeMissing
    fun _hasNextPage(): JsonField<Boolean> = hasNextPage

    /**
     * Returns the raw JSON value of [nextCursor].
     *
     * Unlike [nextCursor], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("next_cursor") @ExcludeMissing fun _nextCursor(): JsonField<String> = nextCursor

    /**
     * Returns the raw JSON value of [nextStep].
     *
     * Unlike [nextStep], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("next_step") @ExcludeMissing fun _nextStep(): JsonField<String> = nextStep

    /**
     * Returns the raw JSON value of [tweets].
     *
     * Unlike [tweets], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("tweets") @ExcludeMissing fun _tweets(): JsonField<List<SearchTweet>> = tweets

    /**
     * Returns the raw JSON value of [filteredCount].
     *
     * Unlike [filteredCount], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("filtered_count")
    @ExcludeMissing
    fun _filteredCount(): JsonField<Long> = filteredCount

    /**
     * Returns the raw JSON value of [readBackTo].
     *
     * Unlike [readBackTo], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("readBackTo")
    @ExcludeMissing
    fun _readBackTo(): JsonField<OffsetDateTime> = readBackTo

    /**
     * Returns the raw JSON value of [searchContext].
     *
     * Unlike [searchContext], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("searchContext")
    @ExcludeMissing
    fun _searchContext(): JsonField<SearchContext> = searchContext

    /**
     * Returns the raw JSON value of [searchedQuery].
     *
     * Unlike [searchedQuery], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("searchedQuery")
    @ExcludeMissing
    fun _searchedQuery(): JsonField<String> = searchedQuery

    /**
     * Returns the raw JSON value of [hiddenTimeline].
     *
     * Unlike [hiddenTimeline], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("hiddenTimeline")
    @ExcludeMissing
    fun _hiddenTimeline(): JsonField<Boolean> = hiddenTimeline

    /**
     * Returns the raw JSON value of [endReason].
     *
     * Unlike [endReason], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("endReason")
    @ExcludeMissing
    fun _endReason(): JsonField<CoverageEndReason> = endReason

    /**
     * Returns the raw JSON value of [windowComplete].
     *
     * Unlike [windowComplete], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("windowComplete")
    @ExcludeMissing
    fun _windowComplete(): JsonField<Boolean> = windowComplete

    /**
     * Returns the raw JSON value of [skipped].
     *
     * Unlike [skipped], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("skipped") @ExcludeMissing fun _skipped(): JsonField<List<Skipped>> = skipped

    /**
     * What the topic filter asked & how many posts it kept. Present when the request sent topic.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun topicFilter(): Optional<TopicFilterSummary> = topicFilter.getOptional("topicFilter")

    /**
     * Returns the raw JSON value of [topicFilter].
     *
     * Unlike [topicFilter], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("topicFilter")
    @ExcludeMissing
    fun _topicFilter(): JsonField<TopicFilterSummary> = topicFilter

    /**
     * What the image filter asked & how many posts it kept. Present when the request sent
     * imageShows.
     *
     * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
     */
    fun imageFilter(): Optional<ImageFilterSummary> = imageFilter.getOptional("imageFilter")

    /**
     * Returns the raw JSON value of [imageFilter].
     *
     * Unlike [imageFilter], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("imageFilter")
    @ExcludeMissing
    fun _imageFilter(): JsonField<ImageFilterSummary> = imageFilter

    /**
     * Returns the raw JSON value of [failedIds].
     *
     * Unlike [failedIds], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("failed_ids")
    @ExcludeMissing
    fun _failedIds(): JsonField<List<String>> = failedIds

    /**
     * Returns the raw JSON value of [unprocessedIds].
     *
     * Unlike [unprocessedIds], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("unprocessed_ids")
    @ExcludeMissing
    fun _unprocessedIds(): JsonField<List<String>> = unprocessedIds

    /**
     * Returns the raw JSON value of [complete].
     *
     * Unlike [complete], this method doesn't throw if the JSON field has an unexpected type.
     */
    @JsonProperty("complete") @ExcludeMissing fun _complete(): JsonField<Boolean> = complete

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
         * Returns a mutable builder for constructing an instance of [PaginatedTweets].
         *
         * The following fields are required:
         * ```java
         * .hasNextPage()
         * .nextCursor()
         * .tweets()
         * ```
         */
        @JvmStatic fun builder() = Builder()
    }

    /** A builder for [PaginatedTweets]. */
    class Builder internal constructor() {

        private var hasNextPage: JsonField<Boolean>? = null
        private var nextCursor: JsonField<String>? = null
        private var nextStep: JsonField<String> = JsonMissing.of()
        private var tweets: JsonField<MutableList<SearchTweet>>? = null
        private var filteredCount: JsonField<Long> = JsonMissing.of()
        private var readBackTo: JsonField<OffsetDateTime> = JsonMissing.of()
        private var searchContext: JsonField<SearchContext> = JsonMissing.of()
        private var searchedQuery: JsonField<String> = JsonMissing.of()
        private var hiddenTimeline: JsonField<Boolean> = JsonMissing.of()
        private var endReason: JsonField<CoverageEndReason> = JsonMissing.of()
        private var windowComplete: JsonField<Boolean> = JsonMissing.of()
        private var skipped: JsonField<MutableList<Skipped>>? = null
        private var topicFilter: JsonField<TopicFilterSummary> = JsonMissing.of()
        private var imageFilter: JsonField<ImageFilterSummary> = JsonMissing.of()
        private var failedIds: JsonField<MutableList<String>>? = null
        private var unprocessedIds: JsonField<MutableList<String>>? = null
        private var complete: JsonField<Boolean> = JsonMissing.of()
        private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

        @JvmSynthetic
        internal fun from(paginatedTweets: PaginatedTweets) = apply {
            hasNextPage = paginatedTweets.hasNextPage
            nextCursor = paginatedTweets.nextCursor
            nextStep = paginatedTweets.nextStep
            tweets = paginatedTweets.tweets.map { it.toMutableList() }
            filteredCount = paginatedTweets.filteredCount
            readBackTo = paginatedTweets.readBackTo
            searchContext = paginatedTweets.searchContext
            searchedQuery = paginatedTweets.searchedQuery
            hiddenTimeline = paginatedTweets.hiddenTimeline
            endReason = paginatedTweets.endReason
            windowComplete = paginatedTweets.windowComplete
            skipped = paginatedTweets.skipped.map { it.toMutableList() }
            topicFilter = paginatedTweets.topicFilter
            imageFilter = paginatedTweets.imageFilter
            failedIds = paginatedTweets.failedIds.map { it.toMutableList() }
            unprocessedIds = paginatedTweets.unprocessedIds.map { it.toMutableList() }
            complete = paginatedTweets.complete
            additionalProperties = paginatedTweets.additionalProperties.toMutableMap()
        }

        fun hasNextPage(hasNextPage: Boolean) = hasNextPage(JsonField.of(hasNextPage))

        /** Sets [Builder.hasNextPage] to an arbitrary JSON value. */
        fun hasNextPage(hasNextPage: JsonField<Boolean>) = apply { this.hasNextPage = hasNextPage }

        fun nextCursor(nextCursor: String) = nextCursor(JsonField.of(nextCursor))

        /** Sets [Builder.nextCursor] to an arbitrary JSON value. */
        fun nextCursor(nextCursor: JsonField<String>) = apply { this.nextCursor = nextCursor }

        /** What to do next. Only a page with more pages has it, and a final page leaves it out. */
        fun nextStep(nextStep: String) = nextStep(JsonField.of(nextStep))

        /** Sets [Builder.nextStep] to an arbitrary JSON value. */
        fun nextStep(nextStep: JsonField<String>) = apply { this.nextStep = nextStep }

        fun tweets(tweets: List<SearchTweet>) = tweets(JsonField.of(tweets))

        /** Sets [Builder.tweets] to an arbitrary JSON value. */
        fun tweets(tweets: JsonField<List<SearchTweet>>) = apply {
            this.tweets = tweets.map { it.toMutableList() }
        }

        /**
         * Adds a single [SearchTweet] to [tweets].
         *
         * @throws IllegalStateException if the field was previously set to a non-list.
         */
        fun addTweet(tweet: SearchTweet) = apply {
            tweets =
                (tweets ?: JsonField.of(mutableListOf())).also {
                    checkKnown("tweets", it).add(tweet)
                }
        }

        fun filteredCount(filteredCount: Long) = filteredCount(JsonField.of(filteredCount))

        /** Sets [Builder.filteredCount] to an arbitrary JSON value. */
        fun filteredCount(filteredCount: JsonField<Long>) = apply {
            this.filteredCount = filteredCount
        }

        /**
         * How far back a filtered Latest search has read, in UTC. Xquik checked every newer post,
         * so an empty page still moves this time back.
         */
        fun readBackTo(readBackTo: OffsetDateTime) = readBackTo(JsonField.of(readBackTo))

        /** Sets [Builder.readBackTo] to an arbitrary JSON value. */
        fun readBackTo(readBackTo: JsonField<OffsetDateTime>) = apply {
            this.readBackTo = readBackTo
        }

        /**
         * What X shows beside a search's posts that is the same for every reader. Present on a
         * search for a cashtag X has a card for, such as $BTC.
         */
        fun searchContext(searchContext: SearchContext) = searchContext(JsonField.of(searchContext))

        /** Sets [Builder.searchContext] to an arbitrary JSON value. */
        fun searchContext(searchContext: JsonField<SearchContext>) = apply {
            this.searchContext = searchContext
        }

        /** Search q as X ran it, when Xquik fixed it. */
        fun searchedQuery(searchedQuery: String) = searchedQuery(JsonField.of(searchedQuery))

        /** Sets [Builder.searchedQuery] to an arbitrary JSON value. */
        fun searchedQuery(searchedQuery: JsonField<String>) = apply {
            this.searchedQuery = searchedQuery
        }

        /**
         * Present on an empty last page when X shows this account's timeline to nobody. The page is
         * empty because of that, so it doesn't mean the account posted nothing. A retry returns the
         * same page.
         */
        fun hiddenTimeline(hiddenTimeline: Boolean) = hiddenTimeline(JsonField.of(hiddenTimeline))

        /**
         * Present on a last page that X cut short. `stalled` means X returned no new results 2
         * times in a row, 30 s apart. The list may hold more. Read it again later without cursor.
         */
        fun endReason(endReason: CoverageEndReason) = endReason(JsonField.of(endReason))

        /** Present on a last page whose sources all read past its start time. */
        fun windowComplete(windowComplete: Boolean) = windowComplete(JsonField.of(windowComplete))

        /** Sets [Builder.hiddenTimeline] to an arbitrary JSON value. */
        fun hiddenTimeline(hiddenTimeline: JsonField<Boolean>) = apply {
            this.hiddenTimeline = hiddenTimeline
        }

        /** Sets [Builder.endReason] to an arbitrary JSON value. */
        fun endReason(endReason: JsonField<CoverageEndReason>) = apply {
            this.endReason = endReason
        }

        /** Sets [Builder.windowComplete] to an arbitrary JSON value. */
        fun windowComplete(windowComplete: JsonField<Boolean>) = apply {
            this.windowComplete = windowComplete
        }

        fun skipped(skipped: List<Skipped>) = skipped(JsonField.of(skipped))

        /** Sets [Builder.skipped] to an arbitrary JSON value. */
        fun skipped(skipped: JsonField<List<Skipped>>) = apply {
            this.skipped = skipped.map { it.toMutableList() }
        }

        /**
         * Adds a single [Skipped] to [skipped].
         *
         * @throws IllegalStateException if the field was previously set to a non-list.
         */
        fun addSkipped(skipped: Skipped) = apply {
            this.skipped =
                (this.skipped ?: JsonField.of(mutableListOf())).also {
                    checkKnown("skipped", it).add(skipped)
                }
        }

        /**
         * What the topic filter asked & how many posts it kept. Present when the request sent
         * topic.
         */
        fun topicFilter(topicFilter: TopicFilterSummary) = topicFilter(JsonField.of(topicFilter))

        /**
         * Sets [Builder.topicFilter] to an arbitrary JSON value.
         *
         * You should usually call [Builder.topicFilter] with a well-typed [TopicFilterSummary]
         * value instead. This method is primarily for setting the field to an undocumented or not
         * yet supported value.
         */
        fun topicFilter(topicFilter: JsonField<TopicFilterSummary>) = apply {
            this.topicFilter = topicFilter
        }

        /**
         * What the image filter asked & how many posts it kept. Present when the request sent
         * imageShows.
         */
        fun imageFilter(imageFilter: ImageFilterSummary) = imageFilter(JsonField.of(imageFilter))

        /**
         * Sets [Builder.imageFilter] to an arbitrary JSON value.
         *
         * You should usually call [Builder.imageFilter] with a well-typed [ImageFilterSummary]
         * value instead. This method is primarily for setting the field to an undocumented or not
         * yet supported value.
         */
        fun imageFilter(imageFilter: JsonField<ImageFilterSummary>) = apply {
            this.imageFilter = imageFilter
        }

        /**
         * Requested post IDs that failed to load, in request order. They cost nothing. Retry them.
         * Absent when every post loaded.
         */
        fun failedIds(failedIds: List<String>) = failedIds(JsonField.of(failedIds))

        /** Sets [Builder.failedIds] to an arbitrary JSON value. */
        fun failedIds(failedIds: JsonField<List<String>>) = apply {
            this.failedIds = failedIds.map { it.toMutableList() }
        }

        /**
         * Adds a single [String] to [failedIds].
         *
         * @throws IllegalStateException if the field was previously set to a non-list.
         */
        fun addFailedId(failedId: String) = apply {
            failedIds =
                (failedIds ?: JsonField.of(mutableListOf())).also {
                    checkKnown("failedIds", it).add(failedId)
                }
        }

        /**
         * Requested post IDs skipped because your credits ran out, in request order. They cost
         * nothing. Retry them after adding credits. Absent when your credits covered every post.
         */
        fun unprocessedIds(unprocessedIds: List<String>) =
            unprocessedIds(JsonField.of(unprocessedIds))

        /** Sets [Builder.unprocessedIds] to an arbitrary JSON value. */
        fun unprocessedIds(unprocessedIds: JsonField<List<String>>) = apply {
            this.unprocessedIds = unprocessedIds.map { it.toMutableList() }
        }

        /**
         * Adds a single [String] to [unprocessedIds].
         *
         * @throws IllegalStateException if the field was previously set to a non-list.
         */
        fun addUnprocessedId(unprocessedId: String) = apply {
            unprocessedIds =
                (unprocessedIds ?: JsonField.of(mutableListOf())).also {
                    checkKnown("unprocessedIds", it).add(unprocessedId)
                }
        }

        /**
         * Present as false only on cursor pages when X search was busy and the page ended early.
         */
        fun complete(complete: Boolean) = complete(JsonField.of(complete))

        /** Sets [Builder.complete] to an arbitrary JSON value. */
        fun complete(complete: JsonField<Boolean>) = apply { this.complete = complete }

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
         * Returns an immutable instance of [PaginatedTweets].
         *
         * Further updates to this [Builder] will not mutate the returned instance.
         *
         * The following fields are required:
         * ```java
         * .hasNextPage()
         * .nextCursor()
         * .tweets()
         * ```
         *
         * @throws IllegalStateException if any required field is unset.
         */
        fun build(): PaginatedTweets =
            PaginatedTweets(
                checkRequired("hasNextPage", hasNextPage),
                checkRequired("nextCursor", nextCursor),
                nextStep,
                checkRequired("tweets", tweets).map { it.toImmutable() },
                filteredCount,
                readBackTo,
                searchContext,
                searchedQuery,
                hiddenTimeline,
                endReason,
                windowComplete,
                (skipped ?: JsonMissing.of()).map { it.toImmutable() },
                topicFilter,
                imageFilter,
                (failedIds ?: JsonMissing.of()).map { it.toImmutable() },
                (unprocessedIds ?: JsonMissing.of()).map { it.toImmutable() },
                complete,
                additionalProperties.toMutableMap(),
            )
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
    fun validate(): PaginatedTweets = apply {
        if (validated) {
            return@apply
        }

        hasNextPage()
        nextCursor()
        nextStep()
        tweets().forEach { it.validate() }
        filteredCount()
        readBackTo()
        searchContext().ifPresent { it.validate() }
        searchedQuery()
        hiddenTimeline()
        endReason().ifPresent { it.validate() }
        windowComplete()
        skipped().ifPresent { it.forEach { it.validate() } }
        topicFilter().ifPresent { it.validate() }
        imageFilter().ifPresent { it.validate() }
        failedIds()
        unprocessedIds()
        complete()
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
        (if (hasNextPage.asKnown().isPresent) 1 else 0) +
            (if (nextCursor.asKnown().isPresent) 1 else 0) +
            (if (nextStep.asKnown().isPresent) 1 else 0) +
            (tweets.asKnown().getOrNull()?.sumOf { it.validity() } ?: 0) +
            (if (filteredCount.asKnown().isPresent) 1 else 0) +
            (if (readBackTo.asKnown().isPresent) 1 else 0) +
            (searchContext.asKnown().getOrNull()?.validity() ?: 0) +
            (if (searchedQuery.asKnown().isPresent) 1 else 0) +
            (if (hiddenTimeline.asKnown().isPresent) 1 else 0) +
            (endReason.asKnown().getOrNull()?.validity() ?: 0) +
            (if (windowComplete.asKnown().isPresent) 1 else 0) +
            (skipped.asKnown().getOrNull()?.sumOf { it.validity() } ?: 0) +
            (topicFilter.asKnown().getOrNull()?.validity() ?: 0) +
            (imageFilter.asKnown().getOrNull()?.validity() ?: 0) +
            (failedIds.asKnown().getOrNull()?.size ?: 0) +
            (unprocessedIds.asKnown().getOrNull()?.size ?: 0) +
            (if (complete.asKnown().isPresent) 1 else 0)

    /**
     * What X shows beside a search's posts that is the same for every reader. Present on a search
     * for a cashtag X has a card for, such as $BTC.
     */
    class SearchContext
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    private constructor(
        private val smartTag: JsonField<SmartTag>,
        private val additionalProperties: MutableMap<String, JsonValue>,
    ) {

        @JsonCreator
        private constructor(
            @JsonProperty("smartTag")
            @ExcludeMissing
            smartTag: JsonField<SmartTag> = JsonMissing.of()
        ) : this(smartTag, mutableMapOf())

        /**
         * X's card for the cashtag the search names.
         *
         * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type or
         *   is unexpectedly missing or null.
         */
        fun smartTag(): SmartTag = smartTag.getRequired("smartTag")

        /**
         * Returns the raw JSON value of [smartTag].
         *
         * Unlike [smartTag], this method doesn't throw if the JSON field has an unexpected type.
         */
        @JsonProperty("smartTag") @ExcludeMissing fun _smartTag(): JsonField<SmartTag> = smartTag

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
             * Returns a mutable builder for constructing an instance of [SearchContext].
             *
             * The following fields are required:
             * ```java
             * .smartTag()
             * ```
             */
            @JvmStatic fun builder() = Builder()
        }

        /** A builder for [SearchContext]. */
        class Builder internal constructor() {

            private var smartTag: JsonField<SmartTag>? = null
            private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

            @JvmSynthetic
            internal fun from(searchContext: SearchContext) = apply {
                smartTag = searchContext.smartTag
                additionalProperties = searchContext.additionalProperties.toMutableMap()
            }

            /** X's card for the cashtag the search names. */
            fun smartTag(smartTag: SmartTag) = smartTag(JsonField.of(smartTag))

            /** Sets [Builder.smartTag] to an arbitrary JSON value. */
            fun smartTag(smartTag: JsonField<SmartTag>) = apply { this.smartTag = smartTag }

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
             * Returns an immutable instance of [SearchContext].
             *
             * Further updates to this [Builder] will not mutate the returned instance.
             *
             * The following fields are required:
             * ```java
             * .smartTag()
             * ```
             *
             * @throws IllegalStateException if any required field is unset.
             */
            fun build(): SearchContext =
                SearchContext(
                    checkRequired("smartTag", smartTag),
                    additionalProperties.toMutableMap(),
                )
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
        fun validate(): SearchContext = apply {
            if (validated) {
                return@apply
            }

            smartTag().validate()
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
        internal fun validity(): Int = (smartTag.asKnown().getOrNull()?.validity() ?: 0)

        /** X's card for the cashtag the search names. */
        class SmartTag
        @JsonCreator(mode = JsonCreator.Mode.DISABLED)
        private constructor(
            private val id: JsonField<String>,
            private val active: JsonField<Boolean>,
            private val supportsOhlc: JsonField<Boolean>,
            private val additionalProperties: MutableMap<String, JsonValue>,
        ) {

            @JsonCreator
            private constructor(
                @JsonProperty("id") @ExcludeMissing id: JsonField<String> = JsonMissing.of(),
                @JsonProperty("active")
                @ExcludeMissing
                active: JsonField<Boolean> = JsonMissing.of(),
                @JsonProperty("supportsOhlc")
                @ExcludeMissing
                supportsOhlc: JsonField<Boolean> = JsonMissing.of(),
            ) : this(id, active, supportsOhlc, mutableMapOf())

            /**
             * The ticker X matched.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type
             *   or is unexpectedly missing or null.
             */
            fun id(): String = id.getRequired("id")

            /**
             * Whether X lists the ticker as active.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun active(): Optional<Boolean> = active.getOptional("active")

            /**
             * Whether X charts the ticker with open, high, low & close prices.
             *
             * @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type.
             */
            fun supportsOhlc(): Optional<Boolean> = supportsOhlc.getOptional("supportsOhlc")

            /**
             * Returns the raw JSON value of [id].
             *
             * Unlike [id], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("id") @ExcludeMissing fun _id(): JsonField<String> = id

            /**
             * Returns the raw JSON value of [active].
             *
             * Unlike [active], this method doesn't throw if the JSON field has an unexpected type.
             */
            @JsonProperty("active") @ExcludeMissing fun _active(): JsonField<Boolean> = active

            /**
             * Returns the raw JSON value of [supportsOhlc].
             *
             * Unlike [supportsOhlc], this method doesn't throw if the JSON field has an unexpected
             * type.
             */
            @JsonProperty("supportsOhlc")
            @ExcludeMissing
            fun _supportsOhlc(): JsonField<Boolean> = supportsOhlc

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
                 * Returns a mutable builder for constructing an instance of [SmartTag].
                 *
                 * The following fields are required:
                 * ```java
                 * .id()
                 * ```
                 */
                @JvmStatic fun builder() = Builder()
            }

            /** A builder for [SmartTag]. */
            class Builder internal constructor() {

                private var id: JsonField<String>? = null
                private var active: JsonField<Boolean> = JsonMissing.of()
                private var supportsOhlc: JsonField<Boolean> = JsonMissing.of()
                private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

                @JvmSynthetic
                internal fun from(smartTag: SmartTag) = apply {
                    id = smartTag.id
                    active = smartTag.active
                    supportsOhlc = smartTag.supportsOhlc
                    additionalProperties = smartTag.additionalProperties.toMutableMap()
                }

                /** The ticker X matched. */
                fun id(id: String) = id(JsonField.of(id))

                /** Sets [Builder.id] to an arbitrary JSON value. */
                fun id(id: JsonField<String>) = apply { this.id = id }

                /** Whether X lists the ticker as active. */
                fun active(active: Boolean) = active(JsonField.of(active))

                /** Sets [Builder.active] to an arbitrary JSON value. */
                fun active(active: JsonField<Boolean>) = apply { this.active = active }

                /** Whether X charts the ticker with open, high, low & close prices. */
                fun supportsOhlc(supportsOhlc: Boolean) = supportsOhlc(JsonField.of(supportsOhlc))

                /** Sets [Builder.supportsOhlc] to an arbitrary JSON value. */
                fun supportsOhlc(supportsOhlc: JsonField<Boolean>) = apply {
                    this.supportsOhlc = supportsOhlc
                }

                fun additionalProperties(additionalProperties: Map<String, JsonValue>) = apply {
                    this.additionalProperties.clear()
                    putAllAdditionalProperties(additionalProperties)
                }

                fun putAdditionalProperty(key: String, value: JsonValue) = apply {
                    additionalProperties.put(key, value)
                }

                fun putAllAdditionalProperties(additionalProperties: Map<String, JsonValue>) =
                    apply {
                        this.additionalProperties.putAll(additionalProperties)
                    }

                fun removeAdditionalProperty(key: String) = apply {
                    additionalProperties.remove(key)
                }

                fun removeAllAdditionalProperties(keys: Set<String>) = apply {
                    keys.forEach(::removeAdditionalProperty)
                }

                /**
                 * Returns an immutable instance of [SmartTag].
                 *
                 * Further updates to this [Builder] will not mutate the returned instance.
                 *
                 * The following fields are required:
                 * ```java
                 * .id()
                 * ```
                 *
                 * @throws IllegalStateException if any required field is unset.
                 */
                fun build(): SmartTag =
                    SmartTag(
                        checkRequired("id", id),
                        active,
                        supportsOhlc,
                        additionalProperties.toMutableMap(),
                    )
            }

            private var validated: Boolean = false

            /**
             * Validates that the types of all values in this object match their expected types
             * recursively.
             *
             * This method is _not_ forwards compatible with new types from the API for existing
             * fields.
             *
             * @throws XTwitterScraperInvalidDataException if any value type in this object doesn't
             *   match its expected type.
             */
            fun validate(): SmartTag = apply {
                if (validated) {
                    return@apply
                }

                id()
                active()
                supportsOhlc()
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
                (if (id.asKnown().isPresent) 1 else 0) +
                    (if (active.asKnown().isPresent) 1 else 0) +
                    (if (supportsOhlc.asKnown().isPresent) 1 else 0)

            override fun equals(other: Any?): Boolean {
                if (this === other) {
                    return true
                }

                return other is SmartTag &&
                    id == other.id &&
                    active == other.active &&
                    supportsOhlc == other.supportsOhlc &&
                    additionalProperties == other.additionalProperties
            }

            private val hashCode: Int by lazy {
                Objects.hash(id, active, supportsOhlc, additionalProperties)
            }

            override fun hashCode(): Int = hashCode

            override fun toString() =
                "SmartTag{id=$id, active=$active, supportsOhlc=$supportsOhlc, additionalProperties=$additionalProperties}"
        }

        override fun equals(other: Any?): Boolean {
            if (this === other) {
                return true
            }

            return other is SearchContext &&
                smartTag == other.smartTag &&
                additionalProperties == other.additionalProperties
        }

        private val hashCode: Int by lazy { Objects.hash(smartTag, additionalProperties) }

        override fun hashCode(): Int = hashCode

        override fun toString() =
            "SearchContext{smartTag=$smartTag, additionalProperties=$additionalProperties}"
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) {
            return true
        }

        return other is PaginatedTweets &&
            hasNextPage == other.hasNextPage &&
            nextCursor == other.nextCursor &&
            nextStep == other.nextStep &&
            tweets == other.tweets &&
            filteredCount == other.filteredCount &&
            readBackTo == other.readBackTo &&
            searchContext == other.searchContext &&
            searchedQuery == other.searchedQuery &&
            hiddenTimeline == other.hiddenTimeline &&
            endReason == other.endReason &&
            windowComplete == other.windowComplete &&
            skipped == other.skipped &&
            topicFilter == other.topicFilter &&
            imageFilter == other.imageFilter &&
            failedIds == other.failedIds &&
            unprocessedIds == other.unprocessedIds &&
            complete == other.complete &&
            additionalProperties == other.additionalProperties
    }

    private val hashCode: Int by lazy {
        Objects.hash(
            hasNextPage,
            nextCursor,
            nextStep,
            tweets,
            filteredCount,
            readBackTo,
            searchContext,
            searchedQuery,
            hiddenTimeline,
            endReason,
            windowComplete,
            skipped,
            topicFilter,
            imageFilter,
            failedIds,
            unprocessedIds,
            complete,
            additionalProperties,
        )
    }

    override fun hashCode(): Int = hashCode

    override fun toString() =
        "PaginatedTweets{hasNextPage=$hasNextPage, nextCursor=$nextCursor, nextStep=$nextStep, tweets=$tweets, filteredCount=$filteredCount, readBackTo=$readBackTo, searchContext=$searchContext, searchedQuery=$searchedQuery, hiddenTimeline=$hiddenTimeline, endReason=$endReason, windowComplete=$windowComplete, skipped=$skipped, topicFilter=$topicFilter, imageFilter=$imageFilter, failedIds=$failedIds, unprocessedIds=$unprocessedIds, complete=$complete, additionalProperties=$additionalProperties}"

    class Skipped
    @JsonCreator(mode = JsonCreator.Mode.DISABLED)
    private constructor(
        private val entry: JsonField<String>,
        private val reason: JsonField<String>,
        private val additionalProperties: MutableMap<String, JsonValue>,
    ) {
        @JsonCreator
        private constructor(
            @JsonProperty("entry") @ExcludeMissing entry: JsonField<String> = JsonMissing.of(),
            @JsonProperty("reason") @ExcludeMissing reason: JsonField<String> = JsonMissing.of(),
        ) : this(
            entry,
            reason,
            mutableMapOf(),
        )

        /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
        fun entry(): Optional<String> = entry.getOptional("entry")

        /** @throws XTwitterScraperInvalidDataException if the JSON field has an unexpected type. */
        fun reason(): Optional<String> = reason.getOptional("reason")

        /**
         * Returns the raw JSON value of [entry].
         *
         * Unlike [entry], this method doesn't throw if the JSON field has an unexpected type.
         */
        @JsonProperty("entry") @ExcludeMissing fun _entry(): JsonField<String> = entry

        /**
         * Returns the raw JSON value of [reason].
         *
         * Unlike [reason], this method doesn't throw if the JSON field has an unexpected type.
         */
        @JsonProperty("reason") @ExcludeMissing fun _reason(): JsonField<String> = reason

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
            /** Returns a mutable builder for constructing an instance of [Skipped]. */
            @JvmStatic fun builder() = Builder()
        }

        /** A builder for [Skipped]. */
        class Builder internal constructor() {
            private var entry: JsonField<String>? = null
            private var reason: JsonField<String>? = null
            private var additionalProperties: MutableMap<String, JsonValue> = mutableMapOf()

            @JvmSynthetic
            internal fun from(skipped: Skipped) = apply {
                entry = skipped.entry
                reason = skipped.reason
                additionalProperties = skipped.additionalProperties.toMutableMap()
            }

            fun entry(entry: String) = entry(JsonField.of(entry))

            /** Sets [Builder.entry] to an arbitrary JSON value. */
            fun entry(entry: JsonField<String>) = apply { this.entry = entry }

            fun reason(reason: String) = reason(JsonField.of(reason))

            /** Sets [Builder.reason] to an arbitrary JSON value. */
            fun reason(reason: JsonField<String>) = apply { this.reason = reason }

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
             * Returns an immutable instance of [Skipped].
             *
             * Further updates to this [Builder] will not mutate the returned instance.
             */
            fun build(): Skipped =
                Skipped(
                    checkRequired("entry", entry),
                    checkRequired("reason", reason),
                    additionalProperties.toMutableMap(),
                )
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
        fun validate(): Skipped = apply {
            if (validated) {
                return@apply
            }
            entry.getRequired("entry")
            reason.getRequired("reason")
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
            (if (entry.asKnown().isPresent) 1 else 0) + (if (reason.asKnown().isPresent) 1 else 0)

        override fun equals(other: Any?): Boolean {
            if (this === other) {
                return true
            }
            return other is Skipped &&
                entry == other.entry &&
                reason == other.reason &&
                additionalProperties == other.additionalProperties
        }

        private val hashCode: Int by lazy { Objects.hash(entry, reason, additionalProperties) }

        override fun hashCode(): Int = hashCode

        override fun toString() =
            "Skipped{entry=$entry, reason=$reason, additionalProperties=$additionalProperties}"
    }
}
