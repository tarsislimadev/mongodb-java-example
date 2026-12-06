# Copilot instructions

## Build and run

- The project targets Java 17 and uses Maven with the MongoDB synchronous driver 5.2.1.
- Compile with `mvn compile` or rebuild from scratch with `mvn clean compile`.
- Run the examples with:
  - `mvn exec:java -Dexec.mainClass=com.example.mongodb.MongoCrudExample`
  - `mvn exec:java -Dexec.mainClass=com.example.mongodb.MongoPojoExample`
- Both examples connect to MongoDB and write to `shop_db.products`. Set `MONGODB_URI` to select a server; otherwise the connection helper defaults to `mongodb://localhost:27017`. The examples are not idempotent and repeated runs can add duplicate sample documents.
- There are currently no test sources or configured test dependencies. Run the test phase with `mvn test`; when adding a test under `src/test/java`, run one class with `mvn -Dtest=YourTestClass test`.
- No lint or formatting command is configured in `pom.xml`.

## Architecture

- Runnable Java sources live in `src/main/java/com/example/mongodb`.
- `MongoExampleSupport` centralizes connection-string selection for both entry points. Keep database connection configuration consistent through this helper.
- `MongoCrudExample` uses `MongoCollection<Document>` and driver builders to demonstrate inserts, filtering, updates, aggregation, and deletion.
- `MongoPojoExample` creates a codec registry from the default registry plus an automatic `PojoCodecProvider`, then operates on `MongoCollection<Product>`. `Product` is the mutable POJO used by that mapping example.
- Both examples use the same `shop_db.products` collection, close their `MongoClient`, and the CRUD example also closes its cursor. Keep examples simple and runnable as independent `main` classes.
- Spring Data MongoDB appears only as a documented illustration in `README.md`; it is not a dependency of the Maven project.

## Conventions

- Keep runnable examples in package `com.example.mongodb` and use the shared URI helper rather than hard-coding a connection string in an entry point.
- Prefer MongoDB driver builders such as `Filters`, `Updates`, and `Aggregates` for query and update operations in examples.
- When adding a POJO-mapping example, register the POJO codec provider and provide the model shape required for automatic mapping (a no-argument constructor and JavaBean getters/setters).
- Document database writes and runtime configuration in `README.md`; example execution requires a reachable MongoDB instance.
