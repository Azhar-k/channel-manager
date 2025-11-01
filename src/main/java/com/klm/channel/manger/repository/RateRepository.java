package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.Rate;
import com.klm.channel.manger.model.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface RateRepository extends JpaRepository<Rate, Long> {
    Optional<Rate> findByRoomIdAndDateAndChannelType(Long roomId, LocalDate date, ChannelType channelType);
    List<Rate> findByRoomIdAndChannelType(Long roomId, ChannelType channelType);
    
    @Query("SELECT r FROM Rate r WHERE r.room.id = :roomId AND r.channelType = :channelType AND r.date BETWEEN :startDate AND :endDate")
    List<Rate> findByRoomIdAndChannelTypeAndDateRange(@Param("roomId") Long roomId, 
                                                       @Param("channelType") ChannelType channelType,
                                                       @Param("startDate") LocalDate startDate, 
                                                       @Param("endDate") LocalDate endDate);
}

