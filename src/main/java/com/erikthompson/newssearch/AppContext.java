package com.erikthompson.newssearch;

import com.erikthompson.newssearch.search.QueryParser;
import com.erikthompson.newssearch.search.SearchService;

public class AppContext {

    private static SearchService searchService;
    private static QueryParser queryParser;

    public static void init(SearchService ss, QueryParser qp) {
        searchService = ss;
        queryParser = qp;
    }

    public static SearchService getSearchService() {
        return searchService;
    }

    public static QueryParser getQueryParser() {
        return queryParser;
    }
}
