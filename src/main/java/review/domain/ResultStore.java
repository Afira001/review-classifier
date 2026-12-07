package review.domain;

public interface ResultStore {
    void save(Sentiment sentiment) throws SaveException;

    final class SaveException extends Exception {
        private static final long serialVersionUID = 1L;

        public SaveException(Throwable cause) {
            super("Не удалось сохранить результат", cause);
        }
    }
}
