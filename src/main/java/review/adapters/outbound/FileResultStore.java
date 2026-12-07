package review.adapters.outbound;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;

import review.domain.ResultStore;
import review.domain.Sentiment;

public final class FileResultStore implements ResultStore {
    private final Path path;

    public FileResultStore(Path path) throws IOException {
        this.path = path;
        Files.createDirectories(path.getParent());
    }

    @Override
    public synchronized void save(Sentiment sentiment) throws SaveException {
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
            writer.write(Instant.now() + " " + sentiment.label());
            writer.newLine();
        } catch (IOException e) {
            throw new SaveException(e);
        }
    }
}
