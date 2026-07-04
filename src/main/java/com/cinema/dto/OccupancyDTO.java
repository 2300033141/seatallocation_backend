package com.cinema.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OccupancyDTO {
    private Integer totalSeats;
    private Integer bookedSeats;
    private Integer availableSeats;
    private Double occupancyPercentage;
}
