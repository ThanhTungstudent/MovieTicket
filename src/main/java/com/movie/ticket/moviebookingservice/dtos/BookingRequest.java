package com.movie.ticket.moviebookingservice.dtos;

import lombok.Data;

@Data
public class BookingRequest {
    private Long userId;
    private Long movieId;
    private String seatNumbers;
    private Double totalPrice;
}
