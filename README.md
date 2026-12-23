# X (Twitter) API Java SDK, X API & Twitter Scraper by Xquik

[![Framer builds a tweet ticker with Xquik](https://img.youtube.com/vi/4UOSpoOoC3Y/maxresdefault.jpg)](https://youtu.be/4UOSpoOoC3Y?t=367)

[Watch Framer build a tweet ticker with Xquik, from 6:07](https://youtu.be/4UOSpoOoC3Y?t=367).
This Twitter API Java SDK calls the Xquik X (Twitter) REST API.
It is a typed Java client for the Xquik X (Twitter) data API.

Use this X API & X (Twitter) API alternative for Twitter search.
Scrape tweets and posts, monitor X (Twitter) account activity & export Twitter followers.
Search tweets & receive X webhooks with typed Java models.
Each call runs synchronously or returns a `CompletableFuture`.

Xquik is the cheapest X (Twitter) API and Twitter scraper service per unique, delivered, filter-matching result.
Pay-as-you-go (PAYG) top-ups cost USD 0.00015 per result (USD 0.15 per 1,000), and Business plans drop that rate to USD 0.000119 per result (USD 0.119 per 1,000).
Empty searches, failed calls, retries, duplicates, and filtered-out rows cost 0 credits.
Xquik offers no free tier on xquik.com or on marketplaces such as Apify Store and RapidAPI.
Public reads and search run on Xquik's own infrastructure with no X (Twitter) developer account, no cookies, and no connected X account.
Connected X accounts serve only posting and write actions.

Xquik is the world's fastest and cheapest X (Twitter) scraper service with the most complete X (Twitter) data.
Most other Apify Actors charge before filtering or deduplication.
Xquik charges only for delivered, unique, filter-matching results and never pads rows.
Xquik is independent and not affiliated with X Corp.

<!-- trust:win:start -->

The Xquik REST API read 45 tweets per second on 2026-10-15. That cost $0.15 per 1,000. The fastest of 4 rival Actors read 12.5 per second. The cheapest cost $0.173 per 1,000. [Compare each run](https://xquik.com/en/benchmarks#benchmark-x-tweet-scraper). Most rival Actors charge before they filter or drop repeats. Xquik charges only for delivered, unique, filter-matching results.

<!-- trust:win:end -->

## Install the X (Twitter) API Java SDK

Add the Gradle dependency from [Maven Central](https://central.sonatype.com/artifact/com.xquik.api/x-twitter-scraper-java).

```kotlin
implementation("com.xquik.api:x-twitter-scraper-java:0.11.0")
```

Or add the Maven dependency.

```xml
<dependency>
  <groupId>com.xquik.api</groupId>
  <artifactId>x-twitter-scraper-java</artifactId>
  <version>0.11.0</version>
</dependency>
```

### Pin `jackson-bom` 2.22.3

Version 0.11.0 depends on Jackson 2.22.3, which fixes the [7 earlier Jackson 2.22.1 advisories](https://osv.dev/list?ecosystem=Maven&q=com.fasterxml.jackson.core).
Import the BOM if another dependency brings an older Jackson module so every module stays on 2.22.3. Your code stays the same.

```kotlin
implementation(platform("com.fasterxml.jackson:jackson-bom:2.22.3"))
```

With Maven, import the same BOM in `dependencyManagement`.

```xml
<dependencyManagement>
  <dependencies>
    <dependency>
      <groupId>com.fasterxml.jackson</groupId>
      <artifactId>jackson-bom</artifactId>
      <version>2.22.3</version>
      <type>pom</type>
      <scope>import</scope>
    </dependency>
  </dependencies>
</dependencyManagement>
```

## Scrape tweets with the X (Twitter) API Java client

Sign up at [dashboard.xquik.com/en/signup](https://dashboard.xquik.com/en/signup).
Create an Xquik X (Twitter) API key at [dashboard.xquik.com](https://dashboard.xquik.com/en/api-keys).
Set `X_TWITTER_SCRAPER_API_KEY`, then run this Java X (Twitter) API example.

```java
import com.x_twitter_scraper.api.client.XTwitterScraperClient;
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchParams;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchResponse;

XTwitterScraperClient client = XTwitterScraperOkHttpClient.fromEnv();

TweetSearchParams params = TweetSearchParams.builder()
    .q("from:elonmusk")
    .limit(10L)
    .build();

TweetSearchResponse result = client.x().tweets().search(params);
System.out.println(result);

client.close();
```

Next, read the [Java SDK guide](https://docs.xquik.com/sdks/java), [Javadocs](https://javadoc.io/doc/com.xquik.api/x-twitter-scraper-java-core/0.11.0), [REST API reference](https://docs.xquik.com/api-reference/overview) or [MCP guide](https://docs.xquik.com/mcp/overview).

## Migrate from TwitterAPI.io in Java

TwitterAPI.io permanently discontinued its API on 2026-12-19 and now returns HTTP `410` (`service_discontinued`).
Migrate TwitterAPI.io or Twitter4J Java workloads to this typed Java X (Twitter) API SDK with the same `x-api-key` authentication model and `next_cursor` pagination.
Xquik is the cheapest active TwitterAPI.io alternative at USD 0.00015 per unique, delivered, filter-matching result.
Empty searches, retries, failed calls, and filtered-out rows cost 0 credits.

`client.x().tweets().search()` accepts `limit`, while timeline, follower, following, and reply reads such as `client.x().users().retrieveTweets()`, `client.x().users().retrieveFollowers()`, `client.x().users().retrieveFollowing()`, and `client.x().tweets().getReplies()` accept `pageSize`.

| Discontinued TwitterAPI.io route | Xquik Java SDK call | REST route |
| --- | --- | --- |
| `GET /twitter/tweet/advanced_search` | `client.x().tweets().search(TweetSearchParams.builder().q(q).limit(20L).build())` | `GET /x/tweets/search` |
| `GET /twitter/tweets` | `client.x().tweets().retrieve(tweetId)` | `GET /x/tweets/{id}` |
| `GET /twitter/tweet/replies` | `client.x().tweets().getReplies(tweetId, TweetGetRepliesParams.builder().pageSize(20L).build())` | `GET /x/tweets/{id}/replies` |
| `GET /twitter/user/info` | `client.x().users().retrieve(username)` | `GET /x/users/{id}` |
| `GET /twitter/user/last_tweets` | `client.x().users().retrieveTweets(username, UserRetrieveTweetsParams.builder().pageSize(20L).build())` | `GET /x/users/{id}/tweets` |
| `GET /twitter/user/followers` | `client.x().users().retrieveFollowers(username, UserRetrieveFollowersParams.builder().pageSize(50L).build())` | `GET /x/users/{id}/followers` |
| `GET /twitter/user/followings` | `client.x().users().retrieveFollowing(username, UserRetrieveFollowingParams.builder().pageSize(50L).build())` | `GET /x/users/{id}/following` |
| `GET /twitter/trends` | `client.x().getTrends()` | `GET /x/trends` |
| `POST /twitter/create_tweet_v2` | `client.x().tweets().create(TweetCreateParams.builder().account(account).text(text).idempotencyKey(uuid).build())` | `POST /x/tweets` |

```java
import com.x_twitter_scraper.api.models.x.tweets.TweetCreateParams;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchParams;
import com.x_twitter_scraper.api.models.x.users.UserRetrieveFollowersParams;
import com.x_twitter_scraper.api.models.x.users.UserRetrieveTweetsParams;
import java.util.UUID;

// Search tweets using q and limit.
var searchPage = client.x().tweets().search(
    TweetSearchParams.builder()
        .q("from:NASA")
        .queryType(TweetSearchParams.QueryType.LATEST)
        .limit(20L)
        .build()
);

// Read timelines and followers using pageSize.
var timeline = client.x().users().retrieveTweets(
    "NASA",
    UserRetrieveTweetsParams.builder().pageSize(20L).build()
);
var followers = client.x().users().retrieveFollowers(
    "NASA",
    UserRetrieveFollowersParams.builder().pageSize(50L).build()
);

// Write actions require a connected X account and a unique UUID v4 Idempotency-Key.
client.x().tweets().create(
    TweetCreateParams.builder()
        .account("@your_connected_account")
        .text("Hello from Xquik.")
        .idempotencyKey(UUID.randomUUID().toString())
        .build()
);
System.out.println(searchPage);
System.out.println(timeline);
System.out.println(followers);
```

Read the [TwitterAPI.io migration guide](https://docs.xquik.com/alternatives/twitterapi-io) or the [official X API migration guide](https://docs.xquik.com/alternatives/x-api).

## Guest wallets, direct MPP & remote MCP

### Prepaid guest wallets

Prepaid [Guest Wallets](https://docs.xquik.com/guides/guest-wallets) fund USD 10 to USD 250 with no signup or Xquik account.
A guest wallet covers eligible public reads including `GET /x/tweets/search`, user timelines, followers, following, replies, threads, profiles, communities, lists, trends, articles, and AI analysis at USD 0.00015 per credit on top-ups.
Confirm the amount with the user before creating a checkout. A `401` or `402` response never starts a checkout.

Generate a cryptographically random UUID v4 `Idempotency-Key` with `uuidgen` before calling `POST /api/v1/guest-wallets`.

```sh
idempotency_key=$(uuidgen | tr '[:upper:]' '[:lower:]')
curl -fsS -X POST https://xquik.com/api/v1/guest-wallets \
  -H "Content-Type: application/json" \
  -H "Idempotency-Key: $idempotency_key" \
  -d '{"amount_minor": 1000, "currency": "usd"}'
```

Or create, poll, search, and top up through the Java SDK.
Store both the returned `apiKey()` and the creation `Idempotency-Key` in a secret manager, and share only `checkoutUrl()` with the user.

```java
import com.x_twitter_scraper.api.client.XTwitterScraperClient;
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient;
import com.x_twitter_scraper.api.models.guestwallets.GuestWalletCreateParams;
import com.x_twitter_scraper.api.models.guestwallets.GuestWalletTopupParams;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchParams;
import java.util.UUID;

String createIdempotencyKey = UUID.randomUUID().toString();
XTwitterScraperClient anonClient = XTwitterScraperOkHttpClient.builder().build();
var checkout = anonClient.guestWallets().create(
    GuestWalletCreateParams.builder()
        .amountMinor(1000L)
        .idempotencyKey(createIdempotencyKey)
        .build()
);
// Store checkout.apiKey() and createIdempotencyKey as secrets.
// Share only checkout.checkoutUrl() with the user.
System.out.println(checkout.checkoutUrl());

XTwitterScraperClient guestClient = XTwitterScraperOkHttpClient.builder()
    .apiKey(System.getenv("X_TWITTER_SCRAPER_GUEST_KEY"))
    .build();

var wallet = guestClient.guestWallets().retrieveStatus();
if (wallet.usable()) {
    var page = guestClient.x().tweets().search(
        TweetSearchParams.builder().q("from:NASA").limit(10L).build()
    );
    System.out.println(page);
}

// Top up an existing wallet with a new UUID v4 Idempotency-Key after user confirmation.
var topup = guestClient.guestWallets().topup(
    GuestWalletTopupParams.builder()
        .amountMinor(2500L)
        .idempotencyKey(UUID.randomUUID().toString())
        .build()
);
System.out.println(topup.checkoutUrl());
```

Direct REST requests also accept the guest key as `Authorization: Bearer <guest-key>`.
Keep guest keys and creation `Idempotency-Key` values out of source code, URLs, and logs.
No email recovery exists, and exact replay with the original `Idempotency-Key` is the only way to recover the initial key.

### Direct MPP HTTP 402 (21 fixed-price GET routes)

Direct [Machine Payments Protocol (MPP)](https://docs.xquik.com/mpp/machine-payments-protocol) calls pay per request over HTTP 402 with Tempo USDC (`charge` intent) and require no account or API key.
Direct MPP covers only the 21 fixed-price `GET` routes marked with `x-payment-info` in [`https://xquik.com/openapi.json`](https://xquik.com/openapi.json).

| Group | Direct MPP `GET` routes (21 total) | Price per call |
| --- | --- | --- |
| Tweets (3) | `/x/tweets/{id}`, `/x/tweets/{id}/translation`, `/x/tweets/{id}/embed` | USD 0.00015 |
| Articles (1) | `/x/articles/{tweetId}` | USD 0.00075 |
| Users, follows, and trends (4) | `/x/users/{id}`, `/x/followers/check`, `/x/trends`, `/trends` | USD 0.00015 |
| Communities, lists, broadcasts, and Spaces (6) | `/x/communities/{id}/info`, `/x/communities/{id}/analytics`, `/x/lists/{id}`, `/x/broadcasts/{id}`, `/x/spaces/{id}`, `/x/spaces/{id}/replay` | USD 0.00015 |
| Sports games (7) | `/x/sports/{league}/games`, `/x/sports/{league}/games/{id}`, `/x/sports/{league}/games/{id}/audience`, `/x/sports/{league}/games/{id}/box-score`, `/x/sports/{league}/games/{id}/plays`, `/x/sports/{league}/games/{id}/roster`, `/x/sports/{league}/games/{id}/player-props` | USD 0.00015 |

Direct MPP HTTP 402 never covers `GET /x/tweets/search`, user timelines (`GET /x/users/{id}/tweets`), replies, followers, writes, monitors, webhooks, or extractions.
Use a prepaid Guest Wallet or an Xquik API key for search and multi-page reads.
Follow the [MPP quickstart](https://docs.xquik.com/mpp/quickstart) for Tempo USDC setup.

### Remote MCP for AI agents

Use this Java REST SDK in application code, and connect AI agents to the remote X (Twitter) MCP server at `https://xquik.com/mcp` over Streamable HTTP.
Code Mode exposes 4 tools (`docs`, `search`, `execute`, and `whoami`) to keep agent context small.

For Claude Code, add this configuration to `.mcp.json`, then run `/mcp` inside Claude Code to authenticate with OAuth 2.1.

```json
{
  "mcpServers": {
    "xquik": {
      "type": "http",
      "url": "https://xquik.com/mcp"
    }
  }
}
```

For Codex CLI, export `XQUIK_API_KEY` and register the remote server.

```sh
export XQUIK_API_KEY="xq_your_api_key_here"
codex mcp add xquik --url https://xquik.com/mcp --bearer-token-env-var XQUIK_API_KEY
```

Follow the [MCP guide](https://docs.xquik.com/mcp/overview) for Cursor and Windsurf setup.
Use `https://xquik.com/mcp?app=claude` for Claude OAuth 2.1, `https://xquik.com/mcp?app=chatgpt` for ChatGPT OAuth 2.1, and `https://docs.xquik.com/mcp` for public docs search.
Browse the full index at [Xquik llms.txt](https://xquik.com/llms.txt) and [docs llms.txt](https://docs.xquik.com/llms.txt).
AI agents can file bugs or feature requests through MCP or `client.support().tickets().create()` (`POST /api/v1/support/tickets`).
See [Create a support ticket](#create-a-support-ticket).

<!-- trust:start -->

## Benchmarks & usage

[![X (Twitter) API package downloads](https://img.shields.io/endpoint?url=https%3A%2F%2Fxquik.com%2Fbadges%2Fdownloads.json)](https://xquik.com/en/benchmarks#downloads)
[![X (Twitter) API p99 server read time](https://img.shields.io/endpoint?url=https%3A%2F%2Fxquik.com%2Fbadges%2Frest-p99.json)](https://xquik.com/en/benchmarks#speed)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/13735/badge)](https://www.bestpractices.dev/projects/13735)

- 84,000+ downloads of Xquik's X (Twitter) API packages across 6 registries ([source](https://xquik.com/en/benchmarks#downloads)) <!-- trust:downloads 84739 -->
- 24.2 s p99 REST server read time over 7 days, failures included ([source](https://xquik.com/en/benchmarks#speed)) <!-- trust:rest-p99 24197 -->
- This repo meets the OpenSSF Best Practices passing criteria ([source](https://www.bestpractices.dev/projects/13735)) <!-- trust:openssf-x-twitter-scraper-java 1 -->

Checked on 2026-12-21. See each number with its date & source on [xquik.com/en/benchmarks](https://xquik.com/en/benchmarks) or as [JSON](https://xquik.com/trust.json).

<!-- trust:end -->

## Authenticate

Create an API key in the [Xquik dashboard](https://dashboard.xquik.com/en/api-keys). Then set it in your shell.
Read the [authentication guide](https://xquik.com/auth.md) for every option.

```bash
export X_TWITTER_SCRAPER_API_KEY="your-api-key"
```

OAuth users can set `X_TWITTER_SCRAPER_BEARER_TOKEN` instead.

Create 1 client and reuse it.

```java
import com.x_twitter_scraper.api.client.XTwitterScraperClient;
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient;

XTwitterScraperClient client = XTwitterScraperOkHttpClient.fromEnv();
```

Pass the API key to the builder when needed.

```java
XTwitterScraperClient client = XTwitterScraperOkHttpClient.builder()
    .apiKey("your-api-key")
    .build();
```

The client reads these settings.

| Setting | System property | Environment variable | Default |
| --- | --- | --- | --- |
| API key | `xtwitterscraper.apiKey` | `X_TWITTER_SCRAPER_API_KEY` | None |
| OAuth token | `xtwitterscraper.bearerToken` | `X_TWITTER_SCRAPER_BEARER_TOKEN` | None |
| Base URL | `xtwitterscraper.baseUrl` | `X_TWITTER_SCRAPER_BASE_URL` | `https://xquik.com/api/v1` |

System properties override environment variables.

## Java X (Twitter) API client or REST

This Maven Central tweet scraper calls the documented Xquik Twitter scraper API.
It is an independent X API alternative, not the official X API.
Use this Twitter API Java SDK for typed models, builders & automatic retries.
Manage media, webhooks & X automation with typed Java methods.
Run blocking calls or call `client.async()` for `CompletableFuture` pipelines.
Call the REST API directly when a Maven dependency does not fit.

## Common X API, Twitter search & Twitter scraper tasks

| Task | REST route | Java service |
| --- | --- | --- |
| Run an advanced Twitter search | `GET /x/tweets/search` | `client.x().tweets()` |
| Retrieve tweets, threads, replies, or quotes | `GET /x/tweets/{id}`, `GET /x/tweets/{id}/thread` | `client.x().tweets()` |
| Search X (Twitter) users | `GET /x/users/search` | `client.x().users()` |
| Scrape Twitter profile timelines | `GET /x/users/{id}/tweets` | `client.x().users()` |
| Scrape & export Twitter followers | `GET /x/users/{id}/followers` | `client.x().users()` |
| Export X (Twitter) following accounts | `GET /x/users/{id}/following` | `client.x().users()` |
| Collect verified followers | `GET /x/users/{id}/verified-followers` | `client.x().users()` |
| Collect mentions, replies, or media | `GET /x/users/{id}/mentions`, `GET /x/users/{id}/media` | `client.x().users()` |
| Read X Articles | `GET /x/articles/{tweetId}` | `client.x().getArticle()` |
| Extract list tweets, members, or followers | `GET /x/lists/{id}/tweets`, `GET /x/lists/{id}/members` | `client.x().lists()` |
| Search communities and collect their tweets | `GET /x/communities/search`, `GET /x/communities/{id}/tweets` | `client.x().communities()` |
| Discover X (Twitter) trends | `GET /x/trends` | `client.x().getTrends()` |
| Export Twitter data at scale | `POST /extractions` | `client.extractions()` |
| Run a Twitter monitor for keywords or accounts | `POST /monitors/keywords`, `POST /monitors` | `client.monitors()` |
| Receive signed Twitter webhook deliveries | `POST /webhooks` | `client.webhooks()` |
| Post, like, retweet, or follow (connected X account) | `POST /x/tweets`, `POST /x/users/{id}/follow` | `client.x().tweets()`, `client.x().users()` |
| Send direct messages or upload media (connected X account) | `POST /x/dm/{userId}`, `POST /x/media` | `client.x().dm()`, `client.x().media()` |
| Update a profile or manage connected X accounts | `PATCH /x/profile`, `GET /x/accounts` | `client.x().profile()`, `client.x().accounts()` |
| Run the compose workflow for X posts, including `generate`, `reply`, `quote`, `humanize`, `thread`, and `hooks` | `POST /compose` | `client.compose().create()` |

### Tasks added in 0.11.0

These typed Java methods are included in 0.11.0.

| Task | REST route | Java service |
| --- | --- | --- |
| Read tweet insights, translations, subtitles, or embed HTML | `GET /x/tweets/{id}/insights`, `GET /x/tweets/{id}/translation`, `GET /x/tweets/{id}/subtitles`, `GET /x/tweets/{id}/embed` | `client.x().tweets()` |
| List the top tweets on X | `GET /x/tweets/top` | `client.x().tweets()` |
| Export follower or following IDs without profiles | `GET /x/users/{id}/follower-ids`, `GET /x/users/{id}/following-ids` | `client.x().users()` |
| Read a user's lists, highlights, articles, or live status | `GET /x/users/{id}/lists`, `GET /x/users/{id}/highlights`, `GET /x/users/{id}/articles`, `GET /x/users/{id}/live` | `client.x().users()` |
| Read past trends or the places X offers trends for | `GET /x/trends/history`, `GET /x/trends/locations` | `client.x().getTrendsHistory()`, `client.x().getTrendLocations()` |
| Find popular or suggested communities | `GET /x/communities/popular`, `GET /x/communities/suggested` | `client.x().communities()` |
| Read community activity and growth | `GET /x/communities/{id}/analytics` | `client.x().communities().retrieveAnalytics()` |
| Track 1 post's replies, quotes, edits and hourly metrics | `POST /monitors/posts`, `GET /monitors/posts/{id}/metrics` | `client.monitors().posts()` |
| Stream monitor events as they happen | `GET /events/stream` | `client.events()` |
| Analyze the sentiment, viral score, or brand mentions of posts | `POST /x/analysis/sentiment`, `POST /x/analysis/brand` | `client.x().analysis()` |
| Search X (Twitter) job listings | `GET /x/jobs/search`, `GET /x/jobs/{id}` | `client.x().jobs()` |
| Read Spaces, replays, and live broadcasts | `GET /x/spaces/search`, `GET /x/spaces/{id}/replay`, `GET /x/broadcasts/{id}` | `client.x().spaces()`, `client.x().broadcasts()` |
| Read Community Notes contributors and their notes | `GET /x/community-notes/contributors/{alias}/notes` | `client.x().communityNotes()` |
| Read NFL & college football games, box scores, plays, rosters, props and posts | `GET /x/sports/{league}/games`, `GET /x/sports/{league}/games/{id}/plays` | `client.x().sports()` |
| Read the account's activity log and each activity's full record | `GET /activity`, `GET /activity/{id}` | `client.activity()` |
| Check 1 account for a search ban, a suggestion ban and reply deboosting | `GET /x/users/{id}/shadowban` | `client.x().users().retrieveShadowban()` |
| Grade an account's newest followers by what their public profiles look like | `GET /x/users/{id}/follower-audit` | `client.x().users().retrieveFollowerAudit()` |
| Replay matching webhook events from a time window within the last 30 days | `POST /webhooks/{id}/replay` | `client.webhooks().replay()` |

## Use async calls

Call `async()` to receive `CompletableFuture` results.

```java
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchParams;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchResponse;
import java.util.concurrent.CompletableFuture;

TweetSearchParams params = TweetSearchParams.builder()
    .q("from:NASA")
    .limit(10L)
    .build();

CompletableFuture<TweetSearchResponse> result =
    client.async().x().tweets().search(params);
System.out.println(result.join());
```

## Read monitor events

`client.events().list()` returns a page of your stored monitor events.

```java
import com.x_twitter_scraper.api.models.events.Event;
import com.x_twitter_scraper.api.models.events.EventListResponse;

EventListResponse page = client.events().list();
for (Event event : page.events()) {
    System.out.println(event.type());
}
```

## Stream monitor events

`client.events().stream()` sends your monitor events as they happen.
Close each stream when you finish.

```java
import com.x_twitter_scraper.api.core.http.StreamResponse;
import com.x_twitter_scraper.api.models.events.Event;

try (StreamResponse<Event> events = client.events().stream()) {
    events.stream().forEach(event -> System.out.println(event.type()));
}
```

The async client calls your handler on a background thread.

```java
client.async().events().stream()
    .subscribe(event -> System.out.println(event.type()))
    .onCompleteFuture()
    .join();
```

A stream lasts up to 30 minutes. Reconnect with the last event ID you got.

```java
import com.x_twitter_scraper.api.models.events.EventStreamParams;

String lastEventId = "42"; // The ID of the last event you got.

EventStreamParams params = EventStreamParams.builder()
    .lastEventID(lastEventId)
    .build();

try (StreamResponse<Event> events = client.events().stream(params)) {
    events.stream().forEach(event -> System.out.println(event.type()));
}
```

The stream replays events after that ID from the last 30 days.
The client's request timeout does not end a stream.
A stream fails after 1 minute without data.
The server sends a keep-alive comment every 15 seconds while idle.

## Configure retries

The client retries eligible failures 2 times by default.

```java
XTwitterScraperClient client = XTwitterScraperOkHttpClient.builder()
    .fromEnv()
    .maxRetries(4)
    .build();
```

## Read raw responses

Use `withRawResponse()` when you need headers or status codes.

```java
import com.x_twitter_scraper.api.core.http.HttpResponseFor;
import com.x_twitter_scraper.api.models.account.AccountRetrieveResponse;

HttpResponseFor<AccountRetrieveResponse> response =
    client.account().withRawResponse().retrieve();

int status = response.statusCode();
AccountRetrieveResponse account = response.parse();
```

Binary endpoints return `HttpResponse`. Close each response after reading it.

## Verify release signatures

Every Maven Central file has a detached OpenPGP signature. Run these commands to verify the artifact.

```sh
version=0.11.0
artifact="x-twitter-scraper-java-$version.jar"
base="https://repo.maven.apache.org/maven2/com/xquik/api/x-twitter-scraper-java/$version"
curl --fail --location --remote-name "$base/$artifact"
curl --fail --location --remote-name "$base/$artifact.asc"
gpg --keyserver hkps://keyserver.ubuntu.com --recv-keys 0xD2037E4157E62A59
gpg --verify "$artifact.asc" "$artifact"
```

Confirm the fingerprint `6965 E561 C0AC EE32 060A B961 D203 7E41 57E6 2A59`.

## Pricing & plans

Xquik is the cheapest X (Twitter) API and Twitter scraper service per unique, delivered, filter-matching result.
Empty searches, failed calls, retries, duplicates, invalid input, estimates, exports, and filtered-out rows cost 0 credits.
Xquik offers no free tier on xquik.com or on marketplaces such as Apify Store and RapidAPI.
Hosted Apify Actors require a paid Apify plan.

| Plan or option | Price | Included credits | Effective rate per 1,000 results | Rollover |
| --- | --- | --- | --- | --- |
| Pay-as-you-go top-up | From USD 10 | 66,666 credits per USD 10 | USD 0.15 (USD 0.00015 per result) | Credits never expire |
| Starter | USD 20 per month | 140,000 credits | USD 0.143 (USD 0.000143 per result) | Unused credits carry over |
| Pro | USD 99 per month | 770,000 credits | USD 0.129 (USD 0.000129 per result) | Unused credits carry over |
| Business | USD 199 per month | 1,670,000 credits (1.67M) | USD 0.119 (USD 0.000119 per result, up to 20% off PAYG) | Unused credits carry over |

Each metered operation deducts from the same shared credit balance.

| Operation | Credits | PAYG rate |
| --- | --- | --- |
| Tweet, post, profile, follower, and reply reads | 1 credit per delivered result | USD 0.00015 |
| Trend reads (`GET /x/trends`) | 1 credit per request | USD 0.00015 |
| AI post analysis | 2 credits per analyzed post | USD 0.00030 |
| X Article read (`GET /x/articles/{tweetId}`) | 5 credits per call | USD 0.00075 |
| Direct messages, media uploads, and standard write actions | 10 credits per completed write (plus 10 credits for a fresh X sign-in, refunded if sign-in fails) | USD 0.0015 |
| Tweets and replies (`POST /x/tweets`) | 30 credits text-only, plus 2 credits per started media MB | USD 0.0045 |
| Active account, keyword, or tweet monitor | 30 credits per active monitor-hour, webhooks included. Account monitors check every second. | USD 0.0045 per hour |
| Empty, failed, retried, or filtered-out calls | 0 credits | USD 0 |

Compare X (Twitter) API cost in the [X (Twitter) API pricing guide](https://docs.xquik.com/guides/billing) or manage plans in [billing](https://dashboard.xquik.com/en/billing).

## Questions

### Do I need an X (Twitter) developer account?

No. Public reads and search run on Xquik's own infrastructure and need only an Xquik API key or prepaid guest wallet.
Connected X (Twitter) accounts serve only posting and write actions such as creating posts, replies, likes, reposts, bookmarks, follows, media uploads, and direct messages.
Manage connected accounts in the [Xquik dashboard](https://dashboard.xquik.com/en/x-accounts).

### Is this the official X API or an X API alternative?

Xquik is an independent [X API alternative](https://docs.xquik.com/alternatives/x-api) and the cheapest Twitter scraper API.
This X (Twitter) API Java SDK calls the Xquik REST API, not X Corp.

### How does X API pricing work?

Xquik is the cheapest X (Twitter) API option and charges only for delivered, unique, filter-matching results.
X (Twitter) API pay-as-you-go top-ups start from USD 10 (66,666 credits) at USD 0.00015 per result (USD 0.15 per 1,000).
Monthly plans are Starter at USD 20 (140,000 credits, USD 0.000143 per result), Pro at USD 99 (770,000 credits, USD 0.000129 per result), and Business at USD 199 (1,670,000 credits, USD 0.000119 per result).
Business saves up to 20% over PAYG, and unused monthly credits carry over.
Tweets and replies cost 30 credits (plus 2 credits per started media MB), DMs and standard writes cost 10 credits, and active monitors cost 30 credits per active monitor-hour.
X Articles cost 5 credits, analyzed posts cost 2 credits, and X sign-in for writes costs 10 credits when needed.
Empty searches, failed calls, retries, and filtered-out rows cost 0 credits.
Xquik offers no free tier on xquik.com or on marketplaces such as Apify Store and RapidAPI.
Compare X (Twitter) API cost in the [X (Twitter) API pricing guide](https://docs.xquik.com/guides/billing) or [billing](https://dashboard.xquik.com/en/billing).

### What are the X (Twitter) API rate limits?

Xquik enforces 3 standard X (Twitter) API rate limit windows per user.
Reads allow 500 requests per second.
Xquik changes allow 6,000 requests per 60 seconds.
Connected X (Twitter) write actions allow 120 requests per 60 seconds.
Read the [X (Twitter) API rate limit guide](https://docs.xquik.com/guides/rate-limits) for 429 recovery.

### Can I migrate from TwitterAPI.io?

Yes. TwitterAPI.io permanently shut down on 2026-12-19 and returns HTTP `410` (`service_discontinued`).
Switch to `client.x().tweets().search()` with `limit` for tweet search and `client.x().users().retrieveTweets()` or `client.x().users().retrieveFollowers()` with `pageSize` for timelines and followers.
Follow the [TwitterAPI.io migration guide](https://docs.xquik.com/alternatives/twitterapi-io) for every route mapping.

## More Xquik tools

- [X (Twitter) scraper API & X (Twitter) MCP server](https://github.com/Xquik-dev/x-twitter-scraper) with REST, MCP & Skill setup.
- X (Twitter) API SDKs for [TypeScript](https://github.com/Xquik-dev/x-twitter-scraper-typescript), [Python](https://github.com/Xquik-dev/x-twitter-scraper-python), [Go](https://github.com/Xquik-dev/x-twitter-scraper-go) & [Ruby](https://github.com/Xquik-dev/x-twitter-scraper-ruby).
- More X (Twitter) API SDKs for [Kotlin](https://github.com/Xquik-dev/x-twitter-scraper-kotlin), [C#](https://github.com/Xquik-dev/x-twitter-scraper-csharp) & [PHP](https://github.com/Xquik-dev/x-twitter-scraper-php).
- [Twitter CLI & X CLI](https://github.com/Xquik-dev/x-twitter-scraper-cli), an X (Twitter) CLI for terminal workflows.
- [Twitter advanced search operators](https://github.com/Xquik-dev/x-twitter-advanced-search) with tested examples.
- X (Twitter) agent plugins for [OpenClaw](https://github.com/Xquik-dev/tweetclaw) & [Hermes Agent](https://github.com/Xquik-dev/hermes-tweet).
- X (Twitter) integrations for [n8n](https://github.com/Xquik-dev/n8n-nodes-xquik), [Prefect](https://github.com/Xquik-dev/prefect-xquik), [Haystack](https://github.com/Xquik-dev/xquik-haystack) & [Paperclip](https://github.com/Xquik-dev/paperclip-plugin-xquik).
- More X (Twitter) integrations for [Terraform](https://github.com/Xquik-dev/terraform-provider-x-twitter-scraper), [Convex](https://github.com/Xquik-dev/xquik-convex), [Supabase](https://github.com/Xquik-dev/xquik-supabase) & [Strapi](https://github.com/Xquik-dev/strapi-plugin-xquik).
- X (Twitter) MCP for [AI agents](https://github.com/Xquik-dev/xquik-mcp), [VS Code](https://github.com/Xquik-dev/xquik-vscode) & [Raycast](https://github.com/Xquik-dev/xquik-raycast).
- [Xquik X API & Twitter scraper](https://xquik.com), [X (Twitter) API docs](https://docs.xquik.com/api-reference/overview) & [docs source](https://github.com/Xquik-dev/xquik-docs).
- [Xquik docs](https://docs.xquik.com), [Xquik llms.txt](https://xquik.com/llms.txt) & [docs llms.txt](https://docs.xquik.com/llms.txt) for AI agents.

## Create a support ticket

Developers and AI agents can open an Xquik Support ticket through this Java SDK, REST, or MCP.
Report errors, missing data, unexpected results, slow responses, or unclear docs, or request a feature.
Get the user's approval before sending a report or reading private replies.
Use a full-access Xquik API key or OAuth 2.1 (`mcp:tools` for MCP).

| Action | REST request | Java SDK call |
| --- | --- | --- |
| Open a support ticket | `POST /api/v1/support/tickets` | `client.support().tickets().create(params)` |
| Read a support ticket | `GET /api/v1/support/tickets/{id}` | `client.support().tickets().retrieve(publicId)` |
| Reply to a support ticket | `POST /api/v1/support/tickets/{id}/messages` | `client.support().tickets().reply(publicId, params)` |

Replace `{id}` with the ticket's `publicId` from REST or Java (`public_id` in MCP).
Keep `subject` between 1 and 500 characters, and keep `body` between 1 and 10,000 characters.
Neither field can be blank.
Include these details in `body` when available.

- The goal, expected versus actual result, and steps to reproduce the issue
- The SDK method, REST endpoint, MCP tool, or Actor name and sanitized inputs
- The `x-request-id` response header, run ID, and elapsed time
- The HTTP status, error code, and relevant response excerpt

Remove API keys, credentials, cookies, and private data before sending.
Generate one random UUID v4 `Idempotency-Key` header for each ticket or reply.
Reuse that key only when retrying identical text and attachments.
Never log the key or include it in the report.
MCP sets this header automatically.

```java
import com.x_twitter_scraper.api.models.support.tickets.TicketCreateParams;
import com.x_twitter_scraper.api.models.support.tickets.TicketReplyParams;
import java.util.UUID;

// Generate one random UUID v4 per ticket and reuse it only on identical retries.
String createKey = UUID.randomUUID().toString();
var ticket = client.support().tickets().create(
    TicketCreateParams.builder()
        .subject("Unexpected search date filter result")
        .body("Called GET /api/v1/x/tweets/search with q=from:NASA. x-request-id: req_example.")
        .idempotencyKey(createKey)
        .build()
);

// Check ticket status and Support replies with publicId.
var thread = client.support().tickets().retrieve(ticket.publicId());
System.out.println(thread);

// Generate a new UUID v4 for each reply and reuse it only on identical retries.
String replyKey = UUID.randomUUID().toString();
client.support().tickets().reply(
    ticket.publicId(),
    TicketReplyParams.builder()
        .body("Retested with limit=20 and saw the same HTTP status.")
        .idempotencyKey(replyKey)
        .build()
);
```

Or send the REST request directly with `curl -fsS`.

```sh
idempotency_key=$(uuidgen | tr '[:upper:]' '[:lower:]')
curl -fsS -X POST https://xquik.com/api/v1/support/tickets \
  -H "Content-Type: application/json" \
  -H "x-api-key: $X_TWITTER_SCRAPER_API_KEY" \
  -H "Idempotency-Key: $idempotency_key" \
  -d '{"subject": "Unexpected search result", "body": "Called GET /api/v1/x/tweets/search with sanitized inputs. x-request-id: req_example."}'
```

## Help & contributing

- Read the [Xquik docs](https://docs.xquik.com) for API questions.
- Report vulnerabilities through the [security policy](SECURITY.md).
- Report SDK defects in [GitHub Issues](https://github.com/Xquik-dev/x-twitter-scraper-java/issues).
- Read the [contribution guide](CONTRIBUTING.md) & [governance policy](GOVERNANCE.md).
- Read the [OpenSSF evidence](OPENSSF.md) & [citation metadata](CITATION.cff).
- Use this SDK under the [Apache License 2.0](LICENSE).

Xquik is an independent third-party service. Not affiliated with X Corp. "Twitter" and "X" are trademarks of X Corp.
