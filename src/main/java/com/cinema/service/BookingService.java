package com.cinema.service;

import com.cinema.dto.BookingRequest;
import com.cinema.dto.BookingResponse;
import com.cinema.entity.Booking;
import com.cinema.entity.Seat;
import com.cinema.entity.SeatStatus;
import com.cinema.exception.ResourceNotFoundException;
import com.cinema.exception.SeatAllocationException;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public List<BookingResponse> getAllBookings() {
        return bookingRepository.findAllByOrderByBookingTimeDesc()
                .stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public BookingResponse createBooking(BookingRequest request) {
        if (request.getSeatNumbers() == null || request.getSeatNumbers().isEmpty()) {
            throw new SeatAllocationException("Seat numbers list cannot be empty");
        }

        // 1. Resolve requested seats from the database (no lock yet to find their IDs)
        List<Seat> targetSeats = new ArrayList<>();
        for (String seatName : request.getSeatNumbers()) {
            if (seatName == null || seatName.trim().length() < 2) {
                throw new SeatAllocationException("Invalid seat name: " + seatName);
            }
            String cleanedName = seatName.trim().toUpperCase();
            String rowName = cleanedName.substring(0, 1);
            int seatNumber;
            try {
                seatNumber = Integer.parseInt(cleanedName.substring(1));
            } catch (NumberFormatException e) {
                throw new SeatAllocationException("Invalid seat number format in: " + seatName);
            }

            Seat seat = seatRepository.findByRowNameAndSeatNumber(rowName, seatNumber)
                    .orElseThrow(() -> new ResourceNotFoundException("Seat " + cleanedName + " not found"));
            targetSeats.add(seat);
        }

        // 2. Sort target seats by ID ascending before locking to prevent database deadlocks
        List<Long> seatIds = targetSeats.stream()
                .map(Seat::getId)
                .sorted()
                .collect(Collectors.toList());

        // 3. Acquire pessimistic write lock on the target seats
        List<Seat> lockedSeats = seatRepository.findAllByIdInForUpdate(seatIds);

        // 4. Verify all seats are still AVAILABLE
        for (Seat seat : lockedSeats) {
            if (seat.getStatus() != SeatStatus.AVAILABLE) {
                throw new SeatAllocationException("Seat " + seat.getSeatIdentifier() + " is already " + seat.getStatus() + ".");
            }
        }

        // 5. Update seat statuses to BOOKED
        for (Seat seat : lockedSeats) {
            seat.setStatus(SeatStatus.BOOKED);
        }
        seatRepository.saveAll(lockedSeats);

        // 6. Create booking entry
        // We will format the list of seat names in alphabetical order (e.g. A1, A2) for consistency
        List<String> sortedSeatNames = targetSeats.stream()
                .map(Seat::getSeatIdentifier)
                .sorted()
                .collect(Collectors.toList());

        String seatNamesString = String.join(", ", sortedSeatNames);

        Booking booking = Booking.builder()
                .customerName(request.getCustomerName().trim())
                .email(request.getEmail().trim())
                .phone(request.getPhone().trim())
                .movieName(request.getMovieName().trim())
                .showDate(request.getShowDate())
                .showTime(request.getShowTime())
                .seatNumbers(seatNamesString)
                .totalSeats(lockedSeats.size())
                .bookingTime(LocalDateTime.now())
                .build();

        Booking savedBooking = bookingRepository.save(booking);

        return mapToResponse(savedBooking);
    }

    private BookingResponse mapToResponse(Booking booking) {
        return BookingResponse.builder()
                .bookingId(booking.getBookingId())
                .customerName(booking.getCustomerName())
                .email(booking.getEmail())
                .phone(booking.getPhone())
                .movieName(booking.getMovieName())
                .showDate(booking.getShowDate())
                .showTime(booking.getShowTime())
                .seatNumbers(booking.getSeatNumbers())
                .totalSeats(booking.getTotalSeats())
                .bookingTime(booking.getBookingTime())
                .build();
    }
}
