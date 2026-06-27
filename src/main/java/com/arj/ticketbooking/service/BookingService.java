package com.arj.ticketbooking.service;

import com.arj.ticketbooking.domain.BookingAggregate;
import com.arj.ticketbooking.domain.commands.CancelBookingCommand;
import com.arj.ticketbooking.domain.commands.CreateBookingCommand;
import com.arj.ticketbooking.domain.commands.ReserveSeatsCommand;
import com.arj.ticketbooking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class BookingService {
    private final BookingRepository repo;

    public BookingService(BookingRepository repo) { this.repo = repo; }

    public UUID createBooking(CreateBookingCommand cmd) {
        UUID id = UUID.randomUUID();
        BookingAggregate agg = BookingAggregate.create(id, cmd.showId(), cmd.seats());
        repo.save(agg);
        return id;
    }

    public void reserveSeats(ReserveSeatsCommand cmd) {
        BookingAggregate agg = repo.load(cmd.bookingId());
        if (agg == null) throw new IllegalArgumentException("Booking not found");
        agg.reserveSeats(cmd.seats());
        repo.save(agg);
    }

    public void cancelBooking(CancelBookingCommand cmd) {
        BookingAggregate agg = repo.load(cmd.bookingId());
        if (agg == null) throw new IllegalArgumentException("Booking not found");
        agg.cancel(cmd.reason());
        repo.save(agg);
    }
}
