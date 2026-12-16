// SPDX-FileCopyrightText: 2026 Xquik contributors
//
// SPDX-License-Identifier: Apache-2.0

package com.x_twitter_scraper.api.models.x.tweets

import com.x_twitter_scraper.api.core.http.QueryParams
import java.util.Optional
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test

internal class TweetListTopParamsTest {

    @Test
    fun create() {
        TweetListTopParams.builder()
            .country("US")
            .cursor("cursor")
            .fields("id,text,author.username")
            .language("en")
            .metric(TweetListTopParams.Metric.LIKES)
            .omit("entities,media")
            .pageSize(1L)
            .window(TweetListTopParams.Window.DAY)
            .build()
    }

    @Test
    fun pageBudgetIsAnOptionalHeader() {
        val header = "X-Xquik-Page-Budget-Ms"
        val params = TweetListTopParams.builder().pageBudgetMs(9000L).build()
        val copy = params.toBuilder().build()

        assertThat(copy.pageBudgetMs()).contains(9000L)
        assertThat(copy._headers().values(header)).containsExactly("9000")
        assertThat(copy._queryParams().keys()).isEmpty()
        assertThat(copy.toBuilder().pageBudgetMs(0L).build()._headers().values(header))
            .containsExactly("0")
        assertThat(copy.toBuilder().pageBudgetMs(Optional.empty()).build()._headers().isEmpty())
            .isTrue()
        assertThat(TweetListTopParams.none()._headers().isEmpty()).isTrue()
    }

    @Test
    fun explicitHeadersOverrideTheBudgetOnce() {
        val params =
            TweetListTopParams.builder()
                .pageBudgetMs(9000L)
                .putAdditionalHeader("x-xquik-page-budget-ms", "5000")
                .putAdditionalHeader("Accept", "application/json")
                .build()

        assertThat(params._headers().values("X-Xquik-Page-Budget-Ms")).containsExactly("5000")
        assertThat(params._headers().values("Accept")).containsExactly("application/json")
    }

    @Test
    fun queryParams() {
        val params =
            TweetListTopParams.builder()
                .country("US")
                .cursor("cursor")
                .fields("id,text,author.username")
                .language("en")
                .metric(TweetListTopParams.Metric.LIKES)
                .omit("entities,media")
                .pageSize(1L)
                .window(TweetListTopParams.Window.DAY)
                .build()

        val queryParams = params._queryParams()

        assertThat(queryParams)
            .isEqualTo(
                QueryParams.builder()
                    .put("country", "US")
                    .put("cursor", "cursor")
                    .put("fields", "id,text,author.username")
                    .put("language", "en")
                    .put("metric", "likes")
                    .put("omit", "entities,media")
                    .put("pageSize", "1")
                    .put("window", "day")
                    .build()
            )
    }

    @Test
    fun queryParamsWithoutOptionalFields() {
        val params = TweetListTopParams.builder().build()

        val queryParams = params._queryParams()

        assertThat(queryParams).isEqualTo(QueryParams.builder().build())
    }
}
