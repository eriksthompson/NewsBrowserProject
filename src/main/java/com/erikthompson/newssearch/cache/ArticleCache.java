package com.erikthompson.newssearch.cache;

import com.erikthompson.newssearch.model.Article;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.time.Instant;

import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;

public class ArticleCache {

    private static final Gson gson = new GsonBuilder()
        .registerTypeAdapter(Instant.class, new InstantTypeAdapter())
        .create();

    private static final Type LIST_TYPE =
            new TypeToken<List<Article>>() {}.getType();

    public static void save(Path path, List<Article> articles) {
        try {
            Files.createDirectories(path.getParent());
            Files.writeString(path, gson.toJson(articles));
        } catch (IOException e) {
            System.err.println("Failed to save cache: " + path);
        }
    }

    public static List<Article> load(Path path) {
        if (!Files.exists(path)) {
            return Collections.emptyList();
        }

        try {
            String json = Files.readString(path);

            if (json == null || json.isBlank()) {
                return Collections.emptyList();
            }

            List<Article> articles = gson.fromJson(json, LIST_TYPE);

            return articles != null ? articles : Collections.emptyList();

        } catch (Exception e) {
            System.err.println("Failed to load cache: " + path);
            return Collections.emptyList();
        }
    }
}