package review.adapters.inbound;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.util.Map;
import java.util.logging.Logger;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import review.application.ClassifyReview;
import review.domain.ResultStore;

public final class ReviewController implements HttpHandler {
    public static final String PATH = "/classify";

    private static final Logger LOG = Logger.getLogger(ReviewController.class.getName());
    private static final String JSON = "application/json";

    private final ClassifyReview useCase;
    private final ObjectMapper json;
    private final int maxBytes;

    public ReviewController(ClassifyReview useCase, ObjectMapper json, int maxBytes) {
        this.useCase = useCase;
        this.json = json;
        this.maxBytes = maxBytes;
    }

    @Override
    public void handle(HttpExchange exchange) {
        try (exchange) {
            if (!PATH.equals(exchange.getRequestURI().getPath())) {
                error(exchange, HttpURLConnection.HTTP_NOT_FOUND, "Маршрут не найден");
                return;
            }
            if (!"POST".equals(exchange.getRequestMethod())) {
                exchange.getResponseHeaders().set("Allow", "POST");
                error(exchange, HttpURLConnection.HTTP_BAD_METHOD, "Используйте POST");
                return;
            }
            handlePost(exchange);
        } catch (IOException e) {
            LOG.warning("Не удалось завершить HTTP-обмен");
        }
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        String contentType = exchange.getRequestHeaders().getFirst("Content-Type");
        if (contentType == null || !JSON.equalsIgnoreCase(contentType.split(";", 2)[0].strip())) {
            error(exchange, HttpURLConnection.HTTP_UNSUPPORTED_TYPE, "Ожидается application/json");
            return;
        }

        byte[] body;
        try (InputStream input = exchange.getRequestBody()) {
            body = input.readNBytes(maxBytes + 1);
            if (body.length > maxBytes) {
                error(exchange, HttpURLConnection.HTTP_ENTITY_TOO_LARGE, "Слишком большой запрос");
                return;
            }
        }

        String sentiment;
        try {
            sentiment = useCase.execute(readText(body)).label();
        } catch (JsonProcessingException e) {
            error(exchange, HttpURLConnection.HTTP_BAD_REQUEST, "Некорректный JSON");
            return;
        } catch (IllegalArgumentException e) {
            error(exchange, HttpURLConnection.HTTP_BAD_REQUEST, e.getMessage());
            return;
        } catch (ResultStore.SaveException e) {
            LOG.warning("Не удалось записать результат классификации");
            error(exchange, HttpURLConnection.HTTP_INTERNAL_ERROR, "Не удалось сохранить результат");
            return;
        }
        sendJson(exchange, HttpURLConnection.HTTP_OK, Map.of("sentiment", sentiment));
    }

    private String readText(byte[] body) throws IOException {
        JsonNode request = json.readTree(body);
        if (request == null || !request.isObject() || request.size() != 1
                || !request.path("text").isTextual()) {
            throw new IllegalArgumentException("Ожидается JSON-объект со строковым полем text");
        }
        return request.get("text").textValue();
    }

    private void error(HttpExchange exchange, int status, String message) throws IOException {
        sendJson(exchange, status, Map.of("error", message));
    }

    private void sendJson(HttpExchange exchange, int status, Map<String, String> response)
            throws IOException {
        byte[] body = json.writeValueAsBytes(response);
        exchange.getResponseHeaders().set("Content-Type", JSON + "; charset=utf-8");
        exchange.sendResponseHeaders(status, body.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(body);
        }
    }
}
