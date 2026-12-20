package com.lulski.aries.blog.config;

import org.testcontainers.mongodb.MongoDBContainer;

/**
 * Util class to setup testcontainer mongodb
 */
public class MongoDbContainerUtil {

    private static final MongoDBContainer MONGO_DB_CONTAINER = new MongoDBContainer("mongo:4.0.10");

    public static MongoDBContainer getMongoDbContainer() {
        return MONGO_DB_CONTAINER;
    }
}
