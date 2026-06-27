package com.arj.ticketbooking.domain.events;

import java.time.Instant;
import java.util.UUID;

public record SeatsReservedEvent(UUID bookingId, int seatsReserved, Instant reservedAt) {}
