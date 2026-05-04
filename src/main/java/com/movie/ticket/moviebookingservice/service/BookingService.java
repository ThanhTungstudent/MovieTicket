package com.movie.ticket.moviebookingservice.service;

import com.movie.ticket.moviebookingservice.config.RabbitMQConfig;
import com.movie.ticket.moviebookingservice.dtos.BookingCreatedEvent;
import com.movie.ticket.moviebookingservice.dtos.BookingRequest;
import com.movie.ticket.moviebookingservice.dtos.BookingResponse;
import com.movie.ticket.moviebookingservice.dtos.PaymentResultEvent;
import com.movie.ticket.moviebookingservice.entity.Booking;
import com.movie.ticket.moviebookingservice.repository.BookingRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class BookingService {
    @Autowired
    private BookingRepository bookingRepository;
    @Autowired private RabbitTemplate rabbitTemplate;

    public BookingResponse createBooking(BookingRequest request) {
        log.info("Bắt đầu tạo booking cho User: {}, Movie: {}", request.getUserId(), request.getMovieId());

        Booking booking = Booking.builder()
                .userId(request.getUserId())
                .movieId(request.getMovieId())
                .seatNumbers(request.getSeatNumbers())
                .totalPrice(request.getTotalPrice())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        BookingCreatedEvent event = new BookingCreatedEvent(
                savedBooking.getId(),
                savedBooking.getUserId(),
                savedBooking.getTotalPrice()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.BOOKING_EXCHANGE,
                RabbitMQConfig.BOOKING_CREATED_ROUTING_KEY,
                event
        );

        log.info("Đã phát event BOOKING_CREATED cho Booking ID: {}", savedBooking.getId());

        return mapToResponse(savedBooking);
    }

    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(name = "booking.update.queue"),
            exchange = @Exchange(name = "payment.exchange", type = ExchangeTypes.TOPIC),
            key = {"PAYMENT_COMPLETED", "BOOKING_FAILED"}
    ))
    public void updateBookingStatus(PaymentResultEvent event) {
        log.info("Updating booking #{} to status: {}", event.getBookingId(), event.getStatus());

        bookingRepository.findById(event.getBookingId()).ifPresent(booking -> {
            booking.setStatus(event.getStatus());
            bookingRepository.save(booking);
        });
    }

    private BookingResponse mapToResponse(Booking booking) {
        return BookingResponse.builder()
                .id(booking.getId())
                .userId(booking.getUserId())
                .movieId(booking.getMovieId())
                .seatNumbers(booking.getSeatNumbers())
                .totalPrice(booking.getTotalPrice())
                .status(booking.getStatus())
                .createdAt(booking.getCreatedAt())
                .build();
    }
}
