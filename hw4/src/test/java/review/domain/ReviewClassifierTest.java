package review.domain;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReviewClassifierTest {
    @ParameterizedTest
    @CsvSource({
            "ОТЛИЧНО!, POSITIVE",
            "Плохо, NEGATIVE",
            "Отлично плохо, NEGATIVE",
            "Неизвестное слово, NEGATIVE"
    })
    void classifiesBySumOfWeights(String text, Sentiment expected) {
        var classifier = new ReviewClassifier(Map.of("отлично", 2.0, "плохо", -2.0), 0);

        Sentiment actual = classifier.classify(text);

        assertEquals(expected, actual);
    }

    @Test
    void usesConfiguredThreshold() {
        var classifier = new ReviewClassifier(Map.of("отлично", 2.0), 2.0);

        Sentiment actual = classifier.classify("Отлично");

        assertEquals(Sentiment.NEGATIVE, actual);
    }
}
