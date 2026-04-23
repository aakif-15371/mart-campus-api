# Smart Campus API

A JAX-RS RESTful API for managing campus rooms, sensors, and sensor readings for the 5COSC022W Client-Server Architectures coursework.

## Technology Stack
- Java 17
- JAX-RS (Jersey)
- Grizzly HTTP Server
- Maven
- In-memory data structures only (`ConcurrentHashMap`, `CopyOnWriteArrayList`)

## API Base URL
`http://localhost:8080/api/v1/`

## Project Structure
- `Room` - campus room details and assigned sensor IDs
- `Sensor` - sensor metadata and current value
- `SensorReading` - historical reading records for a sensor
- `CampusDataStore` - singleton in-memory store
- `RoomResource` - `/rooms`
- `SensorResource` - `/sensors`
- `SensorReadingResource` - nested `/sensors/{sensorId}/readings`
- Exception mappers and logging filter for error handling and observability

## How to Build and Run
### NetBeans
1. Open the project in NetBeans as a Maven project.
2. Make sure JDK 17 is selected.
3. Clean and Build the project.
4. Run `Main.java` or run the Maven project.

### Command Line
```bash
mvn clean package
mvn exec:java
```

When the server starts, use:
`http://localhost:8080/api/v1/`

## Sample curl Commands
### 1. Discovery endpoint
```bash
curl -X GET http://localhost:8080/api/v1/
```

### 2. Create a room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{"id":"LIB-301","name":"Library Quiet Study","capacity":60}'
```

### 3. List rooms
```bash
curl -X GET http://localhost:8080/api/v1/rooms
```

### 4. Create a sensor linked to a room
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{"id":"CO2-001","type":"CO2","status":"ACTIVE","currentValue":0.0,"roomId":"LIB-301"}'
```

### 5. Filter sensors by type
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=CO2"
```

### 6. Add a reading to a sensor
```bash
curl -X POST http://localhost:8080/api/v1/sensors/CO2-001/readings \
  -H "Content-Type: application/json" \
  -d '{"value":412.5,"timestamp":1713868800000}'
```

### 7. Get reading history for a sensor
```bash
curl -X GET http://localhost:8080/api/v1/sensors/CO2-001/readings
```

### 8. Attempt to delete a room with sensors assigned (should return 409)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

## Report Answers

### Part 1.1 - Default lifecycle of a JAX-RS resource class
By default, JAX-RS resource classes are typically request-scoped, meaning a new resource instance is created for each incoming request. This reduces shared-state problems in resource classes. However, my application uses a singleton `CampusDataStore` to hold data in memory across requests. Because many requests may access it at the same time, I used thread-safe collections such as `ConcurrentHashMap` and `CopyOnWriteArrayList` to reduce race conditions and accidental data loss.

### Part 1.2 - Why hypermedia is valuable
Hypermedia helps client developers discover available resources and navigation paths directly from API responses instead of relying only on static documentation. This makes the API easier to explore, reduces guesswork for clients, and supports better evolvability because links can guide the client to the next valid action.

### Part 2.1 - Returning IDs only vs full room objects
Returning only IDs uses less bandwidth and can be faster for very large responses, but it forces clients to make more follow-up requests to get full details. Returning full room objects is more convenient for clients because they get useful metadata immediately, though it increases response size. For this coursework, returning full room objects is more practical and user friendly.

### Part 2.2 - Is DELETE idempotent?
Yes. In this implementation, deleting an existing empty room removes it once. Repeating the same DELETE request does not create a new side effect. After the first successful deletion, the room no longer exists, so later requests return a not found response. The final system state stays the same, so the operation is idempotent.

### Part 3.1 - What happens if the client sends the wrong media type?
The POST methods use `@Consumes(MediaType.APPLICATION_JSON)`. If a client sends a different content type such as `text/plain` or `application/xml`, Jersey treats it as an unsupported media type for that method and rejects the request. This protects the API from attempting to parse unsupported payload formats.

### Part 3.2 - Why query parameters are better for filtering
A query parameter such as `/sensors?type=CO2` is better for filtering because it expresses an optional search constraint over a collection resource. It keeps the main resource path stable and makes it easy to combine multiple filters later. A path like `/sensors/type/CO2` looks more like a separate resource hierarchy rather than a flexible collection search.

### Part 4.1 - Benefits of the sub-resource locator pattern
The sub-resource locator pattern keeps nested logic in dedicated classes, which makes the API easier to understand, test, and maintain. Instead of putting every nested route in one large controller, the design delegates reading-history behavior to `SensorReadingResource`. This improves separation of concerns and reduces code complexity as the API grows.

### Part 4.2 - Historical data consistency
Whenever a new sensor reading is posted, the reading is appended to that sensor's history and the parent sensor's `currentValue` is updated immediately. This ensures the API stays internally consistent because the current sensor state always reflects the latest reading.

### Part 5.2 - Why 422 is better than 404 here
HTTP 422 is often more accurate when the request body itself is valid JSON but contains a semantic problem, such as a `roomId` that does not exist. A 404 usually refers to a missing resource in the request URL, while 422 better describes a valid request that cannot be processed because a referenced dependency is invalid.

### Part 5.4 - Why stack traces should not be exposed
Exposing raw Java stack traces leaks internal implementation details such as package names, class names, file structure, server behavior, and sometimes library versions. Attackers can use this information to learn about the system and plan targeted attacks against known weaknesses. Returning a controlled generic 500 response is safer.

### Part 5.5 - Why use filters for logging
Filters are better for cross-cutting concerns like logging because they apply automatically to many endpoints in one place. This avoids repeating `Logger.info()` in every resource method, keeps business logic cleaner, and makes the logging behavior easier to maintain and update consistently.

## Notes for Submission
- Replace the placeholder admin email in `DiscoveryResource` with your own university email.
- Record your own video demonstration in Postman.
- Push the project to a **public GitHub repository**.
- Keep the README on GitHub and use it as the report section.
