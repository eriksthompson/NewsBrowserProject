package com.erikthompson.newssearch.index;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Tokenizer {

    // Minimal stopword list (expand later if needed)
    private static final Set<String> STOPWORDS = Set.of(
            "the", "a", "an", "and", "or", "but",
            "to", "of", "in", "on", "for", "with",
            "is", "are", "was", "were", "be",
            "by", "as", "at", "from", "that", "this"
    );

    /**
     * Tokenize free text into normalized terms.
     */
    public List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();

        if (text == null || text.isBlank()) {
            return tokens;
        }

        // Lowercase + split on non-letter characters
        String[] rawTokens = text
                .toLowerCase()
                .split("[^a-z]+");

        for (String token : rawTokens) {
            if (token.length() < 2) {
                continue; // drop very short noise
            }
            if (STOPWORDS.contains(token)) {
                continue;
            }
            tokens.add(token);
        }

        return tokens;
    }
}
