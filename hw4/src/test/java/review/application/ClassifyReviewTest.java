package review.application;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import review.domain.ResultStore;
import review.domain.ReviewClassifier;
import review.domain.Sentiment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClassifyReviewTest {
    private final ReviewClassifier classifier = new ReviewClassifier(Map.of("хорошо", 1.0), 0);
    private final List<Sentiment> saved = new ArrayList<>();

    @Test
    void savesAndReturnsClassification() throws ResultStore.SaveException {
        var useCase = new ClassifyReview(classifier, saved::add, 20);

        Sentiment actual = useCase.execute("Хорошо");

        assertEquals(Sentiment.POSITIVE, actual);
        assertEquals(List.of(Sentiment.POSITIVE), saved);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "1234567"})
    void rejectsInvalidTextWithoutSaving(String text) {
        var useCase = new ClassifyReview(classifier, saved::add, 6);

        assertThrows(IllegalArgumentException.class, () -> useCase.execute(text));

        assertTrue(saved.isEmpty());
    }

    @Test
    void acceptsTextAtTheLimit() throws ResultStore.SaveException {
        var useCase = new ClassifyReview(classifier, saved::add, 6);

        Sentiment actual = useCase.execute("Хорошо");

        assertEquals(Sentiment.POSITIVE, actual);
    }
}
