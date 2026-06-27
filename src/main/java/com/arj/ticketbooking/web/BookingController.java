package com.arj.ticketbooking.web;

import com.arj.ticketbooking.domain.commands.*;
import com.arj.ticketbooking.projection.BookingProjection;
import com.arj.ticketbooking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService service;
    private final BookingProjection projection;

    public BookingController(BookingService service, BookingProjection projection) {
        this.service = service;
        this.projection = projection;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@RequestBody Map<String, Object> body) {
        String showId = (String) body.get("showId");
        int seats = (int) body.get("seats");
        UUID id = service.createBooking(new CreateBookingCommand(showId, seats));
        return ResponseEntity.ok(Map.of("bookingId", id));
    }

    @PostMapping("/{id}/reserve")
    public ResponseEntity<?> reserve(@PathVariable("id") UUID id, @RequestBody Map<String, Object> body) {
        int seats = (int) body.get("seats");
        try {
            service.reserveSeats(new ReserveSeatsCommand(id, seats));
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable("id") UUID id, @RequestBody Map<String, Object> body) {
        String reason = (String) body.get("reason");
        try {
            service.cancelBooking(new CancelBookingCommand(id, reason));
            return ResponseEntity.ok().build();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> list() {
        return ResponseEntity.ok(projection.all());
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable("id") UUID id) {
        var dto = projection.get(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }
}
