# Getting Started

### Reference Documentation

For further reference, please consider the following sections:

* [Official Apache Maven documentation](https://maven.apache.org/guides/index.html)
* [Spring Boot Maven Plugin Reference Guide](https://docs.spring.io/spring-boot/4.1.0/maven-plugin)
* [Create an OCI image](https://docs.spring.io/spring-boot/4.1.0/maven-plugin/build-image.html)
* [Spring Web](https://docs.spring.io/spring-boot/4.1.0/reference/web/servlet.html)

### Guides

The following guides illustrate how to use some features concretely:

* [Building a RESTful Web Service](https://spring.io/guides/gs/rest-service/)
* [Serving Web Content with Spring MVC](https://spring.io/guides/gs/serving-web-content/)
* [Building REST services with Spring](https://spring.io/guides/tutorials/rest/)

### Maven Parent overrides

Due to Maven's design, elements are inherited from the parent POM to the project POM.
While most of the inheritance is fine, it also inherits unwanted elements like `<license>` and `<developers>` from the
parent.
To prevent this, the project POM contains empty overrides for these elements.
If you manually switch to a different parent and actually want the inheritance, you need to remove those overrides.

1. Core concepts (quick)
   Command: a client intent (e.g., CreateBooking, ReserveSeats, CancelBooking).

    Aggregate: domain object (BookingAggregate) that validates commands and produces events rather than directly mutating a DB.
    
    Event: immutable record of a state change (BookingCreatedEvent, SeatsReservedEvent, BookingCancelledEvent).
    
    Event Store: append‑only storage of events (JdbcEventStore persists JSON payloads).
    
    Projection (read model): materialized view built from events for fast queries (BookingProjection).

2. End‑to‑end flow (step by step)
   HTTP request → Controller: BookingController receives JSON and maps it to a command.

    Service layer: BookingService calls the repository/aggregate logic.
    
    Aggregate handles command: BookingAggregate enforces business rules (e.g., no overbooking) and appends uncommitted events to its list.
    
    Repository persists events: BookingRepository asks EventStore to append events for that aggregate stream; JdbcEventStore writes rows (type + JSON payload + sequence).
    
    Publish events: after successful insert, JdbcEventStore calls EventPublisher (SimpleEventPublisher) which synchronously dispatches events to registered handlers.
    
    Projection updates: BookingProjection receives events and updates its in‑memory map used by GET endpoints.
    
    Response returned: controller returns success or error. The read model reflects the new state shortly after persistence.
    
    Key property: the event store is the system of record; the projection is derived and replaceable.

3. Important implementation details & tradeoffs
   Optimistic concurrency: the store checks expectedVersion (count) before appending to avoid lost updates. This is simple but can be improved with sequence numbers or DB locks.

    Publish semantics: current example publishes immediately after insert (synchronous). For production use publish‑after‑commit or an outbox pattern to avoid lost events on crashes.
    
    Projections: in‑memory projection is fast for demos but not durable; persist projections (Postgres/Mongo) for reliability.

4. How to rebuild state / debug
   Rehydrate aggregate: load all events for an aggregate and call BookingAggregate.fromHistory(history) to replay events and reconstruct state.

    Audit & time travel: replay events up to a timestamp to inspect historical state. These are core benefits of event sourcing.

5. Next steps (practical)
   Implement outbox or DB transaction + publish‑after‑commit.

    Persist projections and make them idempotent (store last processed sequence).
    
    Add snapshots for aggregates with long histories to speed rehydration.
    
    Add integration tests for concurrency and failure scenarios.