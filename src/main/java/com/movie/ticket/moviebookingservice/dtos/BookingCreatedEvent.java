package com.movie.ticket.moviebookingservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BookingCreatedEvent implements Serializable {
    private Long bookingId;
    private Long userId;
    private Double amount;
}
