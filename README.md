# X (Twitter) API Java SDK and Twitter scraper by Xquik

Use this typed X (Twitter) API Java SDK (`0.12.0` on [Maven Central](https://central.sonatype.com/artifact/com.xquik.api/x-twitter-scraper-java)) as a Java Twitter API client and Twitter4J alternative to search tweets and posts, export followers, stream SSE monitor events, and call 26 write endpoints synchronously or with `CompletableFuture`.
Public reads need no X developer account and no connected X account. Posting and other writes need a connected X account.
Pay-as-you-go reads cost USD 0.15 per 1,000 delivered results (USD 0.00015 per credit, USD 10 minimum top-up), Business drops that rate to USD 0.120 per 1,000, empty or failed reads cost 0 credits, and there is no free tier.

## Install the X (Twitter) API Java SDK

Targets Java 8 or later bytecode. Add the Gradle or Maven dependency from [Maven Central](https://central.sonatype.com/artifact/com.xquik.api/x-twitter-scraper-java).

```kotlin
implementation("com.xquik.api:x-twitter-scraper-java:0.12.0")
```

```xml
<dependency>
  <groupId>com.xquik.api</groupId>
  <artifactId>x-twitter-scraper-java</artifactId>
  <version>0.12.0</version>
</dependency>
```

### Pin `jackson-bom` 2.22.3

Version 0.12.0 depends on Jackson 2.22.3.
Import the BOM if another dependency pulls an older Jackson module so every module stays on 2.22.3.

```kotlin
implementation(platform("com.fasterxml.jackson:jackson-bom:2.22.3"))
```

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

## Scrape tweets with the Java Twitter API and Twitter API Java client

Sign up at [dashboard.xquik.com/en/signup](https://dashboard.xquik.com/en/signup), create an API key at [dashboard.xquik.com/en/api-keys](https://dashboard.xquik.com/en/api-keys), and export `X_TWITTER_SCRAPER_API_KEY`.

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

```text
TweetSearchResponse{tweets=[SearchTweet{id=2102761519985332442, text=Example post, likeCount=4200}], hasNextPage=true, nextCursor=DAACCgACGRElMJcAAA}
```

Read the [Java SDK guide](https://docs.xquik.com/sdks/java), [Java tutorial](https://docs.xquik.com/guides/twitter-scraper-java-tutorial), [Spring Boot webhook scheduler guide](https://docs.xquik.com/guides/java-spring-boot-twitter-api-webhook-scheduler), [Javadocs](https://javadoc.io/doc/com.xquik.api/x-twitter-scraper-java-core/0.12.0), [REST reference](https://docs.xquik.com/api-reference/overview), or [Xquik-dev/x-twitter-scraper](https://github.com/Xquik-dev/x-twitter-scraper) for REST, MCP, Agent Skills, and 27 published of 28 Apify Actors.

## Replace Twitter4J and TwitterAPI.io with the Java Twitter API SDK

TwitterAPI.io permanently discontinued its API on 2026-12-19 and returns HTTP `410` (`service_discontinued`).
Migrate Twitter4J or TwitterAPI.io Java workloads to this typed X (Twitter) API Java SDK with `x-api-key` authentication and `next_cursor` pagination.
Xquik is the cheapest active TwitterAPI.io alternative at USD 0.00015 per unique, delivered, filter-matching result.
Empty searches, failed reads, and filtered-out rows cost 0 credits.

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

var searchPage = client.x().tweets().search(
    TweetSearchParams.builder()
        .q("from:NASA")
        .queryType(TweetSearchParams.QueryType.LATEST)
        .limit(20L)
        .build()
);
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
```

Read the [TwitterAPI.io migration guide](https://docs.xquik.com/alternatives/twitterapi-io) or the [official X API migration guide](https://docs.xquik.com/alternatives/x-api).

## Common Twitter API Java and Twitter scraper tasks

| Task | REST route | Java service |
| --- | --- | --- |
| Run an advanced Twitter search | `GET /x/tweets/search` | `client.x().tweets()` |
| Retrieve tweets, threads, replies, quotes, insights, or top tweets | `GET /x/tweets/{id}`, `GET /x/tweets/{id}/thread`, `GET /x/tweets/top` | `client.x().tweets()` |
| Search X (Twitter) users and scrape profile timelines | `GET /x/users/search`, `GET /x/users/{id}/tweets` | `client.x().users()` |
| Scrape followers, verified followers, following, or IDs | `GET /x/users/{id}/followers`, `GET /x/users/{id}/follower-ids` | `client.x().users()` |
| Check shadowbans, follower audits, or follow relationships | `GET /x/users/{id}/shadowban`, `GET /x/users/{id}/follower-audit` | `client.x().users()` |
| Read X Articles, lists, communities, Spaces, broadcasts, jobs, and sports | `GET /x/articles/{tweetId}`, `/x/lists/*`, `/x/communities/*`, `/x/spaces/*` | `client.x()` |
| Discover current or past trends and trend locations | `GET /x/trends`, `GET /x/trends/history`, `GET /x/trends/locations` | `client.x()` |
| Run AI sentiment, brand, news, market-signal, viral, or classify analysis | `POST /x/analysis/*` | `client.x().analysis()` |
| Export Twitter data at scale in 7 formats (CSV, HTML, JSON, Markdown, PDF, TXT, XLSX) | `POST /extractions`, `GET /extractions/{id}/export` | `client.extractions()` |
| Run account, keyword, or post monitors and stream SSE events | `POST /monitors`, `POST /monitors/keywords`, `POST /monitors/posts`, `GET /events/stream` | `client.monitors()`, `client.events()` |
| Receive or replay [signed Twitter webhook deliveries](https://docs.xquik.com/webhooks/overview) | `POST /webhooks`, `POST /webhooks/{id}/replay` | `client.webhooks()` |
| Post, like, retweet, follow, DM, upload media, or update profile (connected X account) | `POST /x/tweets`, `POST /x/dm/{userId}`, `POST /x/media`, `PATCH /x/profile` | `client.x()` |
| Run compose workflows (`generate`, `reply`, `quote`, `humanize`, `thread`, `hooks`) | `POST /compose` | `client.compose().create()` |
| Read account activity logs | `GET /activity`, `GET /activity/{id}` | `client.activity()` |

## Demo and benchmarks

[![Framer builds a tweet ticker with Xquik](https://img.youtube.com/vi/4UOSpoOoC3Y/maxresdefault.jpg)](https://youtu.be/4UOSpoOoC3Y?t=367)

[Watch Framer build a tweet ticker with Xquik, from 6:07](https://youtu.be/4UOSpoOoC3Y?t=367).

Xquik is the world's fastest and cheapest X (Twitter) scraper service with the most complete X (Twitter) data.
Most other Apify Actors charge before filtering or deduplication.
Xquik charges only for delivered, unique, filter-matching results and never pads rows.
Xquik is independent and not affiliated with X Corp.

<!-- trust:win:start -->

The Xquik REST API read 45 tweets per second on 2026-10-15. That cost $0.00015 per tweet. The fastest of 4 rival Actors read 12.5 per second. The cheapest cost $0.000173 per tweet. [Compare each run](https://xquik.com/en/benchmarks#benchmark-x-tweet-scraper). Most rival Actors charge before they filter or drop repeats. Xquik charges only for delivered, unique, filter-matching results.

<!-- trust:win:end -->

<!-- trust:start -->

## Benchmarks & usage

[![X (Twitter) API package downloads](https://img.shields.io/endpoint?url=https%3A%2F%2Fxquik.com%2Fbadges%2Fdownloads.json)](https://xquik.com/en/benchmarks#downloads)
[![X (Twitter) API p99 server read time](https://img.shields.io/endpoint?url=https%3A%2F%2Fxquik.com%2Fbadges%2Frest-p99.json)](https://xquik.com/en/benchmarks#speed)
[![OpenSSF Best Practices](https://www.bestpractices.dev/projects/13735/badge)](https://www.bestpractices.dev/projects/13735)

- 90,000+ downloads of Xquik's X (Twitter) API packages across 6 registries ([source](https://xquik.com/en/benchmarks#downloads)) <!-- trust:downloads 90758 -->
- 24.2 s p99 REST server read time over 7 days, failures included ([source](https://xquik.com/en/benchmarks#speed)) <!-- trust:rest-p99 24197 -->
- This repo meets the OpenSSF Best Practices passing criteria ([source](https://www.bestpractices.dev/projects/13735)) <!-- trust:openssf-x-twitter-scraper-java 1 -->

Checked on 2026-12-28. See each number with its date & source on [xquik.com/en/benchmarks](https://xquik.com/en/benchmarks) or as [JSON](https://xquik.com/trust.json).

<!-- trust:end -->

## Authenticate, async calls, and SSE event streaming

`XTwitterScraperOkHttpClient.fromEnv()` reads these settings, and system properties override environment variables. Read the [authentication guide](https://xquik.com/auth.md) for every option.

| Setting | System property | Environment variable | Default |
| --- | --- | --- | --- |
| API key | `xtwitterscraper.apiKey` | `X_TWITTER_SCRAPER_API_KEY` | None |
| OAuth token | `xtwitterscraper.bearerToken` | `X_TWITTER_SCRAPER_BEARER_TOKEN` | None |
| Base URL | `xtwitterscraper.baseUrl` | `X_TWITTER_SCRAPER_BASE_URL` | `https://xquik.com/api/v1` |

Create 1 client and reuse it. Call `async()` to receive `CompletableFuture` results, configure `maxRetries(4)` on the builder (default 2 retries), or call `withRawResponse()` to read HTTP headers and status codes. Binary endpoints return `HttpResponse`, so close each response after reading.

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

`client.events().list()` reads stored monitor events, and `client.events().stream()` streams live events over Server-Sent Events for up to 30 minutes per connection. Reconnect with `lastEventID` to replay events from the last 30 days. The server sends a keep-alive comment every 15 seconds while idle and fails a stream after 1 minute without data.

```java
import com.x_twitter_scraper.api.core.http.StreamResponse;
import com.x_twitter_scraper.api.models.events.Event;
import com.x_twitter_scraper.api.models.events.EventStreamParams;

EventStreamParams streamParams = EventStreamParams.builder()
    .lastEventID("42")
    .build();

try (StreamResponse<Event> events = client.events().stream(streamParams)) {
    events.stream().forEach(event -> System.out.println(event.type()));
}
```

```java
import com.x_twitter_scraper.api.core.http.HttpResponseFor;
import com.x_twitter_scraper.api.models.account.AccountRetrieveResponse;

HttpResponseFor<AccountRetrieveResponse> raw =
    client.account().withRawResponse().retrieve();
int status = raw.statusCode();
AccountRetrieveResponse account = raw.parse();
```

## Guest wallets, direct MPP, and remote MCP

### Prepaid guest wallets

Prepaid [Guest Wallets](https://docs.xquik.com/guides/guest-wallets) fund USD 10 to USD 250 with no signup or Xquik account and cover eligible public reads and AI analysis at USD 0.00015 per credit on top-ups.
Confirm the amount with the user before creating a checkout. A `401` or `402` response never starts a checkout.
Store both `checkout.apiKey()` and the creation UUID v4 `Idempotency-Key` in a secret manager, and share only `checkout.checkoutUrl()`.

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

var topup = guestClient.guestWallets().topup(
    GuestWalletTopupParams.builder()
        .amountMinor(2500L)
        .idempotencyKey(UUID.randomUUID().toString())
        .build()
);
System.out.println(topup.checkoutUrl());
```

Direct REST requests also accept the guest key as `Authorization: Bearer <guest-key>`.
Keep guest keys and creation `Idempotency-Key` values out of source code, URLs, and logs. No email recovery exists, and exact replay with the original `Idempotency-Key` is the only way to recover the initial key.

### Direct MPP HTTP 402 (21 fixed-price GET routes)

Direct [Machine Payments Protocol (MPP)](https://docs.xquik.com/mpp/machine-payments-protocol) calls pay per request over HTTP 402 with Tempo USDC (`charge` intent) and need no account or API key.
Direct MPP covers only the 21 fixed-price `GET` routes marked with `x-payment-info` in [`https://xquik.com/openapi.json`](https://xquik.com/openapi.json).

| Group | Direct MPP `GET` routes (21 total) | Price per call |
| --- | --- | --- |
| Tweets (3) | `/x/tweets/{id}`, `/x/tweets/{id}/translation`, `/x/tweets/{id}/embed` | USD 0.00015 |
| Articles (1) | `/x/articles/{tweetId}` | USD 0.00075 |
| Users, follows, and trends (4) | `/x/users/{id}`, `/x/followers/check`, `/x/trends`, `/trends` | USD 0.00015 |
| Communities, lists, broadcasts, and Spaces (6) | `/x/communities/{id}/info`, `/x/communities/{id}/analytics`, `/x/lists/{id}`, `/x/broadcasts/{id}`, `/x/spaces/{id}`, `/x/spaces/{id}/replay` | USD 0.00015 |
| Sports games (7) | `/x/sports/{league}/games`, `/x/sports/{league}/games/{id}`, `/x/sports/{league}/games/{id}/audience`, `/x/sports/{league}/games/{id}/box-score`, `/x/sports/{league}/games/{id}/plays`, `/x/sports/{league}/games/{id}/roster`, `/x/sports/{league}/games/{id}/player-props` | USD 0.00015 |

Direct MPP never covers `GET /x/tweets/search`, user timelines, replies, followers, writes, monitors, webhooks, or extractions. Follow the [MPP quickstart](https://docs.xquik.com/mpp/quickstart) for Tempo USDC setup.

### Remote MCP for AI agents

Use this Java REST SDK in application code, and connect AI agents to the remote X (Twitter) MCP server at `https://xquik.com/mcp` over Streamable HTTP.
Code Mode exposes 4 tools (`docs`, `search`, `execute`, and `whoami`).
Claude connects at `https://xquik.com/mcp?app=claude` and ChatGPT at `https://xquik.com/mcp?app=chatgpt` with OAuth 2.1.
Claude Code, Cursor, Windsurf, and Codex CLI 0.147.0 or later connect at `https://xquik.com/mcp` with OAuth 2.1 or `XQUIK_API_KEY` (older Codex CLI builds use `XQUIK_API_KEY`).

```sh
export XQUIK_API_KEY="xq_your_api_key_here"
codex mcp add xquik --url https://xquik.com/mcp --bearer-token-env-var XQUIK_API_KEY
```

Use `https://docs.xquik.com/mcp` for public docs search and read the [MCP guide](https://docs.xquik.com/mcp/overview), [Xquik llms.txt](https://xquik.com/llms.txt), and [docs llms.txt](https://docs.xquik.com/llms.txt).

## Verify release signatures

Every Maven Central file has a detached OpenPGP signature. Run these commands to verify the artifact.

```sh
version=0.12.0
artifact="x-twitter-scraper-java-$version.jar"
base="https://repo.maven.apache.org/maven2/com/xquik/api/x-twitter-scraper-java/$version"
curl --fail --location --remote-name "$base/$artifact"
curl --fail --location --remote-name "$base/$artifact.asc"
gpg --keyserver hkps://keyserver.ubuntu.com --recv-keys 0xD2037E4157E62A59
gpg --verify "$artifact.asc" "$artifact"
```

Confirm the fingerprint `6965 E561 C0AC EE32 060A B961 D203 7E41 57E6 2A59`.

## Pricing and plans

Xquik is the cheapest X (Twitter) API and Twitter scraper service per unique, delivered, filter-matching result.
Empty searches, failed reads, duplicates, invalid input, estimates, exports in all 7 formats (CSV, HTML, JSON, Markdown, PDF, TXT, and XLSX), and filtered-out rows cost 0 credits.
Xquik offers no free tier on xquik.com or on marketplaces such as Apify Store and RapidAPI, and hosted Apify Actors require a paid Apify plan.

| Plan or option | Price | Included credits | Effective rate per result | Rollover |
| --- | --- | --- | --- | --- |
| Pay-as-you-go top-up | From USD 10 | 66,666 credits per USD 10 | USD 0.00015 (USD 0.15 per 1,000) | Credits never expire |
| Starter | USD 20 per month | 140,000 credits | USD 0.000143 (USD 0.143 per 1,000, saves 4% versus PAYG) | Unused credits carry over |
| Pro | USD 99 per month | 770,000 credits | USD 0.000129 (USD 0.129 per 1,000, saves 14% versus PAYG) | Unused credits carry over |
| Business | USD 199 per month | 1,670,000 credits (1.67M) | USD 0.00012 (USD 0.120 per 1,000, saves 20% versus PAYG) | Unused credits carry over |
| Bank transfer | Over USD 1,000 | 10,000,000+ credits | USD 0.00010 (USD 0.10 per 1,000, saves 33% versus PAYG) | Credits never expire |

On 2026-12-07, the official X API listed USD 0.005 per post read and USD 0.01 per user read.
Each metered operation deducts from the same shared credit balance.

| Operation | Credits | PAYG rate |
| --- | --- | --- |
| Tweet, post, profile, follower, and reply reads | 1 credit per delivered result | USD 0.00015 |
| Trend reads (`GET /x/trends`, `GET /trends`) | 1 credit per request, however many trends it returns | USD 0.00015 per request |
| AI post analysis | 2 credits per analyzed post | USD 0.00030 |
| X Article read (`GET /x/articles/{tweetId}`) | 5 credits per call | USD 0.00075 |
| Direct messages, media uploads, and standard writes (26 write endpoints) | 10 credits per completed write. Pending or failed writes cost 0 credits. When a write needs a fresh X sign-in, each sign-in costs 10 credits (up to 2 per write). Failed sign-ins are refunded, while a completed sign-in stays charged in `signInCredits` even if X refuses the write. | USD 0.0015 |
| Tweets and replies (`POST /x/tweets`) | 30 credits text-only, plus 2 credits per started media MB | USD 0.0045 |
| Active account or post monitor | Flat 40 credits per active monitor-hour (960 credits a day, regardless of monitor count). Active account monitors check every 1 to 3 seconds for accounts that posted within 2 hours and about every 10 seconds for quieter accounts, and post monitors check every 2 to 4 seconds. Checks, stored events, SSE, and signed webhooks are included. | USD 0.0060 per hour (USD 0.144 a day PAYG, USD 0.0048 per hour on Business) |
| Active keyword monitor | Flat 60 credits per active monitor-hour (1,440 credits a day, regardless of monitor count). Keyword searches can take an hour or more between checks. Checks, stored events, SSE, and signed webhooks are included. | USD 0.0090 per hour (USD 0.216 a day PAYG, USD 0.0072 per hour on Business) |
| Empty, failed, or filtered-out reads | 0 credits | USD 0 |

Standard rate limits allow 500 reads per second, 6,000 Xquik changes per 60 seconds, and 120 connected X write actions per 60 seconds (follow and remove-follower actions cap at 20 per minute and 400 per day).
Compare X (Twitter) API cost in [X (Twitter) API billing](https://docs.xquik.com/guides/billing), [rate limits](https://docs.xquik.com/guides/rate-limits), or [dashboard billing](https://dashboard.xquik.com/en/billing).

## Questions

### Do I need an X (Twitter) developer account?

No. Public reads need only an Xquik API key or a prepaid guest wallet.
Posting and other writes need a connected X account.
Manage connected accounts in the [Xquik dashboard](https://dashboard.xquik.com/en/x-accounts).

### How does this Java SDK replace Twitter4J?

Twitter4J wraps official X API v1.1 and v2 credentials, where X listed USD 5.00 per 1,000 post reads and USD 10.00 per 1,000 user reads on 2026-12-07.
`x-twitter-scraper-java` calls the independent Xquik REST API with typed builders, automatic retries, and `CompletableFuture` support at USD 0.15 per 1,000 delivered results on pay-as-you-go credits or USD 0.120 per 1,000 on Business.

### Does the Java SDK support both blocking and async calls?

Yes. Call methods directly on `XTwitterScraperClient` for blocking HTTP calls, or call `client.async()` on the same client instance to return `CompletableFuture` results and subscribe to background SSE monitor streams.

### How do pricing, zero-credit failed reads, and Java or Jackson versions work?

Pay-as-you-go top-ups start from USD 10 (66,666 credits) at USD 0.00015 per result, Business drops to USD 0.00012 per result with rollover, bank transfers over USD 1,000 cost USD 0.00010, and no free tier is offered.
Empty searches, exports in all 7 formats, and failed reads cost 0 credits, while a completed X sign-in before a failed write stays charged in `signInCredits` (10 credits per sign-in, up to 2, failed sign-ins refunded).
The library targets Java 8+ bytecode and uses Jackson 2.22.3, so import `com.fasterxml.jackson:jackson-bom:2.22.3` if another dependency brings an older Jackson module.

## Create a support ticket

Developers and AI agents can open an Xquik Support ticket through this Java SDK, REST, or MCP with a full-access API key or OAuth 2.1 (`mcp:tools`) after user approval.
Include the SDK method, endpoint, MCP tool, or Actor, sanitized inputs, HTTP status, error code, and `x-request-id`. Remove API keys, credentials, cookies, and private data first.
Generate 1 random UUID v4 `Idempotency-Key` per ticket or reply, and reuse it only on identical retries.

```java
import com.x_twitter_scraper.api.models.support.tickets.TicketCreateParams;
import com.x_twitter_scraper.api.models.support.tickets.TicketReplyParams;
import java.util.UUID;

String createKey = UUID.randomUUID().toString();
var ticket = client.support().tickets().create(
    TicketCreateParams.builder()
        .subject("Unexpected search date filter result")
        .body("Called GET /api/v1/x/tweets/search with q=from:NASA. x-request-id: req_example.")
        .idempotencyKey(createKey)
        .build()
);

var thread = client.support().tickets().retrieve(ticket.publicId());
System.out.println(thread);

String replyKey = UUID.randomUUID().toString();
client.support().tickets().reply(
    ticket.publicId(),
    TicketReplyParams.builder()
        .body("Retested with limit=20 and saw the same HTTP status.")
        .idempotencyKey(replyKey)
        .build()
);
```

## More Xquik tools

- [X (Twitter) scraper API and X (Twitter) MCP server](https://github.com/Xquik-dev/x-twitter-scraper) with REST, MCP, Agent Skills, and 27 published of 28 Apify Actors.
- X (Twitter) API SDKs for [TypeScript](https://github.com/Xquik-dev/x-twitter-scraper-typescript), [Python](https://github.com/Xquik-dev/x-twitter-scraper-python), [Go](https://github.com/Xquik-dev/x-twitter-scraper-go), [Ruby](https://github.com/Xquik-dev/x-twitter-scraper-ruby), [Kotlin](https://github.com/Xquik-dev/x-twitter-scraper-kotlin), [C#](https://github.com/Xquik-dev/x-twitter-scraper-csharp), and [PHP](https://github.com/Xquik-dev/x-twitter-scraper-php).
- [Twitter CLI and X CLI](https://github.com/Xquik-dev/x-twitter-scraper-cli) and [Twitter advanced search operators](https://github.com/Xquik-dev/x-twitter-advanced-search).
- Agent plugins for [OpenClaw](https://github.com/Xquik-dev/tweetclaw) and [Hermes Agent](https://github.com/Xquik-dev/hermes-tweet).
- Integrations for [n8n](https://github.com/Xquik-dev/n8n-nodes-xquik), [Prefect](https://github.com/Xquik-dev/prefect-xquik), [Haystack](https://github.com/Xquik-dev/xquik-haystack), [Paperclip](https://github.com/Xquik-dev/paperclip-plugin-xquik), [Terraform](https://github.com/Xquik-dev/terraform-provider-x-twitter-scraper), [Convex](https://github.com/Xquik-dev/xquik-convex), [Supabase](https://github.com/Xquik-dev/xquik-supabase), and [Strapi](https://github.com/Xquik-dev/strapi-plugin-xquik).
- X (Twitter) MCP for [AI agents](https://github.com/Xquik-dev/x-twitter-mcp), [VS Code](https://github.com/Xquik-dev/xquik-vscode), and [Raycast](https://github.com/Xquik-dev/xquik-raycast).
- [Xquik](https://xquik.com), [Xquik docs](https://docs.xquik.com), [docs source](https://github.com/Xquik-dev/xquik-docs), [Xquik llms.txt](https://xquik.com/llms.txt), and [docs llms.txt](https://docs.xquik.com/llms.txt).

## Help and contributing

- Report vulnerabilities through the [security policy](SECURITY.md) and SDK defects in [GitHub Issues](https://github.com/Xquik-dev/x-twitter-scraper-java/issues).
- Read the [contribution guide](CONTRIBUTING.md), [governance policy](GOVERNANCE.md), [OpenSSF evidence](OPENSSF.md), [citation metadata](CITATION.cff), and [Apache License 2.0](LICENSE).

Xquik is an independent third-party service. Not affiliated with X Corp. "Twitter" and "X" are trademarks of X Corp.
