package review.infrastructure;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.sun.net.httpserver.HttpServer;

import review.adapters.inbound.ReviewController;
import review.adapters.outbound.FileResultStore;
import review.adapters.outbound.ModelFile;
import review.application.ClassifyReview;
import review.domain.ReviewClassifier;

public final class Main {
    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        if (args.length != 1) {
            LOG.severe("Укажите путь к application.properties");
            System.exit(1);
            return;
        }
        try {
            start(Settings.load(Path.of(args[0])));
        } catch (IOException | IllegalArgumentException e) {
            LOG.severe("Ошибка запуска: " + e.getMessage());
            System.exit(1);
        }
    }

    private static void start(Settings settings) throws IOException {
        var json = JsonMapper.builder()
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .build();
        var classifier = new ReviewClassifier(ModelFile.load(settings.modelPath(), json),
                settings.threshold());
        var results = new FileResultStore(settings.auditPath());
        var useCase = new ClassifyReview(classifier, results, settings.maxCharacters());
        var controller = new ReviewController(useCase, json, settings.maxBytes());

        var address = new InetSocketAddress(settings.host(), settings.port());
        HttpServer server = HttpServer.create(address, 0);
        var executor = Executors.newFixedThreadPool(settings.threads());
        server.setExecutor(executor);
        server.createContext("/", controller);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            server.stop(0);
            executor.shutdown();
        }));
        server.start();
        LOG.info("Сервис слушает " + server.getAddress());
    }
}
