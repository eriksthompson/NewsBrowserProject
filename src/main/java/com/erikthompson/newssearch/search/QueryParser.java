package com.erikthompson.newssearch.search;


import java.util.List;

import com.erikthompson.newssearch.index.Tokenizer;
import com.erikthompson.newssearch.model.Query;

public class QueryParser {

    private final Tokenizer tokenizer;

    public QueryParser(Tokenizer tokenizer) {
        this.tokenizer = tokenizer;
    }

    /**
     * Parse raw user input into a Query object.
     */
    public Query parse(String rawInput) {
        if (rawInput == null || rawInput.isBlank()) {
            return new Query("", List.of());
        }
        
        List<String> terms = tokenizer.tokenize(rawInput);
        System.out.println("QUERY TOKENS: " + terms);
        return new Query(rawInput, terms);
    }
}
