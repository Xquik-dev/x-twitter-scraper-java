// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core.http

import com.x_twitter_scraper.api.core.closeWhenPhantomReachable
import com.x_twitter_scraper.api.core.reachabilityFence
import java.util.Spliterator
import java.util.Spliterators
import java.util.function.Supplier
import java.util.stream.Stream
import java.util.stream.StreamSupport

internal class PhantomReachableClosingStreamResponse<T>(
    private val streamResponse: StreamResponse<T>
) : StreamResponse<T> {

    private val reachabilityTracker = Any()

    init {
        closeWhenPhantomReachable(reachabilityTracker, streamResponse)
    }

    override fun stream(): Stream<T> {
        val stream = streamResponse.stream()
        val tracker = reachabilityTracker
        val spliterator = Supplier { trackedSpliterator(stream.iterator(), tracker) }
        return StreamSupport.stream(spliterator, Spliterator.ORDERED, false).onClose(stream::close)
    }

    override fun close() = streamResponse.close()
}

private fun <T> trackedSpliterator(iterator: Iterator<T>, tracker: Any): Spliterator<T> =
    Spliterators.spliteratorUnknownSize(TrackedIterator(iterator, tracker), Spliterator.ORDERED)

private class TrackedIterator<T>(
    private val iterator: Iterator<T>,
    private val reachabilityTracker: Any,
) : Iterator<T> {

    override fun hasNext(): Boolean {
        val hasNext = iterator.hasNext()
        reachabilityFence(reachabilityTracker)
        return hasNext
    }

    override fun next(): T {
        val next = iterator.next()
        reachabilityFence(reachabilityTracker)
        return next
    }
}
