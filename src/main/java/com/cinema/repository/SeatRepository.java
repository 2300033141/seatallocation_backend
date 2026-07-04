package com.cinema.repository;

import com.cinema.entity.Seat;
import com.cinema.entity.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByStatus(SeatStatus status);

    List<Seat> findByRowNameOrderBySeatNumberAsc(String rowName);

    List<Seat> findAllByOrderByRowNameAscSeatNumberAsc();

    Optional<Seat> findByRowNameAndSeatNumber(String rowName, Integer seatNumber);

    // Pessimistic Write Lock query to lock specific seats by their IDs to prevent double booking.
    // Crucial for concurrency control.
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id IN :ids")
    List<Seat> findAllByIdInForUpdate(@Param("ids") List<Long> ids);
}
