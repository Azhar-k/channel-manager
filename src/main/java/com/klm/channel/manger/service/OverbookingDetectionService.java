package com.klm.channel.manger.service;

import com.klm.channel.manger.entity.Availability;
import com.klm.channel.manger.entity.Booking;
import com.klm.channel.manger.entity.Room;
import com.klm.channel.manger.model.BookingStatus;
import com.klm.channel.manger.repository.AvailabilityRepository;
import com.klm.channel.manger.repository.BookingRepository;
import com.klm.channel.manger.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service to detect potential overbookings and alert on conflicts
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OverbookingDetectionService {
    
    private final BookingRepository bookingRepository;
    private final AvailabilityRepository availabilityRepository;
    private final RoomRepository roomRepository;
    
    /**
     * Detect overbookings for a room on specific dates
     * Returns map of date -> overbooking count (negative means overbooked)
     */
    public Map<LocalDate, Integer> detectOverbookings(Long roomId, LocalDate startDate, LocalDate endDate) {
        Map<LocalDate, Integer> overbookings = new HashMap<>();
        
        Optional<Room> roomOpt = roomRepository.findById(roomId);
        if (roomOpt.isEmpty()) {
            log.warn("Room not found for overbooking detection: {}", roomId);
            return overbookings;
        }
        
        Room room = roomOpt.get();
        
        int totalRooms = room.getTotalRooms();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            final LocalDate dateToCheck = currentDate; // Make effectively final for lambda
            // Get confirmed bookings for this date
            List<Booking> confirmedBookings = bookingRepository.findByRoomId(roomId).stream()
                    .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                    .filter(b -> !dateToCheck.isBefore(b.getCheckIn()) && dateToCheck.isBefore(b.getCheckOut()))
                    .toList();
            
            int totalBooked = confirmedBookings.stream()
                    .mapToInt(Booking::getNumberOfRooms)
                    .sum();
            
            // Get availability record
            Availability availability = availabilityRepository.findByRoomIdAndDate(roomId, currentDate)
                    .orElse(null);
            
            int actualAvailable = availability != null ? availability.getAvailableRooms() : totalRooms;
            int calculatedAvailable = totalRooms - totalBooked;
            
            // Check for inconsistency
            if (actualAvailable != calculatedAvailable) {
                log.warn("Availability mismatch for room {} on {}: DB shows {}, calculated {}",
                        roomId, dateToCheck, actualAvailable, calculatedAvailable);
            }
            
            // Check for overbooking
            if (calculatedAvailable < 0) {
                int overbookedCount = Math.abs(calculatedAvailable);
                overbookings.put(dateToCheck, -overbookedCount);
                log.error("⚠️ OVERBOOKING DETECTED: Room {} on {} - {} rooms overbooked ({} total, {} booked)",
                        roomId, dateToCheck, overbookedCount, totalRooms, totalBooked);
            } else {
                overbookings.put(dateToCheck, calculatedAvailable);
            }
            
            currentDate = currentDate.plusDays(1);
        }
        
        return overbookings;
    }
    
    /**
     * Check if adding a new booking would cause overbooking
     */
    public boolean wouldCauseOverbooking(Long roomId, LocalDate checkIn, LocalDate checkOut, Integer numberOfRooms) {
        Map<LocalDate, Integer> currentAvailability = detectOverbookings(roomId, checkIn, checkOut.minusDays(1));
        
        return currentAvailability.values().stream()
                .anyMatch(available -> available - numberOfRooms < 0);
    }
    
    /**
     * Scan all rooms and dates for potential overbookings
     * Returns summary of all detected issues
     */
    public Map<String, Map<LocalDate, Integer>> scanAllOverbookings(LocalDate startDate, LocalDate endDate) {
        Map<String, Map<LocalDate, Integer>> allOverbookings = new HashMap<>();
        
        List<Booking> allBookings = bookingRepository.findAll();
        allBookings.stream()
                .filter(b -> b.getStatus() == BookingStatus.CONFIRMED)
                .forEach(booking -> {
                    Long roomId = booking.getRoom().getId();
                    String roomKey = "Room-" + roomId;
                    
                    Map<LocalDate, Integer> roomOverbookings = detectOverbookings(
                            roomId, 
                            booking.getCheckIn(), 
                            booking.getCheckOut().minusDays(1)
                    );
                    
                    // Only add if there are actual overbookings
                    boolean hasOverbooking = roomOverbookings.values().stream()
                            .anyMatch(count -> count < 0);
                    
                    if (hasOverbooking) {
                        allOverbookings.put(roomKey, roomOverbookings);
                    }
                });
        
        return allOverbookings;
    }
}

