package com.arj.ticketbooking.domain.commands;

public record CreateBookingCommand(String showId, int seats) {}