package com.erikthompson.newssearch.index;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.erikthompson.newssearch.model.Document;

public class InvertedIndex {

    /**
     * term -> (docId -> term frequency)
     */
    private final Map<String, Map<String, Integer>> index = new HashMap<>();

    /**
     * docId -> Document
     */
    private final Map<String, Document> documents = new HashMap<>();

    /**
     * Add a document and its tokens to the index.
     */
    public void add(Document document, List<String> tokens) {
        documents.put(document.getId(), document);

        // Count term frequencies for this document
        Map<String, Integer> termCounts = new HashMap<>();
        for (String token : tokens) {
            termCounts.put(token, termCounts.getOrDefault(token, 0) + 1);
        }

        // Update inverted index
        for (Map.Entry<String, Integer> entry : termCounts.entrySet()) {
            String term = entry.getKey();
            int freq = entry.getValue();

            index
                .computeIfAbsent(term, t -> new HashMap<>())
                .put(document.getId(), freq);
        }
    }

    /**
     * Get documents that contain a given term.
     */
    public Map<String, Integer> getPostings(String term) {
        return index.getOrDefault(term, Collections.emptyMap());
    }

    /**
     * Get a document by ID.
     */
    public Document getDocument(String docId) {
        return documents.get(docId);
    }

    /**
     * Total number of indexed documents.
     */
    public int getDocumentCount() {
        return documents.size();
    }

    /**
     * Document frequency for a term.
     */
    public int getDocumentFrequency(String term) {
        return index.getOrDefault(term, Collections.emptyMap()).size();
    }

    /**
     * Get all document IDs in the index.
     */
    public Set<String> getAllDocumentIds() {
        return new HashSet<>(documents.keySet());
    }
}
