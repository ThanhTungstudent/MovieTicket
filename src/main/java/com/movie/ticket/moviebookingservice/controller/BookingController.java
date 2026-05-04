package com.movie.ticket.moviebookingservice.controller;

import com.movie.ticket.moviebookingservice.common.ApiResponse;
import com.movie.ticket.moviebookingservice.dtos.BookingRequest;
import com.movie.ticket.moviebookingservice.dtos.BookingResponse;
import com.movie.ticket.moviebookingservice.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> createBooking(@RequestBody BookingRequest request) {
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.ok(ApiResponse.success(response, "Đang xử lý đặt vé..."));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> getAllBookings() {
        return ResponseEntity.ok(ApiResponse.success(bookingService.getAllBookings(), "Lấy danh sách vé thành công"));
    }
}
