package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.Booking;
import com.klm.channel.manger.model.BookingStatus;
import com.klm.channel.manger.model.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByPmsBookingId(String pmsBookingId);
    Optional<Booking> findByOtaBookingIdAndChannelType(String otaBookingId, ChannelType channelType);
    List<Booking> findByChannelType(ChannelType channelType);
    List<Booking> findByRoomId(Long roomId);
    
    List<Booking> findByCheckInBetweenAndStatus(LocalDate startDate, LocalDate endDate, BookingStatus status);
}

