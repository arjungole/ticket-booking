package com.arj.ticketbooking.domain.commands;

import java.util.UUID;

public record CancelBookingCommand(UUID bookingId, String reason) {}