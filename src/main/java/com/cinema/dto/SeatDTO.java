package com.cinema.dto;

import com.cinema.entity.SeatStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SeatDTO {
    private Long id;
    private String rowName;
    private Integer seatNumber;
    private SeatStatus status;
    private String seatIdentifier; // e.g. "A1"
}
