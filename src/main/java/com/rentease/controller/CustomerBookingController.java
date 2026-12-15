package com.rentease.controller;

import com.rentease.dto.BookingRequest;
import com.rentease.dto.BookingResponse;
import com.rentease.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customer/bookings")
public class CustomerBookingController {

    private final BookingService bookingService;

    public CustomerBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public BookingResponse create(Authentication auth, @RequestBody BookingRequest req) {
        return bookingService.createBooking(auth.getName(), req);
    }

    @GetMapping
    public List<BookingResponse> myBookings(Authentication auth) {
        return bookingService.getCustomerBookings(auth.getName());
    }

    @PutMapping("/{id}/cancel")
    public BookingResponse cancel(Authentication auth, @PathVariable Long id) {
        return bookingService.cancelBooking(auth.getName(), id);
    }
}