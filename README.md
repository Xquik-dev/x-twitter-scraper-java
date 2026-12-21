# Twitter API Java SDK, X API & Twitter Scraper by Xquik

[![Framer builds a tweet ticker with Xquik](https://img.youtube.com/vi/4UOSpoOoC3Y/maxresdefault.jpg)](https://youtu.be/4UOSpoOoC3Y?t=367)

[Watch Framer build a tweet ticker with Xquik, from 6:07](https://youtu.be/4UOSpoOoC3Y?t=367).
This Twitter API Java SDK calls the Xquik X (Twitter) REST API.
It is a typed Java client for the Xquik X (Twitter) data API.

Use this X API & X (Twitter) API alternative for Twitter search.
Scrape tweets, monitor X (Twitter) account activity & export Twitter followers.
Search tweets & receive Twitter webhooks with typed Java models.
Each call runs synchronously or returns a `CompletableFuture`.
Pay-as-you-go reads cost $0.00015 per result.
Public reads need no X (Twitter) developer account or connected X account.

Xquik is the world's fastest and cheapest X (Twitter) scraper service with the most complete X (Twitter) data.
Most other Apify Actors charge before filtering or deduplication.
Xquik charges only for delivered, unique, filter-matching results and never pads rows.
Xquik is independent and not affiliated with X Corp.

<!-- trust:win:start -->

The Xquik REST API read 45 tweets per second on 2026-10-15. That cost $0.15 per 1,000. The fastest of 4 rival Actors read 12.5 per second. The cheapest cost $0.173 per 1,000. [Compare each run](https://xquik.com/en/benchmarks#benchmark-x-tweet-scraper). Most rival Actors charge before they filter or drop repeats. Xquik charges only for delivered, unique, filter-matching results.

<!-- trust:win:end -->

## Install the Twitter API Java SDK

Add the Gradle dependency from [Maven Central](https://central.sonatype.com/artifact/com.xquik.api/x-twitter-scraper-java).

```kotlin
implementation("com.xquik.api:x-twitter-scraper-java:0.10.3")
```

Or add the Maven dependency.

```xml
<dependency>
  <groupId>com.xquik.api</groupId>
  <artifactId>x-twitter-scraper-java</artifactId>
  <version>0.10.3</version>
</dependency>
```

### Pin `jackson-bom` 2.22.3

Version 0.10.3 depends on Jackson 2.22.1.
Jackson 2.22.1 has [7 known advisories](https://osv.dev/list?ecosystem=Maven&q=com.fasterxml.jackson.core), including 5 high.
Jackson 2.22.3 fixes all 7. Import its BOM to use it. Your code stays the same.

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

## Scrape tweets with the Twitter API Java client

Sign up at [dashboard.xquik.com/en/signup](https://dashboard.xquik.com/en/signup).
Create an Xquik X (Twitter) API key at [dashboard.xquik.com](https://dashboard.xquik.com/en/api-keys).
Set `X_TWITTER_SCRAPER_API_KEY`, then run this Java Twitter API example.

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

Next, read the [Java SDK guide](https://docs.xquik.com/sdks/java), [Javadocs](https://javadoc.io/doc/com.xquik.api/x-twitter-scraper-java-core/0.10.3), [REST API reference](https://docs.xquik.com/api-reference/overview) or [MCP guide](https://docs.xquik.com/mcp/overview).

## Guest wallet & MPP accountless access

Prepaid [Guest Wallets](https://docs.xquik.com/guides/guest-wallets) start at $10 with no signup.
Eligible public reads cost $0.00015 per result through the Bearer flow.
Pass the key through `bearerToken`, then check wallet status or top up.

```java
XTwitterScraperClient guestClient = XTwitterScraperOkHttpClient.builder()
    .bearerToken(System.getenv("X_TWITTER_SCRAPER_BEARER_TOKEN"))
    .build();

var wallet = guestClient.guestWallets().retrieveStatus();
```

Keep guest keys out of source code, URLs, and logs.
For per-call HTTP 402 reads with Tempo USDC, follow the [MPP quickstart](https://docs.xquik.com/mpp/quickstart).
Use this Java REST SDK in application code, and add `https://xquik.com/mcp` to MCP clients per the [MCP guide](https://docs.xquik.com/mcp/overview).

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

## Java Twitter API client or REST

This Maven Central tweet scraper calls the documented Xquik Twitter scraper API.
It is an independent X API alternative, not the official X API.
Use this Twitter API Java SDK for typed models, builders & automatic retries.
Run blocking calls or call `client.async()` for `CompletableFuture` pipelines.
Call the REST API directly when a Maven dependency does not fit.

## Common Twitter search, scraper & X API tasks

| Task | REST route | Java service |
| --- | --- | --- |
| Run an advanced Twitter search | `GET /x/tweets/search` | `client.x().tweets()` |
| Retrieve tweets, threads, replies, or quotes | `GET /x/tweets/{id}`, `GET /x/tweets/{id}/thread` | `client.x().tweets()` |
| Search X (Twitter) users | `GET /x/users/search` | `client.x().users()` |
| Scrape Twitter profile timelines | `GET /x/users/{id}/tweets` | `client.x().users()` |
| Scrape & export Twitter followers | `GET /x/users/{id}/followers` | `client.x().users()` |
| Export X (Twitter) following accounts | `GET /x/users/{id}/following` | `client.x().users()` |
| Collect verified followers | `GET /x/users/{id}/verified-followers` | `client.x().users()` |
| Collect mentions, likes, replies, or media | `GET /x/users/{id}/mentions`, `GET /x/users/{id}/likes` | `client.x().users()` |
| Extract an X (Twitter) home timeline | `GET /x/timeline` | `client.x()` |
| Extract list tweets, members, or followers | `GET /x/lists/{id}/tweets`, `GET /x/lists/{id}/members` | `client.x().lists()` |
| Search communities and collect their tweets | `GET /x/communities/search`, `GET /x/communities/{id}/tweets` | `client.x().communities()` |
| Read bookmarks and bookmark folders | `GET /x/bookmarks`, `GET /x/bookmarks/folders` | `client.x().bookmarks()` |
| Read notifications or direct messages | `GET /x/notifications`, `GET /x/dm/{userId}/history` | `client.x()`, `client.x().dm()` |
| Discover X (Twitter) trends | `GET /x/trends` | `client.x().getTrends()` |
| Export Twitter data at scale | `POST /extractions` | `client.extractions()` |
| Run a Twitter monitor for keywords or accounts | `POST /monitors/keywords`, `POST /monitors` | `client.monitors()` |
| Receive signed Twitter webhook deliveries | `POST /webhooks` | `client.webhooks()` |
| Post, like, retweet, or follow | `POST /x/tweets`, `POST /x/users/{id}/follow` | `client.x().tweets()`, `client.x().users()` |
| Send media or update a profile | `POST /x/media`, `PATCH /x/profile` | `client.x().media()`, `client.x().profile()` |
| Manage connected X (Twitter) accounts | `GET /x/accounts`, `POST /x/accounts` | `client.x().accounts()` |

### Tasks new in the next release

These typed Java methods need the next release.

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

## Stream events in the next release

`client.events().stream()` sends your monitor events as they happen.
This method needs the next release.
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
version=0.10.3
artifact="x-twitter-scraper-java-$version.jar"
base="https://repo.maven.apache.org/maven2/com/xquik/api/x-twitter-scraper-java/$version"
curl --fail --location --remote-name "$base/$artifact"
curl --fail --location --remote-name "$base/$artifact.asc"
gpg --keyserver hkps://keyserver.ubuntu.com --recv-keys 0xD2037E4157E62A59
gpg --verify "$artifact.asc" "$artifact"
```

Confirm the fingerprint `6965 E561 C0AC EE32 060A B961 D203 7E41 57E6 2A59`.

## Questions

### Do I need an X (Twitter) developer account?

No. Run Twitter search and scrape tweets with only an Xquik API key.
Public reads need no connected X account.
Writes and private reads need a connected X (Twitter) account.
Private reads include bookmarks, notifications, home timeline & DM history.
Manage connected accounts in the [Xquik dashboard](https://dashboard.xquik.com/en/x-accounts).

### Is this the official X API or a Twitter API alternative?

Xquik is an independent [X API alternative](https://docs.xquik.com/alternatives/x-api) and Twitter scraper API.
This Twitter API Java SDK calls the Xquik REST API, not X Corp.

### How does X API & Twitter API pricing work?

Xquik charges only for delivered, unique, filter-matching results.
Monthly plans start from $20, with up to 20% volume discounts.
X (Twitter) API pay-as-you-go top-ups start from a $10 minimum.
Most reads cost 1 credit, or $0.00015 on top-ups.
Articles cost 5 credits, and analyzed posts cost 2 credits.
Active monitors cost 30 credits per active monitor-hour.
X sign-in costs 10 credits.
Compare X (Twitter) API cost in the [X (Twitter) API pricing guide](https://docs.xquik.com/guides/billing) or [billing](https://dashboard.xquik.com/en/billing).

### What are the X (Twitter) API rate limits?

Xquik enforces 3 standard X (Twitter) API rate limit windows per user.
Reads allow 500 requests per second.
Xquik changes allow 6,000 requests per 60 seconds.
Connected X (Twitter) actions allow 120 requests per 60 seconds.
Read the [X (Twitter) API rate limit guide](https://docs.xquik.com/guides/rate-limits) for 429 recovery.

## More Xquik tools

- [X (Twitter) scraper API & X (Twitter) MCP server](https://github.com/Xquik-dev/x-twitter-scraper) with REST, MCP & Skill setup.
- X (Twitter) API SDKs for [TypeScript](https://github.com/Xquik-dev/x-twitter-scraper-typescript), [Python](https://github.com/Xquik-dev/x-twitter-scraper-python), [Go](https://github.com/Xquik-dev/x-twitter-scraper-go) & [Ruby](https://github.com/Xquik-dev/x-twitter-scraper-ruby).
- More X (Twitter) API SDKs for [Kotlin](https://github.com/Xquik-dev/x-twitter-scraper-kotlin), [C#](https://github.com/Xquik-dev/x-twitter-scraper-csharp) & [PHP](https://github.com/Xquik-dev/x-twitter-scraper-php).
- [Twitter CLI & X (Twitter) CLI](https://github.com/Xquik-dev/x-twitter-scraper-cli) for terminal workflows.
- [Twitter advanced search operators](https://github.com/Xquik-dev/x-twitter-advanced-search) with tested examples.
- X (Twitter) agent plugins for [OpenClaw](https://github.com/Xquik-dev/tweetclaw) & [Hermes Agent](https://github.com/Xquik-dev/hermes-tweet).
- X (Twitter) integrations for [n8n](https://github.com/Xquik-dev/n8n-nodes-xquik), [Prefect](https://github.com/Xquik-dev/prefect-xquik), [Haystack](https://github.com/Xquik-dev/xquik-haystack) & [Paperclip](https://github.com/Xquik-dev/paperclip-plugin-xquik).
- More X (Twitter) integrations for [Terraform](https://github.com/Xquik-dev/terraform-provider-x-twitter-scraper), [Convex](https://github.com/Xquik-dev/xquik-convex), [Supabase](https://github.com/Xquik-dev/xquik-supabase) & [Strapi](https://github.com/Xquik-dev/strapi-plugin-xquik).
- X (Twitter) MCP for [AI agents](https://github.com/Xquik-dev/xquik-mcp), [VS Code](https://github.com/Xquik-dev/xquik-vscode) & [Raycast](https://github.com/Xquik-dev/xquik-raycast).
- [Xquik X API & Twitter scraper](https://xquik.com), [X (Twitter) API docs](https://docs.xquik.com/api-reference/overview) & [docs source](https://github.com/Xquik-dev/xquik-docs).
- [Xquik docs](https://docs.xquik.com), [Xquik llms.txt](https://xquik.com/llms.txt) & [docs llms.txt](https://docs.xquik.com/llms.txt) for AI agents.

## Help & contributing

- Read the [Xquik docs](https://docs.xquik.com) for API questions.
- Report vulnerabilities through the [security policy](SECURITY.md).
- Report SDK defects in [GitHub Issues](https://github.com/Xquik-dev/x-twitter-scraper-java/issues).
- Read the [contribution guide](CONTRIBUTING.md) & [governance policy](GOVERNANCE.md).
- Read the [OpenSSF evidence](OPENSSF.md) & [citation metadata](CITATION.cff).
- Use this SDK under the [Apache License 2.0](LICENSE).

Xquik is an independent third-party service. Not affiliated with X Corp. "Twitter" and "X" are trademarks of X Corp.
