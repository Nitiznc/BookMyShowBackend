package com.nc.spbms.controller;


import com.nc.spbms.dto.BookingDto;
import com.nc.spbms.dto.BookingRequestDto;
import com.nc.spbms.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }


    @PostMapping
    public ResponseEntity<BookingDto> createBooking(@Valid @RequestBody BookingRequestDto bookingRequestDto) {
        // Implementation for creating a booking
        return new ResponseEntity<>(bookingService.createBooking(bookingRequestDto), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookingDto> getBookingById(@Valid @PathVariable Long id) {
        return new  ResponseEntity<>(bookingService.getBookingById(id), HttpStatus.OK);
    }
}
