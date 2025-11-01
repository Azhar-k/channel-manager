package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.Availability;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AvailabilityRepository extends JpaRepository<Availability, Long> {
    Optional<Availability> findByRoomIdAndDate(Long roomId, LocalDate date);
    List<Availability> findByRoomId(Long roomId);
    
    @Query("SELECT a FROM Availability a WHERE a.room.id = :roomId AND a.date BETWEEN :startDate AND :endDate")
    List<Availability> findByRoomIdAndDateRange(@Param("roomId") Long roomId, 
                                                 @Param("startDate") LocalDate startDate, 
                                                 @Param("endDate") LocalDate endDate);
}

