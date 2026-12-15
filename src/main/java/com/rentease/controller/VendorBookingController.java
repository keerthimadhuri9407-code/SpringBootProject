package com.rentease.controller;

import com.rentease.dto.BookingResponse;
import com.rentease.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/vendor/bookings")
public class VendorBookingController {

    private final BookingService bookingService;

    public VendorBookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @GetMapping
    public List<BookingResponse> bookingRequests(Authentication auth) {
        return bookingService.getVendorBookings(auth.getName());
    }

    @PutMapping("/{id}/approve")
    public BookingResponse approve(Authentication auth, @PathVariable Long id) {
        return bookingService.approve(auth.getName(), id);
    }

    @PutMapping("/{id}/reject")
    public BookingResponse reject(Authentication auth, @PathVariable Long id) {
        return bookingService.reject(auth.getName(), id);
    }

    @PutMapping("/{id}/complete")
    public BookingResponse complete(Authentication auth, @PathVariable Long id) {
        return bookingService.complete(auth.getName(), id);
    }
}