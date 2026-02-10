package com.erikthompson.newssearch.ranking;

import com.erikthompson.newssearch.model.Document;
import com.erikthompson.newssearch.model.Query;

/**
 * Computes a relevance score for a document given a query.
 */
public interface Ranker {

    /**
     * Returns a relevance score for the given document and query.
     *
     * @param document the indexed document
     * @param query    the parsed search query
     * @return relevance score (higher is better)
     */
    double score(Document document, Query query);
}
