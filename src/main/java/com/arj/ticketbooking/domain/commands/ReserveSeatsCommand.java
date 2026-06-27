package com.arj.ticketbooking.domain.commands;

import java.util.UUID;

public record ReserveSeatsCommand(UUID bookingId, int seats) {}