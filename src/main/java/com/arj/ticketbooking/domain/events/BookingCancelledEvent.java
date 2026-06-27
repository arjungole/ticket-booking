package com.arj.ticketbooking.domain.events;

import java.time.Instant;
import java.util.UUID;

public record BookingCancelledEvent(UUID bookingId, String reason, Instant cancelledAt) {}