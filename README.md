# Fabrick Interview Exercise - Asteroid Paths

This project is a Spring Boot (WebFlux) application implementing the "Task 1 - Asteroids Path" from the Fabrick interview exercise.

The application exposes a non-blocking REST API that, given an asteroid id, describes its path across the Solar System by aggregating data from the official NASA NeoWs (Near Earth Object Web Service).

---

## Features

- **Reactive / Non-blocking stack** using Spring WebFlux and Reactor.
- **Integration with NASA NeoWs** (Neo - Lookup API) via `WebClient`.
- **Asteroid path computation**:
  - Given a sequence of close approaches (date + orbiting body),
  - Groups consecutive visits to the same planet,
  - Produces segments of the form:
    - `fromPlanet`, `toPlanet`, `fromDate`, `toDate`.
- **Optional date range filtering** (`fromDate` / `toDate`) with sensible defaults.
- **Global error handling** for invalid input, NASA errors, and not-found asteroids.
- **Local in-memory cache** (Spring Cache) on NASA lookup calls to reduce external calls.
- **Unit and web layer tests** using JUnit 5, Reactor Test and Spring Boot test support.
- **Raw close approaches endpoint** to inspect the original NASA NeoWs data before aggregation.
- **Pagination and filtering enhancements** on the main paths endpoint (page/size and optional planet filter).
- **Airports and stations proximity APIs** using the Aviation Weather Center (AWC) Open API.

---

## Technology Stack

- Java **21**
- Spring Boot **3.5.x**
- Spring WebFlux
- Spring Cache (simple in-memory cache via `ConcurrentMapCacheManager`)
- Reactor (Project Reactor)
- JUnit 5 + Reactor Test + Mockito
- Maven

---

## Project Structure (high level)

- `src/main/java/com/vacazarotto/fabrick/demo`
  - `DemoApplication` – Spring Boot entry point, enables caching and registers mappers.
  - `config/WebClientConfig` – configures the `WebClient` used to call NASA and AWC APIs and injects the API key and base URLs.
  - `asteroids/`
    - `api/` – DTOs exposed by the REST API (`AsteroidPathResponse`, `AsteroidPathRequest/Segment`, ...).
    - `domain/` – Domain model (`Planet`, `CloseApproach`).
    - `nasa/` – Integration layer with NASA (client, properties, mapping, exceptions).
    - `service/` – Core business logic (`AsteroidPathService`).
    - `web/` – REST controller and global exception handler.
  - `airports/`
    - `api/` – DTOs exposed by the REST API (`AirportResponse`, `StationResponse`).
    - `awc/` – Integration layer with Aviation Weather Center (`AwcClient` and integration DTOs).
    - `service/` – Core business logic for proximity search (`AirportStationService`).
    - `web/` – REST controller exposing airports/stations endpoints.
- `src/test/java/...`
  - `DemoApplicationTests` – basic context load test.
  - `asteroids/service/AsteroidPathServiceTest` – tests the path building logic.
  - `asteroids/web/AsteroidPathControllerTest` – tests the REST endpoint with `WebTestClient`.
  - `airports/service/AirportStationServiceTest` – tests bounding box logic and mapping from AWC responses.

---

## NASA and AWC Configuration

The application calls the NASA NeoWs Lookup API and the Aviation Weather Center Open API using base URLs and API keys/base configuration.

Configuration properties (in `application.properties`):

```properties
nasa.neows.base-url=https://api.nasa.gov/neo/rest/v1
nasa.neows.api-key=YOUR_NASA_API_KEY
awc.base-url=https://aviationweather.gov/api
spring.cache.type=simple
```

- `YOUR_NASA_API_KEY` must be replaced with a valid NASA API key.
- For local testing, you *can* use `DEMO_KEY`, but it has strict rate limits.

The `WebClientConfig` automatically appends `api_key` as a query parameter to every NASA request and configures a dedicated `WebClient` for the AWC APIs.

---

## REST API

### Endpoint – Asteroid paths (aggregated)

```http
GET /api/fabrick/v1.0/asteroids/{asteroidId}/paths?fromDate={fromDate}&toDate={toDate}&planet={planet}&page={page}&size={size}
```

- `asteroidId` (**required**) – the Asteroid SPK-ID (NeoWs id).
- `fromDate` (**optional**, ISO `YYYY-MM-DD`)
- `toDate` (**optional**, ISO `YYYY-MM-DD`)
- `planet` (**optional**) – filters close approaches to a specific orbiting body (e.g. `EARTH`, `JUPITER`) **before** building the paths.
- `page` (**optional**, default `0`) – zero-based page index for the resulting path segments.
- `size` (**optional**, default `50`) – maximum number of segments returned in a single page.

#### Default values

- If `toDate` is not provided, it defaults to **today** (`LocalDate.now()`).
- If `fromDate` is not provided, it defaults to `toDate - 100 years`.
- If `page` is not provided, it defaults to `0`.
- If `size` is not provided, it defaults to `50`.

Only close approaches whose dates are within `[fromDate, toDate]` (inclusive) are considered.  
If `planet` is provided, only approaches whose orbiting body matches the given planet are used in the path computation.

#### Response body (example)

```json
{
  "asteroidId": "3542519",
  "page": 0,
  "size": 2,
  "totalElements": 5,
  "totalPages": 3,
  "paths": [
    {
      "fromPlanet": "JUPITER",
      "toPlanet": "EARTH",
      "fromDate": "1917-04-30",
      "toDate": "1930-06-01"
    },
    {
      "fromPlanet": "EARTH",
      "toPlanet": "JUPITER",
      "fromDate": "1930-06-01",
      "toDate": "1950-08-07"
    }
  ]
}
```

Each element of `paths` represents a continuous segment where the asteroid moves from `fromPlanet` to `toPlanet`. Consecutive close approaches on the same planet are collapsed into a single segment.

### Endpoint – Raw close approaches (new)

This endpoint exposes the raw list of close approaches returned by NASA (optionally filtered), without aggregating them into paths.  
It is useful for debugging, validation, or UI experiments.

```http
GET /api/fabrick/v1.0/asteroids/{asteroidId}/approaches?fromDate={fromDate}&toDate={toDate}&planet={planet}&page={page}&size={size}
```

- Parameters behave like in the paths endpoint:
  - `fromDate` / `toDate` – date range filter.
  - `planet` – optional filter by orbiting body.
  - `page` / `size` – pagination of the raw close approaches.

Example response:

```json
{
  "asteroidId": "3542519",
  "page": 0,
  "size": 3,
  "totalElements": 12,
  "totalPages": 4,
  "approaches": [
    {
      "date": "1917-04-30",
      "orbitingBody": "JUPITER",
      "relativeVelocityKmPerSec": "15.23",
      "missDistanceKm": "123456.78"
    }
  ]
}
```

---

### Airports and observation stations proximity

These endpoints use the Aviation Weather Center Open API to find nearby airports and stations based on ICAO codes and a bounding box modifier.

#### Find closest stations for an airport

```http
GET /api/fabrick/v1.0/airports/{airportId}/stations?closestBy={value}
```

- `airportId` (**required**) – ICAO airport code (e.g. `KDEN`).
- `closestBy` (**optional**, default `0.0`) – bounding box modifier in degrees.

Given an airport at (`lat`, `lon`) and `closestBy = d`, the bounding box is:

- `minLat = lat - d`
- `maxLat = lat + d`
- `minLon = lon - d`
- `maxLon = lon + d`

These values are passed to AWC as the `bbox` parameter. Negative values of `closestBy` are treated as `0.0`.

Example response:

```json
[
  {
    "id": "KAFF",
    "site": "Air Force Academy Arfld",
    "state": "CO",
    "country": "US",
    "latitude": 38.971,
    "longitude": -104.816,
    "elevation": 2003.0
  }
]
```

#### Find closest airports for a station

```http
GET /api/fabrick/v1.0/stations/{stationId}/airports?closestBy={value}
```

- `stationId` (**required**) – ICAO station code.
- `closestBy` (**optional**, default `0.0`) – bounding box modifier in degrees (same rule as above).

Example response:

```json
[
  {
    "id": "KDEN",
    "name": "DENVER/DENVER_INTL",
    "state": "CO",
    "country": "US",
    "latitude": 39.8617,
    "longitude": -104.6732,
    "elevation": 1656.6
  }
]
```

High-level behavior:

1. For `/airports/{airportId}/stations`:
   - Fetch airport info by ICAO from AWC.
   - Use its latitude/longitude and `closestBy` to compute the bounding box.
   - Query AWC for stations inside that bounding box.
   - Map results to `StationResponse`.

2. For `/stations/{stationId}/airports`:
   - Fetch station info by ICAO from AWC.
   - Use its latitude/longitude and `closestBy` to compute the bounding box.
   - Query AWC for airports inside that bounding box.
   - Map results to `AirportResponse`.

---

## Error responses

Errors are returned as a JSON body with a consistent structure, for example:

```json
{
  "timestamp": "2025-11-17T17:39:37.587276Z",
  "status": 400,
  "error": "Bad Request",
  "message": "fromDate must be before or equal to toDate",
  "path": "/api/fabrick/v1.0/asteroids/123/paths"
}
```

Main error scenarios:

- **400 Bad Request** – invalid date range (e.g. `fromDate > toDate`) or malformed input.
- **404 Not Found** – asteroid not found on NASA NeoWs.
- **502 Bad Gateway** – problems calling NASA (errors other than 404).
- **500 Internal Server Error** – unexpected errors.

---

## Caching

The NASA lookup call is cached using Spring Cache:

- Annotation on the client:

  ```java
  @Cacheable(cacheNames = "asteroids", key = "#asteroidId")
  public Mono<NasaNeoLookupResponse> getAsteroid(String asteroidId) { /* ... */ }
  ```

- Cache is enabled via:

  ```java
  @SpringBootApplication
  @EnableCaching
  public class DemoApplication { /* ... */ }
  ```

The AWC integration also leverages in-memory caching on some lookup calls (e.g. by ICAO).

Effects:

- First request for a given `asteroidId` (or ICAO id) calls the external API and caches the response.
- Subsequent requests for the same id reuse the cached result while the application is running.
- Default cache implementation is in-memory (`ConcurrentMapCacheManager`), which is sufficient for the exercise.

---

## Running the Application

### Prerequisites

- JDK **21** (or compatible runtime, e.g. OpenJDK 21+)
- Maven 3.9+

### Build

From the project root:

```bash
mvn clean package
```

### Run (via Maven)

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080` by default.

If you want to silence certain Java 21+ native access warnings (Netty), you can run with:

```bash
mvn spring-boot:run -Dspring-boot.run.jvmArguments="--enable-native-access=ALL-UNNAMED"
```

### Run (via jar)

After `mvn package`, run:

```bash
java -jar target/demo-0.0.1-SNAPSHOT.jar
```

Optionally with native access enabled:

```bash
java --enable-native-access=ALL-UNNAMED -jar target/demo-0.0.1-SNAPSHOT.jar
```

---

## Testing

Run the full test suite with:

```bash
mvn test
```

Test coverage includes:

- `DemoApplicationTests` – context startup.
- `AsteroidPathServiceTest` –
  - Path building from a sequence of close approaches.
  - Skipping consecutive visits to the same planet.
  - Edge cases (single approach → no segments).
  - Validation of date ranges (`fromDate` after `toDate`).
  - Filtering by planet before building paths.
  - Pagination of segments.
- `AsteroidPathControllerTest` –
  - REST endpoint with explicit `fromDate` / `toDate`.
  - REST endpoint with default dates (no query params).
  - New raw approaches endpoint.
  - Paths endpoint with planet filter and pagination.
- `AirportStationServiceTest` –
  - Bounding box logic.
  - Mapping from AWC responses to API DTOs using a mocked `AwcClient`.

---

## Using the API from Postman

A Postman collection is provided in the project root: `postman_collection.json`.

To use it:

1. Open Postman.
2. Click **Import** and select `postman_collection.json`.
3. Edit collection variables if needed:
   - `baseUrl` – default `http://localhost:8080`.
   - `asteroidId` – set to a valid NeoWs asteroid id.
   - `fromDate`, `toDate` – optional test values.
   - `airportId` / `stationId` – optional variables for the airports/stations requests.
4. Run one of the requests:
   - **Get asteroid paths (default dates)**
   - **Get asteroid paths (with fromDate/toDate)**
   - **Get asteroid raw approaches (default dates)**
   - **Get asteroid raw approaches (with filters and pagination)**
   - **Get stations by airport (closestBy)**
   - **Get airports by station (closestBy)**

Make sure the application is running before sending requests.

---

## Notes and Limitations

- The external NASA API may enforce rate limits, especially when using `DEMO_KEY`.
- The AWC API may also enforce rate limits and availability constraints.
- This project does not persist data to an external database; all caching is in-memory.
- Time range logic assumes dates in ISO format (`YYYY-MM-DD`).

---

## Possible Improvements

- Add a more sophisticated cache (e.g. Caffeine) with TTL and size limits.
- Add integration tests hitting the real NASA and AWC sandbox (behind a profile).
- Add metrics on cache hits/misses and external calls.
- Persist results to an embedded database (H2) for historical analysis.
