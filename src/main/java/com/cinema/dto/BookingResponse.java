package com.cinema.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponse {
    private Long bookingId;
    private String customerName;
    private String email;
    private String phone;
    private String movieName;
    private LocalDate showDate;
    private LocalTime showTime;
    private String seatNumbers; // e.g. "A1, A2"
    private Integer totalSeats;
    private LocalDateTime bookingTime;
}
