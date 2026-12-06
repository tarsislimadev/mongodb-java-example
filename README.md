# MongoDB Examples in Java

Small Java examples using the official MongoDB synchronous driver. The runnable
examples use Maven and target Java 17 or newer.

## Prerequisites

- JDK 17+
- Maven
- A MongoDB server, local or hosted

The examples use the `shop_db` database and `products` collection. They write
sample documents: the CRUD example inserts products, updates the keyboard, and
deletes one mouse; the POJO example inserts a USB-C hub. Repeated runs can add
duplicate sample documents.

## Configure and run

Set `MONGODB_URI` to use a non-default server. If it is unset or blank, the
examples connect to `mongodb://localhost:27017`.

```sh
export MONGODB_URI='mongodb://localhost:27017'
mvn compile
mvn exec:java -Dexec.mainClass=com.example.mongodb.MongoCrudExample
mvn exec:java -Dexec.mainClass=com.example.mongodb.MongoPojoExample
```

The URI can include credentials and connection options supported by the MongoDB
driver. Keep credentials out of source control.

## Examples

- `MongoCrudExample` demonstrates `Document` inserts, a builder-based filtered
  read, an update, an aggregation, and a delete.
- `MongoPojoExample` uses a `PojoCodecProvider` codec registry to read and write
  a typed `Product` collection.

Both use try-with-resources to close the `MongoClient`; the CRUD example also
closes its cursor.

## Spring Data MongoDB

This repository's Maven project is for the synchronous-driver examples above;
the Spring Data snippet below is an illustration, not part of that build. In a
Spring Boot application, add the managed dependency:

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-mongodb</artifactId>
</dependency>
```

Configure `spring.data.mongodb.uri` in that application's configuration, then
declare a document and repository:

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

Spring Data creates and injects the repository when used in a configured Spring
application context.

## License

[MIT](./LICENSE)
