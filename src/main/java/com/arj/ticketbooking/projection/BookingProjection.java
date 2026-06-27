package com.arj.ticketbooking.projection;

import com.arj.ticketbooking.domain.events.BookingCancelledEvent;
import com.arj.ticketbooking.domain.events.BookingCreatedEvent;
import com.arj.ticketbooking.domain.events.SeatsReservedEvent;
import com.arj.ticketbooking.eventing.SimpleEventPublisher;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class BookingProjection {
    private final Map<UUID, Map<String, Object>> store = new ConcurrentHashMap<>();
    private final SimpleEventPublisher publisher;

    public BookingProjection(SimpleEventPublisher publisher) {
        this.publisher = publisher;
    }

    @PostConstruct
    public void init() {
        publisher.registerHandler(this::handle);
    }

    public void handle(Object event) {
        if (event instanceof BookingCreatedEvent e) {
            Map<String, Object> dto = new HashMap<>();
            dto.put("id", e.bookingId());
            dto.put("showId", e.showId());
            dto.put("totalSeats", e.totalSeats());
            dto.put("reservedSeats", 0);
            dto.put("status", "CREATED");
            store.put(e.bookingId(), dto);
        } else if (event instanceof SeatsReservedEvent e) {
            var dto = store.get(e.bookingId());
            if (dto != null) {
                int reserved = (int) dto.get("reservedSeats") + e.seatsReserved();
                dto.put("reservedSeats", reserved);
                dto.put("status", "RESERVED");
            }
        } else if (event instanceof BookingCancelledEvent e) {
            var dto = store.get(e.bookingId());
            if (dto != null) {
                dto.put("status", "CANCELLED");
                dto.put("cancelReason", e.reason());
            }
        }
    }

    public Collection<Map<String, Object>> all() { return store.values(); }
    public Map<String, Object> get(UUID id) { return store.get(id); }
}
