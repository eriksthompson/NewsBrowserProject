package com.erikthompson.newssearch.ranking;

import java.util.Map;

import com.erikthompson.newssearch.index.InvertedIndex;
import com.erikthompson.newssearch.model.Document;
import com.erikthompson.newssearch.model.Query;

public class TfIdfRanker implements Ranker {

    private final InvertedIndex index;

    public TfIdfRanker(InvertedIndex index) {
        this.index = index;
    }

    @Override
    public double score(Document document, Query query) {
        double score = 0.0;

        int totalDocs = index.getDocumentCount();
        if (totalDocs == 0) {
            return 0.0;
        }

        for (String term : query.getTerms()) {
            Map<String, Integer> postings = index.getPostings(term);
            if (postings.isEmpty()) {
                continue;
            }

            Integer tf = postings.get(document.getId());
            if (tf == null) {
                continue;
            }

            int df = index.getDocumentFrequency(term);
            if (df == 0) {
                continue;
            }

            double idf = Math.log((double) totalDocs / df);
            score += tf * idf;
        }

        return score;
    }
}
