package com.arj.ticketbooking.domain;

import com.arj.ticketbooking.domain.events.*;

import java.util.*;
import java.time.Instant;
import java.util.UUID;

public class BookingAggregate {
    public enum Status { CREATED, RESERVED, CANCELLED }

    private UUID id;
    private String showId;
    private int totalSeats;
    private int reservedSeats;
    private Status status;
    private final List<Object> uncommittedEvents = new ArrayList<>();

    public BookingAggregate() {}

    public static BookingAggregate create(UUID id, String showId, int seats) {
        BookingAggregate agg = new BookingAggregate();
        agg.applyChange(new BookingCreatedEvent(id, showId, seats, Instant.now()));
        return agg;
    }

    public void reserveSeats(int seats) {
        if (status == Status.CANCELLED) throw new IllegalStateException("Booking cancelled");
        if (reservedSeats + seats > totalSeats) throw new IllegalStateException("Not enough seats");
        applyChange(new SeatsReservedEvent(id, seats, Instant.now()));
    }

    public void cancel(String reason) {
        if (status == Status.CANCELLED) throw new IllegalStateException("Already cancelled");
        applyChange(new BookingCancelledEvent(id, reason, Instant.now()));
    }

    private void applyChange(Object event) {
        when(event);
        uncommittedEvents.add(event);
    }

    public void when(Object event) {
        if (event instanceof BookingCreatedEvent e) {
            this.id = e.bookingId();
            this.showId = e.showId();
            this.totalSeats = e.totalSeats();
            this.reservedSeats = 0;
            this.status = Status.CREATED;
        } else if (event instanceof SeatsReservedEvent e) {
            this.reservedSeats += e.seatsReserved();
            this.status = Status.RESERVED;
        } else if (event instanceof BookingCancelledEvent e) {
            this.status = Status.CANCELLED;
        }
    }

    public List<Object> getUncommittedEvents() { return List.copyOf(uncommittedEvents); }
    public void clearUncommitted() { uncommittedEvents.clear(); }

    public static BookingAggregate fromHistory(List<Object> history) {
        BookingAggregate agg = new BookingAggregate();
        history.forEach(agg::when);
        return agg;
    }

    public UUID getId() { return id; }
    public String getShowId() { return showId; }
    public int getTotalSeats() { return totalSeats; }
    public int getReservedSeats() { return reservedSeats; }
    public Status getStatus() { return status; }
}