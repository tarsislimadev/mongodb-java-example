package com.example.mongodb;

final class MongoExampleSupport {
    private static final String DEFAULT_URI = "mongodb://localhost:27017";

    private MongoExampleSupport() {
    }

    static String connectionString() {
        String uri = System.getenv("MONGODB_URI");
        return uri == null || uri.isBlank() ? DEFAULT_URI : uri;
    }
}
