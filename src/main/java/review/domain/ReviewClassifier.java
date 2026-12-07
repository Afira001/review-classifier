package review.domain;

import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

public final class ReviewClassifier {
    private static final Pattern WORD_SEPARATOR = Pattern.compile("[^\\p{L}\\p{N}]+");

    private final Map<String, Double> weights;
    private final double threshold;

    public ReviewClassifier(Map<String, Double> weights, double threshold) {
        this.weights = Map.copyOf(weights);
        this.threshold = threshold;
    }

    public Sentiment classify(String text) {
        double score = 0.0;
        for (String word : WORD_SEPARATOR.split(text.toLowerCase(Locale.ROOT))) {
            score += weights.getOrDefault(word, 0.0);
        }
        return score > threshold ? Sentiment.POSITIVE : Sentiment.NEGATIVE;
    }
}
