package com.movie.ticket.moviebookingservice.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResultEvent implements Serializable {
    private Long bookingId;
    private Long userId;
    private String status;
    private String message;
}
