package com.example.mongodb;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Filters;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

public class MongoPojoExample {
    public static void main(String[] args) {
        CodecRegistry pojoRegistry = CodecRegistries.fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                CodecRegistries.fromProviders(PojoCodecProvider.builder().automatic(true).build())
        );

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString(MongoExampleSupport.connectionString()))
                .codecRegistry(pojoRegistry)
                .build();

        try (MongoClient client = MongoClients.create(settings)) {
            MongoCollection<Product> products = client
                    .getDatabase("shop_db")
                    .getCollection("products", Product.class);

            products.insertOne(new Product("HD-004", "USB-C Hub", 49.99));

            Product found = products.find(Filters.eq("sku", "HD-004")).first();
            if (found != null) {
                System.out.println(found.getName() + " - $" + found.getPrice());
            }
        }
    }
}
