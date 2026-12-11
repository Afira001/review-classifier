package review.infrastructure;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

record Settings(String host, int port, int threads, int maxBytes, int maxCharacters,
                double threshold, Path modelPath, Path auditPath) {

    static Settings load(Path file) throws IOException {
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            p.load(reader);
        }
        Path base = file.toAbsolutePath().normalize().getParent();
        return new Settings(
                required(p, "server.host"),
                positiveInt(p, "server.port", 65535),
                positiveInt(p, "server.threads", Integer.MAX_VALUE),
                positiveInt(p, "request.maxBytes", Integer.MAX_VALUE - 1),
                positiveInt(p, "review.maxCharacters", Integer.MAX_VALUE),
                finiteDouble(p, "classification.threshold"),
                base.resolve(required(p, "model.path")).normalize(),
                base.resolve(required(p, "audit.path")).normalize());
    }

    private static String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Не задан параметр " + key);
        }
        return value.strip();
    }

    private static int positiveInt(Properties properties, String key, int max) {
        int value;
        try {
            value = Integer.parseInt(required(properties, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное целое число в " + key, e);
        }
        if (value < 1 || value > max) {
            throw new IllegalArgumentException("Параметр вне допустимого диапазона: " + key);
        }
        return value;
    }

    private static double finiteDouble(Properties properties, String key) {
        double value;
        try {
            value = Double.parseDouble(required(properties, key));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Некорректное число в " + key, e);
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("Ожидается конечное число в " + key);
        }
        return value;
    }
}
