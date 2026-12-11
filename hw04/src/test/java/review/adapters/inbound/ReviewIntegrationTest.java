package review.adapters.inbound;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import review.adapters.outbound.FileResultStore;
import review.adapters.outbound.ModelFile;
import review.application.ClassifyReview;
import review.domain.ReviewClassifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReviewIntegrationTest {
    @TempDir
    Path directory;

    private final JsonMapper json = JsonMapper.builder()
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .build();
    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    private HttpServer server;
    private Path audit;

    @BeforeEach
    void startServer() throws IOException {
        Path model = Files.writeString(directory.resolve("weights.json"), """
                {"ужасный": -2, "хороший": 2}
                """);
        audit = directory.resolve("reviews.log");
        var classifier = new ReviewClassifier(ModelFile.load(model, json), 0);
        var useCase = new ClassifyReview(classifier, new FileResultStore(audit), 5000);
        var controller = new ReviewController(useCase, json, 131072);

        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", controller);
        server.start();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @Test
    void classifiesAndAppendsWithoutSavingRawText() throws Exception {
        String oldEntry = "2026-01-01T10:00:00Z positive";
        Files.writeString(audit, oldEntry + System.lineSeparator());

        var response = post("{\"text\":\"Товар ужасный. Телефон +7 900 000 00 01\"}");

        assertEquals(200, response.statusCode());
        assertTrue(response.headers().firstValue("Content-Type").orElse("").startsWith("application/json"));
        assertEquals("negative", json.readTree(response.body()).path("sentiment").asText());
        List<String> entries = Files.readAllLines(audit);
        assertEquals(2, entries.size());
        assertEquals(oldEntry, entries.get(0));
        assertTrue(entries.get(1).endsWith(" negative"));
        assertFalse(entries.get(1).contains("ужасный"));
        assertFalse(entries.get(1).contains("+7 900 000 00 01"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{\"text\":", "{\"text\":\"   \"}"})
    void rejectsBadRequestsWithoutCreatingAuditFile(String body) throws Exception {
        var response = post(body);

        assertEquals(400, response.statusCode());
        assertTrue(json.readTree(response.body()).path("error").isTextual());
        assertFalse(Files.exists(audit));
    }

    @Test
    void reportsStorageFailure() throws Exception {
        Files.createDirectory(audit);

        var response = post("{\"text\":\"Хороший товар\"}");

        assertEquals(500, response.statusCode());
        assertEquals("Не удалось сохранить результат", json.readTree(response.body()).path("error").asText());
    }

    private HttpResponse<String> post(String body) throws IOException, InterruptedException {
        URI endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/classify");
        HttpRequest request = HttpRequest.newBuilder(endpoint)
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(5))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }
}
