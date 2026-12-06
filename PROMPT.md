Here are practical MongoDB examples in Java using the official MongoDB Java Sync Driver (`mongodb-driver-sync`, v5.x), plus a quick look at POJO mapping and Spring Data MongoDB.

### 1. Dependency Setup

Maven (`pom.xml`)

```xml
<dependency>
    <groupId>org.mongodb</groupId>
    <artifactId>mongodb-driver-sync</artifactId>
    <version>5.2.1</version>
</dependency>

```

Gradle (`build.gradle`)

```groovy
implementation 'org.mongodb:mongodb-driver-sync:5.2.1'

```

---

### 2. Core CRUD Operations (`Document` & Builders)

Using `MongoClients.create(...)` in a `try-with-resources` block ensures the client closes cleanly when your app or script finishes. Use `Filters`, `Updates`, and `Aggregates` builders rather than hand-writing raw JSON strings whenever possible.

```java
import com.mongodb.client.*;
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
        String uri = System.getenv().getOrDefault("MONGODB_URI", "mongodb://localhost:27017");

        try (MongoClient mongoClient = MongoClients.create(uri)) {
            MongoDatabase database = mongoClient.getDatabase("shop_db");
            MongoCollection<Document> products = database.getCollection("products");

            // 1. INSERT (single & batch)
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

            // 2. READ (query with Filters)
            Bson affordablePeripherals = Filters.and(
                    Filters.eq("category", "peripherals"),
                    Filters.lte("price", 150.0)
            );

            try (MongoCursor<Document> cursor = products.find(affordablePeripherals).iterator()) {
                while (cursor.hasNext()) {
                    System.out.println("Found: " + cursor.next().toJson());
                }
            }

            // 3. UPDATE (increment stock, set field, update matching docs)
            Bson filterBySku = Filters.eq("sku", "KB-001");
            Bson updateOps = Updates.combine(
                    Updates.inc("stock", -3),
                    Updates.set("featured", true)
            );
            UpdateResult updateResult = products.updateOne(filterBySku, updateOps);
            System.out.println("Matched: " + updateResult.getMatchedCount()
                    + ", Modified: " + updateResult.getModifiedCount());

            // 4. AGGREGATE (average price per category)
            List<Bson> pipeline = List.of(
                    Aggregates.group("$category",
                            com.mongodb.client.model.Accumulators.avg("avgPrice", "$price"),
                            com.mongodb.client.model.Accumulators.sum("totalStock", "$stock"))
            );
            products.aggregate(pipeline).forEach(doc -> System.out.println("Summary: " + doc.toJson()));

            // 5. DELETE
            DeleteResult deleteResult = products.deleteOne(Filters.eq("sku", "MS-002"));
            System.out.println("Deleted count: " + deleteResult.getDeletedCount());
        }
    }
}

```

---

### 3. Working with Java Objects (POJO Codec)

Instead of passing `Document` maps around your domain code, configure a `PojoCodecProvider` so `MongoCollection<Product>` maps directly to Java classes/records.

```java
import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.*;
import com.mongodb.client.model.Filters;
import org.bson.codecs.configuration.CodecRegistries;
import org.bson.codecs.configuration.CodecRegistry;
import org.bson.codecs.pojo.PojoCodecProvider;

public class MongoPojoExample {

    public static class Product {
        private String sku;
        private String name;
        private double price;

        public Product() {}

        public Product(String sku, String name, double price) {
            this.sku = sku;
            this.name = name;
            this.price = price;
        }

        public String getSku() { return sku; }
        public void setSku(String sku) { this.sku = sku; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }

    public static void main(String[] args) {
        CodecRegistry pojoRegistry = CodecRegistries.fromRegistries(
                MongoClientSettings.getDefaultCodecRegistry(),
                CodecRegistries.fromProviders(PojoCodecProvider.builder().automatic(true).build())
        );

        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(new ConnectionString("mongodb://localhost:27017"))
                .codecRegistry(pojoRegistry)
                .build();

        try (MongoClient client = MongoClients.create(settings)) {
            MongoCollection<Product> collection = client
                    .getDatabase("shop_db")
                    .getCollection("products", Product.class);

            collection.insertOne(new Product("HD-004", "USB-C Hub", 49.99));

            Product found = collection.find(Filters.eq("sku", "HD-004")).first();
            if (found != null) {
                System.out.println(found.getName() + " - $" + found.getPrice());
            }
        }
    }
}

```

---

### 4. Spring Data MongoDB (Repository Style)

If you use Spring Boot, `spring-boot-starter-data-mongodb` lets you declare CRUD and derived queries with minimal boilerplate:

```java
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

@Document(collection = "products")
record ProductDoc(@Id String id, String sku, String name, String category, double price) {}

interface ProductRepository extends MongoRepository<ProductDoc, String> {
    List<ProductDoc> findByCategoryAndPriceLessThanEqual(String category, double maxPrice);
}

```

---

### Key Practical Tips

* Reuse `MongoClient`: Treat `MongoClient` as a thread-safe application-wide singleton/bean—do not create and destroy it on every HTTP request.
* Index queried fields: Create indexes (e.g., `products.createIndex(Indexes.ascending("sku"))`) on fields used frequently in `find()`, sort, or filter predicates.
* Use `Bson` builders: `Filters`, `Updates`, `Projections`, and `Sorts` catch typos at compile time and avoid escaping issues compared to raw JSON strings.
