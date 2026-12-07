package review.domain;

import java.util.Locale;

public enum Sentiment {
    POSITIVE,
    NEGATIVE;

    public String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
