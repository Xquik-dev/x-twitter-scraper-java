// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core.http

import com.x_twitter_scraper.api.models.PaginatedTweets
import com.x_twitter_scraper.api.models.SearchTweet
import com.x_twitter_scraper.api.models.UserProfile
import com.x_twitter_scraper.api.models.events.Event
import com.x_twitter_scraper.api.models.events.EventListResponse
import com.x_twitter_scraper.api.models.x.tweets.TweetGetRepliesResponse
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchResponse
import com.x_twitter_scraper.api.models.x.users.UserRetrieveFollowersResponse
import com.x_twitter_scraper.api.models.x.users.UserRetrieveFollowingResponse
import java.util.Collections
import java.util.Spliterator
import java.util.Spliterators
import java.util.concurrent.CompletableFuture
import java.util.function.Consumer
import java.util.stream.Stream
import java.util.stream.StreamSupport

/** Lazy synchronous auto-paginator over cursor-paginated Xquik responses. */
class CursorAutoPager<T>(
    private val fetchFirst: () -> CursorPage<T>,
    private val fetchNext: (String) -> CursorPage<T>,
) : Iterable<T> {

    /** Returns an iterator that yields every item across pages until exhaustion. */
    override fun iterator(): Iterator<T> = ItemIterator(fetchFirst, fetchNext)

    /** Returns a lazy [Stream] over all items across pages. */
    fun stream(): Stream<T> =
        StreamSupport.stream(
            Spliterators.spliteratorUnknownSize(iterator(), Spliterator.ORDERED),
            false,
        )

    /** Collects every item across all pages into an unmodifiable list. */
    fun toList(): List<T> {
        val result = ArrayList<T>()
        for (item in this) {
            result.add(item)
        }
        return Collections.unmodifiableList(result)
    }

    /** Returns a lazy [Iterable] over raw [CursorPage] responses. */
    fun pages(): Iterable<CursorPage<T>> = Iterable { PageIterator(fetchFirst, fetchNext) }

    private class PageIterator<T>(
        private val fetchFirst: () -> CursorPage<T>,
        private val fetchNext: (String) -> CursorPage<T>,
    ) : Iterator<CursorPage<T>> {

        private var started: Boolean = false
        private var nextCursor: String? = null
        private val seenCursors: MutableSet<String> = HashSet()

        override fun hasNext(): Boolean = !started || nextCursor != null

        override fun next(): CursorPage<T> {
            val page =
                if (!started) {
                    started = true
                    fetchFirst()
                } else {
                    val cursor = nextCursor ?: throw NoSuchElementException()
                    fetchNext(cursor)
                }
            val candidate = page.nextCursor().orElse(null)
            nextCursor =
                if (page.hasNextPage() && !candidate.isNullOrBlank() && seenCursors.add(candidate))
                    candidate
                else null
            return page
        }
    }

    private class ItemIterator<T>(
        fetchFirst: () -> CursorPage<T>,
        fetchNext: (String) -> CursorPage<T>,
    ) : Iterator<T> {

        private val pageIterator = PageIterator(fetchFirst, fetchNext)
        private var currentItems: Iterator<T> = Collections.emptyIterator()

        override fun hasNext(): Boolean {
            while (!currentItems.hasNext() && pageIterator.hasNext()) {
                currentItems = pageIterator.next().items().iterator()
            }
            return currentItems.hasNext()
        }

        override fun next(): T {
            if (!hasNext()) {
                throw NoSuchElementException()
            }
            return currentItems.next()
        }
    }
}

/** Asynchronous auto-paginator over cursor-paginated Xquik responses. */
class AsyncCursorAutoPager<T>(
    private val fetchFirst: () -> CompletableFuture<CursorPage<T>>,
    private val fetchNext: (String) -> CompletableFuture<CursorPage<T>>,
) {

    /** Walks all pages asynchronously and invokes [action] for each item in order. */
    fun forEach(action: Consumer<T>): CompletableFuture<Void> {
        val seenCursors = HashSet<String>()

        fun consume(pageFuture: CompletableFuture<CursorPage<T>>): CompletableFuture<Void> =
            pageFuture.thenCompose { page ->
                page.items().forEach(action::accept)
                val candidate = page.nextCursor().orElse(null)
                if (
                    page.hasNextPage() && !candidate.isNullOrBlank() && seenCursors.add(candidate)
                ) {
                    consume(fetchNext(candidate))
                } else {
                    CompletableFuture.completedFuture(null)
                }
            }

        return consume(fetchFirst())
    }

    /** Collects all items across all pages asynchronously into an unmodifiable list. */
    fun collectAll(): CompletableFuture<List<T>> {
        val items = ArrayList<T>()
        return forEach { items.add(it) }.thenApply { Collections.unmodifiableList(items) }
    }
}

internal fun PaginatedTweets.toCursorPage(): CursorPage<SearchTweet> =
    CursorPage(tweets(), hasNextPage(), _nextCursor().asString().orElse(null))

internal fun TweetSearchResponse.toCursorPage(): CursorPage<SearchTweet> =
    paginatedTweets()
        .map { it.toCursorPage() }
        .orElseGet {
            coverage()
                .map {
                    CursorPage(
                        it.tweets(),
                        it.hasNextPage(),
                        it._nextCursor().asString().orElse(null),
                    )
                }
                .orElseGet { CursorPage(emptyList(), false, null) }
        }

internal fun TweetGetRepliesResponse.toCursorPage(): CursorPage<SearchTweet> =
    CursorPage(tweets(), hasNextPage(), _nextCursor().asString().orElse(null))

internal fun UserRetrieveFollowersResponse.toCursorPage(): CursorPage<UserProfile> =
    paginatedUsers()
        .map { CursorPage(it.users(), it.hasNextPage(), it._nextCursor().asString().orElse(null)) }
        .orElseGet {
            listCoverage()
                .map {
                    CursorPage(
                        it.users(),
                        it.hasNextPage(),
                        it._nextCursor().asString().orElse(null),
                    )
                }
                .orElseGet { CursorPage(emptyList(), false, null) }
        }

internal fun UserRetrieveFollowingResponse.toCursorPage(): CursorPage<UserProfile> =
    paginatedUsers()
        .map { CursorPage(it.users(), it.hasNextPage(), it._nextCursor().asString().orElse(null)) }
        .orElseGet {
            listCoverage()
                .map {
                    CursorPage(
                        it.users(),
                        it.hasNextPage(),
                        it._nextCursor().asString().orElse(null),
                    )
                }
                .orElseGet { CursorPage(emptyList(), false, null) }
        }

internal fun EventListResponse.toCursorPage(): CursorPage<Event> =
    CursorPage(events(), hasMore(), _nextCursor().asString().orElse(null))
