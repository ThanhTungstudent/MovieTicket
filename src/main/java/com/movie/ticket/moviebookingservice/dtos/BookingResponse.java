package com.movie.ticket.moviebookingservice.dtos;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class BookingResponse {
    private Long id;
    private Long userId;
    private Long movieId;
    private String seatNumbers;
    private Double totalPrice;
    private String status;
    private LocalDateTime createdAt;
}
