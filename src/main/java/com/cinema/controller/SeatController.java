package com.cinema.controller;

import com.cinema.dto.OccupancyDTO;
import com.cinema.dto.SearchRequest;
import com.cinema.dto.SeatDTO;
import com.cinema.entity.Seat;
import com.cinema.service.SeatService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/seats")
@RequiredArgsConstructor
@CrossOrigin(origins = "*") // Allow frontend access if hosted elsewhere
public class SeatController {

    private final SeatService seatService;

    @GetMapping
    public ResponseEntity<List<SeatDTO>> getAllSeats() {
        List<SeatDTO> seats = seatService.getAllSeats().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(seats);
    }

    @GetMapping("/available")
    public ResponseEntity<List<SeatDTO>> getAvailableSeats() {
        List<SeatDTO> seats = seatService.getAvailableSeats().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(seats);
    }

    @GetMapping("/occupancy")
    public ResponseEntity<OccupancyDTO> getOccupancy() {
        return ResponseEntity.ok(seatService.getOccupancy());
    }

    @PostMapping("/search")
    public ResponseEntity<List<SeatDTO>> searchSeats(@Valid @RequestBody SearchRequest request) {
        List<SeatDTO> seats = seatService.searchContiguousSeats(request.getCount(), request.getPreferredRow())
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(seats);
    }

    @PutMapping("/reset")
    public ResponseEntity<Map<String, String>> resetSeats() {
        seatService.resetSeats();
        Map<String, String> response = new HashMap<>();
        response.put("message", "All seats have been reset to available status successfully.");
        return ResponseEntity.ok(response);
    }

    private SeatDTO convertToDTO(Seat seat) {
        return SeatDTO.builder()
                .id(seat.getId())
                .rowName(seat.getRowName())
                .seatNumber(seat.getSeatNumber())
                .status(seat.getStatus())
                .seatIdentifier(seat.getSeatIdentifier())
                .build();
    }
}
