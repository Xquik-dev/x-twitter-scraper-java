// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.core.http

import java.util.Collections
import java.util.Optional

/** Single page of items returned by a cursor-paginated Xquik endpoint. */
class CursorPage<T>(
    items: List<T>,
    private val hasNextPage: Boolean,
    private val nextCursor: String?,
) {

    private val items: List<T> = Collections.unmodifiableList(ArrayList(items))

    /** Items returned on this page. */
    fun items(): List<T> = items

    /** Whether more pages are available after this page. */
    fun hasNextPage(): Boolean = hasNextPage

    /** Opaque cursor token for fetching the next page when available. */
    fun nextCursor(): Optional<String> = Optional.ofNullable(nextCursor)
}
