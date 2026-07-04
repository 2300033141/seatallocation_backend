package com.cinema.config;

import com.cinema.entity.Seat;
import com.cinema.entity.SeatStatus;
import com.cinema.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseInitializer implements CommandLineRunner {

    private final SeatRepository seatRepository;

    @Override
    public void run(String... args) throws Exception {
        if (seatRepository.count() == 0) {
            log.info("No seats found in database. Initializing cinema layout (Rows A-H, Columns 1-10)...");
            String[] rows = {"A", "B", "C", "D", "E", "F", "G", "H"};
            List<Seat> seatsToSave = new ArrayList<>();

            for (String row : rows) {
                for (int col = 1; col <= 10; col++) {
                    SeatStatus status = SeatStatus.AVAILABLE;

                    // Let's mark a few seats as BLOCKED initially for demonstration purposes
                    if ((row.equals("B") && (col == 5 || col == 6)) ||
                        (row.equals("E") && (col == 4 || col == 5)) ||
                        (row.equals("H") && (col == 9 || col == 10))) {
                        status = SeatStatus.BLOCKED;
                    }

                    Seat seat = Seat.builder()
                            .rowName(row)
                            .seatNumber(col)
                            .status(status)
                            .build();
                    seatsToSave.add(seat);
                }
            }

            seatRepository.saveAll(seatsToSave);
            log.info("Successfully initialized {} seats in database.", seatsToSave.size());
        } else {
            log.info("Database already contains seats. Skipping seat initialization.");
        }
    }
}
