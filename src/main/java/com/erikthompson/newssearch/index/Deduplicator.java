package com.erikthompson.newssearch.index;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HashSet;
import java.util.Set;

import com.erikthompson.newssearch.model.Document;

public class Deduplicator {

    private final Set<String> seenHashes = new HashSet<>();

    /**
     * Returns true if this document has already been seen.
     */
    public boolean isDuplicate(Document document) {
        String fingerprint = fingerprint(document);
        if (seenHashes.contains(fingerprint)) {
            return true;
        }
        seenHashes.add(fingerprint);
        return false;
    }

    /**
     * Creates a stable fingerprint for deduplication.
     */
    private String fingerprint(Document document) {
        String content =
                normalize(document.getTitle()) +
                normalize(document.getContent().substring(
                        0,
                        Math.min(document.getContent().length(), 500)
                ));

        return sha256(content);
    }

    private String normalize(String text) {
        return text
                .toLowerCase()
                .replaceAll("\\s+", " ")
                .trim();
    }

    private String sha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            return hex.toString();
        } catch (Exception e) {
            throw new RuntimeException("Hashing failed", e);
        }
    }
}
