package com.erikthompson.newssearch.search;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.erikthompson.newssearch.index.InvertedIndex;
import com.erikthompson.newssearch.model.Document;
import com.erikthompson.newssearch.model.Query;
import com.erikthompson.newssearch.model.SearchResult;
import com.erikthompson.newssearch.ranking.Ranker;

public class SearchService {

    private final InvertedIndex index;
    private final Ranker ranker;

    public SearchService(InvertedIndex index, Ranker ranker) {
        this.index = index;
        this.ranker = ranker;
    }

    /**
     * Execute a search query and return ranked results.
     */
    public List<SearchResult> search(Query query) {
        List<SearchResult> results = new ArrayList<>();

        if (query == null || query.isEmpty()) {
            return results;
        }

        // Step 1: Collect candidate document IDs
        Set<String> candidateDocIds = collectCandidates(query);

        // Step 2: Score each candidate
        for (String docId : candidateDocIds) {
            Document document = index.getDocument(docId);
            if (document == null) {
                continue;
            }

            double score = ranker.score(document, query);
            //if (score > 0.0) {
                results.add(new SearchResult(document, score));
            //}
        }

        // Step 3: Sort by score (descending)
        results.sort(Comparator.comparing(SearchResult::getScore).reversed());

        return results;
    }

    /**
     * Collect documents that contain at least one query term.
     */
    private Set<String> collectCandidates(Query query) {
        Set<String> candidates = new HashSet<>();

        for (String term : query.getTerms()) {
            Map<String, Integer> postings = index.getPostings(term);
            candidates.addAll(postings.keySet());
        }

        return candidates;
    }
}
