package com.rentease.service;

import com.rentease.dto.BookingRequest;
import com.rentease.dto.BookingResponse;
import com.rentease.entity.Booking;
import com.rentease.entity.BookingStatus;
import com.rentease.entity.Item;
import com.rentease.entity.User;
import com.rentease.repository.BookingRepository;
import com.rentease.repository.ItemRepository;
import com.rentease.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    public BookingService(BookingRepository bookingRepository,
                          ItemRepository itemRepository,
                          UserRepository userRepository) {
        this.bookingRepository = bookingRepository;
        this.itemRepository = itemRepository;
        this.userRepository = userRepository;
    }

    // ---------- customer ----------

    public BookingResponse createBooking(String email, BookingRequest req) {
        if (req.getItemId() == null || req.getStartDate() == null || req.getEndDate() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "itemId, startDate and endDate are required");
        }
        if (req.getStartDate().isBefore(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Start date cannot be in the past");
        }
        if (req.getEndDate().isBefore(req.getStartDate())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "End date cannot be before start date");
        }

        User customer = findUser(email);
        Item item = itemRepository.findById(req.getItemId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found"));

        if (!item.isAvailable()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This item is currently not available");
        }
        if (bookingRepository.existsOverlap(
                item.getId(),
                req.getStartDate(),
                req.getEndDate())) {

            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Sorry! This item is already booked for the selected dates. Please choose different dates."
            );
        }

        long days = ChronoUnit.DAYS.between(req.getStartDate(), req.getEndDate()) + 1;

        Booking booking = new Booking();
        booking.setItem(item);
        booking.setCustomer(customer);
        booking.setStartDate(req.getStartDate());
        booking.setEndDate(req.getEndDate());
        booking.setTotalAmount(days * item.getPricePerDay());
        booking.setStatus(BookingStatus.PENDING);

        return BookingResponse.from(bookingRepository.save(booking));
    }

    public List<BookingResponse> getCustomerBookings(String email) {
        User customer = findUser(email);
        return bookingRepository.findByCustomerId(customer.getId())
                .stream().map(BookingResponse::from).toList();
    }

    public BookingResponse cancelBooking(String email, Long bookingId) {
        User customer = findUser(email);
        Booking booking = findBooking(bookingId);

        if (!booking.getCustomer().getId().equals(customer.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This is not your booking");
        }
        if (booking.getStatus() != BookingStatus.PENDING && booking.getStatus() != BookingStatus.APPROVED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "This booking cannot be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ---------- vendor ----------

    public List<BookingResponse> getVendorBookings(String email) {
        User vendor = findUser(email);
        return bookingRepository.findByItemVendorId(vendor.getId())
                .stream().map(BookingResponse::from).toList();
    }

    public BookingResponse approve(String email, Long bookingId) {
        Booking booking = findVendorBooking(email, bookingId);
        requireStatus(booking, BookingStatus.PENDING);
        booking.setStatus(BookingStatus.APPROVED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    public BookingResponse reject(String email, Long bookingId) {
        Booking booking = findVendorBooking(email, bookingId);
        requireStatus(booking, BookingStatus.PENDING);
        booking.setStatus(BookingStatus.REJECTED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    public BookingResponse complete(String email, Long bookingId) {
        Booking booking = findVendorBooking(email, bookingId);
        requireStatus(booking, BookingStatus.APPROVED);
        booking.setStatus(BookingStatus.COMPLETED);
        return BookingResponse.from(bookingRepository.save(booking));
    }

    // ---------- helpers ----------

    private User findUser(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));
    }

    private Booking findBooking(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Booking not found"));
    }

    private Booking findVendorBooking(String email, Long bookingId) {
        User vendor = findUser(email);
        Booking booking = findBooking(bookingId);
        if (!booking.getItem().getVendor().getId().equals(vendor.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This booking is for another vendor's item");
        }
        return booking;
    }

    private void requireStatus(Booking booking, BookingStatus expected) {
        if (booking.getStatus() != expected) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Booking must be " + expected + " but is " + booking.getStatus());
        }
    }
}