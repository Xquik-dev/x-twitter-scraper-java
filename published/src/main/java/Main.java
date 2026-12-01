import com.sun.net.httpserver.HttpServer;
import com.x_twitter_scraper.api.client.XTwitterScraperClient;
import com.x_twitter_scraper.api.client.okhttp.XTwitterScraperOkHttpClient;
import com.x_twitter_scraper.api.errors.XTwitterScraperServiceException;
import com.x_twitter_scraper.api.models.EventType;
import com.x_twitter_scraper.api.models.monitors.MonitorCreateParams;
import com.x_twitter_scraper.api.models.monitors.MonitorCreateResponse;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchParams;
import com.x_twitter_scraper.api.models.x.tweets.TweetSearchResponse;
import java.io.File;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;

public class Main {
    static final String TWEETS =
            "{\"tweets\":[{\"id\":\"1234567890\",\"text\":\"Grüße 🚀\",\"likeCount\":42,\"retweetCount\":5,\"replyCount\":3,"
                    + "\"quoteCount\":1,\"viewCount\":1500,\"bookmarkCount\":2,\"createdAt\":\"2026-11-30T10:00:00.000Z\","
                    + "\"author\":{\"id\":\"44196397\",\"username\":\"elonmusk\",\"name\":\"Elon Musk\"}}],"
                    + "\"has_next_page\":true,\"next_cursor\":\"DAACCgACGRElMJcAAA\"}";
    static final String MONITOR =
            "{\"id\":\"7\",\"username\":\"nasa\",\"xUserId\":\"11348282\",\"eventTypes\":[\"tweet.new\"],\"isActive\":true,"
                    + "\"createdAt\":\"2026-11-30T10:00:00.000Z\",\"nextBillingAt\":\"2026-12-30T10:00:00.000Z\"}";

    static void jar(String name) throws Exception {
        var source = Class.forName(name).getProtectionDomain().getCodeSource().getLocation();
        System.out.println("JACKSON " + new File(source.toURI()).getName());
    }

    public static void main(String[] args) throws Exception {
        jar("com.fasterxml.jackson.core.JsonFactory");
        jar("com.fasterxml.jackson.databind.ObjectMapper");
        jar("com.fasterxml.jackson.annotation.JsonProperty");
        jar("com.fasterxml.jackson.datatype.jdk8.Jdk8Module");
        jar("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule");
        jar("com.fasterxml.jackson.module.kotlin.KotlinModule");

        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String sent = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String path = exchange.getRequestURI().getPath();
            System.out.println("REQUEST " + exchange.getRequestMethod() + " " + exchange.getRequestURI() + " " + sent);
            int status = path.endsWith("/missing") ? 404 : 200;
            String answer = status == 404 ? "{\"error\":\"user_not_found\"}" : path.endsWith("/search") ? TWEETS : MONITOR;
            byte[] bytes = answer.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            exchange.getResponseBody().write(bytes);
            exchange.close();
        });
        server.start();
        System.setProperty("xtwitterscraper.apiKey", "stub-value");
        System.setProperty("xtwitterscraper.baseUrl", "http://127.0.0.1:" + server.getAddress().getPort() + "/api/v1");

        Readme.run();

        XTwitterScraperClient client = XTwitterScraperOkHttpClient.fromEnv();
        TweetSearchResponse result =
                client.x().tweets().search(TweetSearchParams.builder().q("from:elonmusk").build());
        result.validate();
        String text = result.asPaginatedTweets().tweets().get(0).text();
        System.out.println("TWEET " + HexFormat.of().formatHex(text.getBytes(StandardCharsets.UTF_8)));

        MonitorCreateResponse monitor = client.monitors().create(
                MonitorCreateParams.builder().username("nasa").addEventType(EventType.TWEET_NEW).build());
        monitor.validate();
        System.out.println("MONITOR " + monitor.createdAt() + " " + monitor.eventTypes());

        try {
            client.x().users().retrieve("missing");
            System.out.println("ERROR none");
        } catch (XTwitterScraperServiceException error) {
            System.out.println("ERROR " + error.getClass().getSimpleName() + " " + error.statusCode());
        }

        client.close();
        server.stop(0);
    }
}
