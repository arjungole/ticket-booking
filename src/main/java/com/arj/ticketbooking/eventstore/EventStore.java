package com.arj.ticketbooking.eventstore;

import java.util.List;
import java.util.UUID;
public interface EventStore {
    void appendEvents(UUID aggregateId, List<Object> events, long expectedVersion);
    List<Object> loadEvents(UUID aggregateId);
}
