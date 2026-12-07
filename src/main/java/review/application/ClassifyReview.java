package review.application;

import review.domain.ResultStore;
import review.domain.ReviewClassifier;
import review.domain.Sentiment;

public final class ClassifyReview {
    private final ReviewClassifier classifier;
    private final ResultStore results;
    private final int maxCharacters;

    public ClassifyReview(ReviewClassifier classifier, ResultStore results, int maxCharacters) {
        this.classifier = classifier;
        this.results = results;
        this.maxCharacters = maxCharacters;
    }

    public Sentiment execute(String text) throws ResultStore.SaveException {
        validate(text);
        Sentiment sentiment = classifier.classify(text);
        results.save(sentiment);
        return sentiment;
    }

    private void validate(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Поле text должно содержать непустой текст");
        }
        if (text.codePointCount(0, text.length()) > maxCharacters) {
            throw new IllegalArgumentException("Допустимо не более " + maxCharacters + " символов");
        }
    }
}
