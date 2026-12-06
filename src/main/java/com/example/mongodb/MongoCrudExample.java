package com.example.mongodb;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoCursor;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Accumulators;
import com.mongodb.client.model.Aggregates;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.InsertOneResult;
import com.mongodb.client.result.UpdateResult;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.List;

public class MongoCrudExample {
    public static void main(String[] args) {
        try (MongoClient mongoClient = MongoClients.create(MongoExampleSupport.connectionString())) {
            MongoDatabase database = mongoClient.getDatabase("shop_db");
            MongoCollection<Document> products = database.getCollection("products");

            Document keyboard = new Document("sku", "KB-001")
                    .append("name", "Mechanical Keyboard")
                    .append("category", "peripherals")
                    .append("price", 129.99)
                    .append("stock", 25)
                    .append("tags", List.of("wireless", "tactile"));

            InsertOneResult inserted = products.insertOne(keyboard);
            System.out.println("Inserted _id: " + inserted.getInsertedId());

            products.insertMany(List.of(
                    new Document("sku", "MS-002")
                            .append("name", "Ergonomic Mouse")
                            .append("category", "peripherals")
                            .append("price", 79.50)
                            .append("stock", 40),
                    new Document("sku", "MN-003")
                            .append("name", "27-inch Monitor")
                            .append("category", "displays")
                            .append("price", 299.00)
                            .append("stock", 10)
            ));

            Bson affordablePeripherals = Filters.and(
                    Filters.eq("category", "peripherals"),
                    Filters.lte("price", 150.0)
            );
            try (MongoCursor<Document> cursor = products.find(affordablePeripherals).iterator()) {
                while (cursor.hasNext()) {
                    System.out.println("Found: " + cursor.next().toJson());
                }
            }

            Bson filterBySku = Filters.eq("sku", "KB-001");
            Bson updateOps = Updates.combine(
                    Updates.inc("stock", -3),
                    Updates.set("featured", true)
            );
            UpdateResult updateResult = products.updateOne(filterBySku, updateOps);
            System.out.println("Matched: " + updateResult.getMatchedCount()
                    + ", Modified: " + updateResult.getModifiedCount());

            List<Bson> pipeline = List.of(
                    Aggregates.group("$category",
                            Accumulators.avg("avgPrice", "$price"),
                            Accumulators.sum("totalStock", "$stock"))
            );
            products.aggregate(pipeline).forEach(
                    summary -> System.out.println("Summary: " + summary.toJson()));

            DeleteResult deleteResult = products.deleteOne(Filters.eq("sku", "MS-002"));
            System.out.println("Deleted count: " + deleteResult.getDeletedCount());
        }
    }
}
