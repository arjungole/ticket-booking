package com.arj.ticketbooking.repository;

import com.arj.ticketbooking.domain.BookingAggregate;
import com.arj.ticketbooking.eventstore.*;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public class BookingRepository {
    private final EventStore eventStore;

    public BookingRepository(EventStore eventStore) { this.eventStore = eventStore; }

    public BookingAggregate load(UUID id) {
        List<Object> history = eventStore.loadEvents(id);
        if (history.isEmpty()) return null;
        return BookingAggregate.fromHistory(history);
    }

    public void save(BookingAggregate aggregate) {
        List<Object> events = aggregate.getUncommittedEvents();
        long expectedVersion = eventStore.loadEvents(aggregate.getId()).size();
        eventStore.appendEvents(aggregate.getId(), events, expectedVersion);
        aggregate.clearUncommitted();
    }
}