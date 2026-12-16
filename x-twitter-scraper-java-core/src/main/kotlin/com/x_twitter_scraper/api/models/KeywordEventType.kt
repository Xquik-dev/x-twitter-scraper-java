// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models

import com.fasterxml.jackson.annotation.JsonCreator
import com.x_twitter_scraper.api.core.JsonField
import com.x_twitter_scraper.api.errors.XTwitterScraperInvalidDataException

class KeywordEventType @JsonCreator private constructor(value: JsonField<String>) :
    EventType(value) {
    companion object {
        @JvmField val TWEET_NEW = KeywordEventType(EventType.TWEET_NEW._value())
        @JvmField val TWEET_QUOTE = KeywordEventType(EventType.TWEET_QUOTE._value())
        @JvmField val TWEET_REPLY = KeywordEventType(EventType.TWEET_REPLY._value())
        @JvmField val TWEET_RETWEET = KeywordEventType(EventType.TWEET_RETWEET._value())
        @JvmField val TWEET_MEDIA = KeywordEventType(EventType.TWEET_MEDIA._value())
        @JvmField val TWEET_LINK = KeywordEventType(EventType.TWEET_LINK._value())
        @JvmField val TWEET_POLL = KeywordEventType(EventType.TWEET_POLL._value())
        @JvmField val TWEET_MENTION = KeywordEventType(EventType.TWEET_MENTION._value())
        @JvmField val TWEET_HASHTAG = KeywordEventType(EventType.TWEET_HASHTAG._value())
        @JvmField val TWEET_LONGFORM = KeywordEventType(EventType.TWEET_LONGFORM._value())

        private val supported =
            setOf(
                TWEET_NEW,
                TWEET_QUOTE,
                TWEET_REPLY,
                TWEET_RETWEET,
                TWEET_MEDIA,
                TWEET_LINK,
                TWEET_POLL,
                TWEET_MENTION,
                TWEET_HASHTAG,
                TWEET_LONGFORM,
            )

        @JvmStatic fun of(value: String) = KeywordEventType(JsonField.of(value))

        internal fun from(event: EventType): KeywordEventType =
            if (event is KeywordEventType) event else KeywordEventType(event._value())

        internal fun forRequest(event: EventType): KeywordEventType =
            from(event).also { it.validate() }
    }

    @JvmSynthetic internal override fun validity(): Int = if (this in supported) 1 else 0

    override fun asString(): String = super.asString()

    override fun value(): Value = if (this in supported) super.value() else Value._UNKNOWN

    override fun known(): Known {
        if (this !in supported)
            throw XTwitterScraperInvalidDataException("Unknown keyword event $this")
        return super.known()
    }
}
