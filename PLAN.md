# Development Plan

## Goal

Turn this repository into a small, runnable set of Java examples for MongoDB's official synchronous driver, with concise coverage of POJO mapping and Spring Data MongoDB.

## Scope and decisions

- Use Maven for the runnable project and MongoDB Java Sync Driver `5.2.1`, as shown in `PROMPT.md`.
- Keep the core examples dependency-light and runnable against a local MongoDB instance or a URI supplied through `MONGODB_URI`.
- Demonstrate `Document` CRUD operations and builder-based filters/updates/aggregation; use try-with-resources for cursors and close the client cleanly.
- Include a typed `Product` POJO example using `PojoCodecProvider`.
- Present Spring Data MongoDB as a concise repository-style example, clearly identifying its dependency and setup rather than mixing it into the core driver example.
- Do not add a web service, production deployment configuration, or unrelated domain features.

## Implementation steps

1. **Create the Maven project**
   - Add `pom.xml` with Java compiler settings and the MongoDB sync driver dependency.
   - Organize examples under the standard `src/main/java` layout, separating the CRUD and POJO entry points.
   - Ensure generated build artifacts are ignored.

2. **Implement the sync-driver examples**
   - Add the CRUD example covering inserts, filtered reads, updates, aggregation, and deletion.
   - Add the POJO codec example with a typed collection, codec registry, and a small `Product` class.
   - Read the connection string from `MONGODB_URI`, falling back to `mongodb://localhost:27017`.
   - Use a consistent sample database and collection and explain that running examples writes to MongoDB.

3. **Document Spring Data and usage**
   - Add a short Spring Data repository example and document its required Spring Data dependency and context.
   - Expand `README.md` with prerequisites, build/run commands, connection configuration, and a guide to each example.
   - Keep code snippets consistent with the runnable samples where applicable.

4. **Verify**
   - Build with Maven to check dependencies, compilation, and example code.
   - Review documented commands and configuration against the project files.
   - If a MongoDB server is available, run the examples against a disposable/local database; otherwise state that live database execution was not verified.

## Completion criteria

- The sync-driver examples compile from a clean Maven build.
- Users can identify how to configure the MongoDB URI and run each core example.
- The CRUD example uses driver builders for query/update operations and closes resources correctly.
- The POJO example demonstrates typed collection mapping through the POJO codec.
- The README distinguishes runnable core examples from the Spring Data illustration and discloses database write behavior.
