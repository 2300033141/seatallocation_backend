package com.cinema.service;

import com.cinema.dto.OccupancyDTO;
import com.cinema.entity.Seat;
import com.cinema.entity.SeatStatus;
import com.cinema.exception.SeatAllocationException;
import com.cinema.repository.BookingRepository;
import com.cinema.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeatService {

    private final SeatRepository seatRepository;
    private final BookingRepository bookingRepository;

    public List<Seat> getAllSeats() {
        return seatRepository.findAllByOrderByRowNameAscSeatNumberAsc();
    }

    public List<Seat> getAvailableSeats() {
        return seatRepository.findByStatus(SeatStatus.AVAILABLE);
    }

    public OccupancyDTO getOccupancy() {
        List<Seat> allSeats = seatRepository.findAll();
        int total = allSeats.size();
        if (total == 0) {
            return new OccupancyDTO(0, 0, 0, 0.0);
        }

        int booked = 0;
        int available = 0;
        for (Seat seat : allSeats) {
            if (seat.getStatus() == SeatStatus.BOOKED) {
                booked++;
            } else if (seat.getStatus() == SeatStatus.AVAILABLE) {
                available++;
            }
        }

        double percentage = (double) booked / total * 100.0;
        // Round to 2 decimal places
        percentage = Math.round(percentage * 100.0) / 100.0;

        return OccupancyDTO.builder()
                .totalSeats(total)
                .bookedSeats(booked)
                .availableSeats(available)
                .occupancyPercentage(percentage)
                .build();
    }

    public List<Seat> searchContiguousSeats(int count, String preferredRow) {
        if (count <= 0) {
            throw new SeatAllocationException("Seat count must be greater than 0");
        }

        if (preferredRow != null && !preferredRow.trim().isEmpty()) {
            String row = preferredRow.trim().toUpperCase();
            List<Seat> seatsInRow = seatRepository.findByRowNameOrderBySeatNumberAsc(row);
            if (seatsInRow.isEmpty()) {
                throw new SeatAllocationException("Row " + row + " does not exist in the cinema.");
            }
            List<Seat> result = findContiguousInRow(seatsInRow, count);
            if (result.isEmpty()) {
                throw new SeatAllocationException("No contiguous block of " + count + " seats available in row " + row + ".");
            }
            return result;
        } else {
            // Search all rows A through H
            String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H"};
            for (String row : rows) {
                List<Seat> seatsInRow = seatRepository.findByRowNameOrderBySeatNumberAsc(row);
                List<Seat> result = findContiguousInRow(seatsInRow, count);
                if (!result.isEmpty()) {
                    return result;
                }
            }
            throw new SeatAllocationException("No contiguous block of " + count + " seats available in any row.");
        }
    }

    private List<Seat> findContiguousInRow(List<Seat> seats, int count) {
        List<Seat> candidates = new ArrayList<>();
        for (Seat seat : seats) {
            if (seat.getStatus() == SeatStatus.AVAILABLE) {
                if (candidates.isEmpty()) {
                    candidates.add(seat);
                } else {
                    Seat lastSeat = candidates.get(candidates.size() - 1);
                    if (seat.getSeatNumber() == lastSeat.getSeatNumber() + 1) {
                        candidates.add(seat);
                    } else {
                        candidates.clear();
                        candidates.add(seat);
                    }
                }
                if (candidates.size() == count) {
                    return candidates;
                }
            } else {
                candidates.clear();
            }
        }
        return new ArrayList<>();
    }

    @Transactional
    public void resetSeats() {
        // Clear all bookings
        bookingRepository.deleteAll();

        // Fetch all seats and reset status
        List<Seat> seats = seatRepository.findAll();
        for (Seat seat : seats) {
            // We set normal seats to AVAILABLE, but let's initialize a few default BLOCKED seats for demonstration purposes
            // Let's block seats B5, B6, E4, E5, H9, H10 to make the UI look professional with some blocked seats
            String identifier = seat.getSeatIdentifier();
            if (identifier.equals("B5") || identifier.equals("B6") || 
                identifier.equals("E4") || identifier.equals("E5") || 
                identifier.equals("H9") || identifier.equals("H10")) {
                seat.setStatus(SeatStatus.BLOCKED);
            } else {
                seat.setStatus(SeatStatus.AVAILABLE);
            }
        }
        seatRepository.saveAll(seats);
    }
}
