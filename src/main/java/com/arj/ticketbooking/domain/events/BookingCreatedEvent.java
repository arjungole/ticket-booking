package com.arj.ticketbooking.domain.events;
import java.time.Instant;
import java.util.UUID;

public record BookingCreatedEvent(UUID bookingId, String showId, int totalSeats, Instant createdAt) {}