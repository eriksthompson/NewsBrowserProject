package com.erikthompson.newssearch.ui;

import java.util.List;

import com.erikthompson.newssearch.AppContext;
import com.erikthompson.newssearch.model.Query;
import com.erikthompson.newssearch.model.SearchResult;
import com.erikthompson.newssearch.search.QueryParser;
import com.erikthompson.newssearch.search.SearchService;

import javafx.application.Application;
import javafx.application.HostServices;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SearchApp extends Application {

    private SearchService searchService;
    private QueryParser queryParser;
    private HostServices hostServices;

    @Override
    public void start(Stage stage) {

        // --- Pull services from AppContext ---
        this.searchService = AppContext.getSearchService();
        this.queryParser = AppContext.getQueryParser();
        this.hostServices = getHostServices();

        if (searchService == null || queryParser == null) {
            throw new IllegalStateException(
                "AppContext not initialized. Did Main.main() run?"
            );
        }

        // --- UI Controls ---
        TextField searchField = new TextField();
        searchField.setPromptText("Search news articles...");

        Button searchButton = new Button("Search");

        VBox resultsBox = new VBox(10);
        resultsBox.setPadding(new Insets(10));

        ScrollPane scrollPane = new ScrollPane(resultsBox);
        scrollPane.setFitToWidth(true);

        // --- Events ---
        searchButton.setOnAction(e ->
            runSearch(searchField.getText(), resultsBox)
        );

        searchField.setOnAction(e ->
            runSearch(searchField.getText(), resultsBox)
        );

        // --- Layout ---
        VBox root = new VBox(10, searchField, searchButton, scrollPane);
        root.setPadding(new Insets(15));

        stage.setTitle("News Search Engine");
        stage.setScene(new Scene(root, 700, 550));
        stage.show();
    }

    private void runSearch(String input, VBox resultsBox) {
        resultsBox.getChildren().clear();

        if (input == null || input.isBlank()) {
            resultsBox.getChildren().add(new Label("Enter a search query."));
            return;
        }

        Query query = queryParser.parse(input);
        List<SearchResult> results = searchService.search(query);

        if (results.isEmpty()) {
            resultsBox.getChildren().add(new Label("No results found."));
            return;
        }

        for (SearchResult r : results) {
            Hyperlink titleLink = new Hyperlink(r.getDocument().getTitle());
            titleLink.setOnAction(e ->
                openInBrowser(r.getDocument().getUrl())
            );

            Label meta = new Label(
                "Score: " + String.format("%.3f", r.getScore()) +
                " | Source: " + r.getDocument().getSource()
            );

            VBox resultItem = new VBox(4, titleLink, meta);
            resultItem.setStyle(
                "-fx-padding: 8;" +
                "-fx-border-color: #dddddd;" +
                "-fx-border-radius: 4;"
            );

            resultsBox.getChildren().add(resultItem);
        }
    }

    private void openInBrowser(String url) {
        if (url == null || url.isBlank()) {
            return;
        }
        hostServices.showDocument(url);
    }
}
