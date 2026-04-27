# Travel Booking Backend System

A high-scale backend system for travel booking built using **Java 17**, **Spring Boot**, **PostgreSQL**, and **Redis**. It demonstrates Clean / Hexagonal Architecture, Adapter patterns, caching strategies, strict state machines, and Event-Driven asynchronous flows.

## Core Features & Architecture

1. **Clean / Hexagonal Architecture**: Code is split strictly into Domain, Application, Infrastructure, and Presentation layers. The domain remains completely framework-agnostic.
2. **Adapter Pattern**: The system integrates with external flight providers via an interface (`FlightProviderPort`). We provide a `MockFlightProviderAdapter` for local testing and a `RealGDSFlightProviderAdapter` that uses Spring's `RestClient` to connect to a real Global Distribution System API.
3. **Cache-Aside Strategy**: To minimize external API calls, flight searches are cached in Redis using Spring's `@Cacheable`. The cache has a 10-minute TTL. Stale data during high-volume booking is gracefully handled by enforcing strict state checks during the final booking process.
4. **State Integrity**: A strict Domain-Driven Design (DDD) approach ensures the `Booking` entity manages its own lifecycle. A booking can only move from `PENDING` to `CONFIRMED`. Invalid state transitions throw a `DomainException`. Optimistic Locking (`@Version`) prevents concurrent double-booking.
5. **Asynchronous Flow**: When a payment is processed successfully, the service publishes a `PaymentSuccessEvent`. The `NotificationEventListener` captures this event asynchronously (`@Async`) to send emails/SMS without blocking the user's booking HTTP request.

## Prerequisites

- **Java 17+**
- **Maven**
- **PostgreSQL** (running on `localhost:5432`)
- **Redis** (running on `localhost:6379`)

Ensure PostgreSQL has a database named `travel_db` and user credentials match what is in `src/main/resources/application.yaml`.

## Running the Application

1. Start your local Postgres and Redis servers.
2. Run the application using Maven:
   ```bash
   ./mvnw spring-boot:run
   ```
   The application will start on `http://localhost:8080`.

## Configuration (application.yaml)

You can toggle between the Mock provider and the Real GDS API via the `flight.provider` property:

```yaml
flight:
  provider: mock # Switch to 'real' to use the RestClient adapter
```

When set to `real`, you can configure the GDS API URL and Key:
```yaml
gds:
  api:
    base-url: "https://api.mock-gds.com/v1"
    key: "your-api-key"
```

## API Testing via Postman

Here are the curl commands which you can easily import into Postman to test the flow. Since we are using `flight.provider: mock`, the system will generate dummy data for you.

### 1. Search for Flights

**Request:**
```bash
curl -X GET 'http://localhost:8080/api/v1/flights/search?origin=JFK&destination=LHR&date=2023-12-01'
```

**Response (Mock Data Example):**
```json
[
    {
        "flightId": "b1b88e1a-4d29-4e78-9e5c-1b7f0f6f0c6d",
        "airline": "MockAir",
        "departureAirport": "JFK",
        "arrivalAirport": "LHR",
        "departureTime": "2023-12-01T10:00:00",
        "arrivalTime": "2023-12-01T12:30:00",
        "price": 150.0,
        "availableSeats": 50
    }
]
```
*(Note: If you run this exact search again within 10 minutes, you will see it hits the Redis Cache instantly without printing the "Cache miss" log in your application console!)*

### 2. Create a Booking (PENDING State)

Copy the `flightId` from the search response and use it below.

**Request:**
```bash
curl -X POST 'http://localhost:8080/api/v1/bookings' \
-H 'Content-Type: application/json' \
-d '{
    "customerId": "cust-12345",
    "flightId": "b1b88e1a-4d29-4e78-9e5c-1b7f0f6f0c6d"
}'
```

**Response:**
```json
{
    "bookingId": "c4d7285a-8e2b-4d43-a621-0a6d9006de5e",
    "customerId": "cust-12345",
    "flightId": "b1b88e1a-4d29-4e78-9e5c-1b7f0f6f0c6d",
    "status": "PENDING",
    "totalPrice": 150.0,
    "bookingDate": "2023-11-20T14:30:00"
}
```

### 3. Process Payment (CONFIRMED State + Async Event)

Take the `bookingId` from the previous step.

**Request:**
```bash
curl -X POST 'http://localhost:8080/api/v1/bookings/c4d7285a-8e2b-4d43-a621-0a6d9006de5e/payment'
```

**Response:**
```json
{
    "bookingId": "c4d7285a-8e2b-4d43-a621-0a6d9006de5e",
    "customerId": "cust-12345",
    "flightId": "b1b88e1a-4d29-4e78-9e5c-1b7f0f6f0c6d",
    "status": "CONFIRMED",
    "totalPrice": 150.0,
    "bookingDate": "2023-11-20T14:30:00"
}
```
*(Check your terminal console! You will see the asynchronous event logs indicating that an email/SMS notification is being sent without blocking the HTTP response.)*
