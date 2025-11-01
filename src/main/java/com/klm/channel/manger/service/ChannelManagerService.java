package com.klm.channel.manger.service;

import com.klm.channel.manger.dto.*;
import com.klm.channel.manger.entity.*;
import com.klm.channel.manger.model.ChannelType;
import com.klm.channel.manger.repository.*;
import com.klm.channel.manger.service.impl.BookingComService;
import com.klm.channel.manger.service.impl.AgodaService;
import com.klm.channel.manger.service.impl.GoibiboService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Main service for channel manager operations
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ChannelManagerService {
    
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final AvailabilityRepository availabilityRepository;
    private final RateRepository rateRepository;
    private final BookingRepository bookingRepository;
    private final OtaCredentialRepository otaCredentialRepository;
    private final RoomMappingRepository roomMappingRepository;
    private final BookingComService bookingComService;
    private final AgodaService agodaService;
    private final GoibiboService goibiboService;
    
    /**
     * Get OTA service based on channel type
     */
    private OtaService getOtaService(ChannelType channelType) {
        return switch (channelType) {
            case BOOKING_COM -> bookingComService;
            case AGODA -> agodaService;
            case GOIBIBO -> goibiboService;
        };
    }
    
    // Property Management
    @Transactional
    public Property createProperty(PropertyDto dto) {
        if (propertyRepository.existsByPmsPropertyId(dto.getPmsPropertyId())) {
            throw new RuntimeException("Property with PMS ID already exists: " + dto.getPmsPropertyId());
        }
        
        Property property = new Property();
        property.setPmsPropertyId(dto.getPmsPropertyId());
        property.setName(dto.getName());
        property.setDescription(dto.getDescription());
        property.setAddress(dto.getAddress());
        property.setCity(dto.getCity());
        property.setCountry(dto.getCountry());
        property.setPostalCode(dto.getPostalCode());
        property.setLatitude(dto.getLatitude());
        property.setLongitude(dto.getLongitude());
        property.setStarRating(dto.getStarRating());
        property.setActive(dto.getActive() != null ? dto.getActive() : true);
        
        return propertyRepository.save(property);
    }
    
    // Room Management
    @Transactional
    public Room createRoom(RoomDto dto) {
        Property property = propertyRepository.findByPmsPropertyId(dto.getPmsPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found: " + dto.getPmsPropertyId()));
        
        Room room = new Room();
        room.setProperty(property);
        room.setPmsRoomId(dto.getPmsRoomId());
        room.setName(dto.getName());
        room.setDescription(dto.getDescription());
        room.setTotalRooms(dto.getTotalRooms());
        room.setMaxOccupancy(dto.getMaxOccupancy());
        room.setBedCount(dto.getBedCount());
        room.setBedType(dto.getBedType());
        room.setSizeInSquareMeters(dto.getSizeInSquareMeters());
        room.setActive(dto.getActive() != null ? dto.getActive() : true);
        
        return roomRepository.save(room);
    }
    
    // Availability Management
    @Transactional
    public Availability updateAvailability(AvailabilityDto dto) {
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found: " + dto.getRoomId()));
        
        Optional<Availability> existingOpt = availabilityRepository.findByRoomIdAndDate(dto.getRoomId(), dto.getDate());
        
        Availability availability;
        if (existingOpt.isPresent()) {
            availability = existingOpt.get();
        } else {
            availability = new Availability();
            availability.setRoom(room);
            availability.setDate(dto.getDate());
        }
        
        availability.setAvailableRooms(dto.getAvailableRooms());
        availability.setTotalRooms(dto.getTotalRooms());
        
        return availabilityRepository.save(availability);
    }
    
    // Rate Management
    @Transactional
    public Rate updateRate(RateDto dto) {
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found: " + dto.getRoomId()));
        
        Optional<Rate> existingOpt = rateRepository.findByRoomIdAndDateAndChannelType(
                dto.getRoomId(), dto.getDate(), dto.getChannelType());
        
        Rate rate;
        if (existingOpt.isPresent()) {
            rate = existingOpt.get();
        } else {
            rate = new Rate();
            rate.setRoom(room);
            rate.setChannelType(dto.getChannelType());
            rate.setDate(dto.getDate());
        }
        
        rate.setBaseRate(dto.getBaseRate());
        rate.setFinalRate(dto.getFinalRate() != null ? dto.getFinalRate() : dto.getBaseRate());
        rate.setCurrency(dto.getCurrency() != null ? dto.getCurrency() : "USD");
        rate.setMinStay(dto.getMinStay());
        rate.setMaxStay(dto.getMaxStay());
        rate.setClosedToArrival(dto.getClosedToArrival());
        rate.setClosedToDeparture(dto.getClosedToDeparture());
        
        return rateRepository.save(rate);
    }
    
    // Sync to all OTAs
    public void syncToAllChannels(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate, String syncType) {
        List<OtaCredential> credentials = otaCredentialRepository.findByPropertyId(propertyId);
        
        for (OtaCredential credential : credentials) {
            if (!credential.getActive()) {
                continue;
            }
            
            OtaService otaService = getOtaService(credential.getChannelType());
            
            try {
                if ("AVAILABILITY".equals(syncType) || "FULL".equals(syncType)) {
                    otaService.syncAvailability(propertyId, roomId, startDate, endDate);
                }
                if ("RATE".equals(syncType) || "FULL".equals(syncType)) {
                    otaService.syncRates(propertyId, roomId, startDate, endDate);
                }
                log.info("Synced {} to {} for property {}, room {}", syncType, credential.getChannelType(), propertyId, roomId);
            } catch (Exception e) {
                log.error("Error syncing {} to {} for property {}, room {}", syncType, credential.getChannelType(), propertyId, roomId, e);
            }
        }
    }
    
    // Fetch bookings from all channels
    @Transactional
    public void fetchBookingsFromAllChannels(Long propertyId, LocalDate startDate, LocalDate endDate) {
        List<OtaCredential> credentials = otaCredentialRepository.findByPropertyId(propertyId);
        
        for (OtaCredential credential : credentials) {
            if (!credential.getActive()) {
                continue;
            }
            
            OtaService otaService = getOtaService(credential.getChannelType());
            
            try {
                List<Booking> bookings = otaService.fetchBookings(propertyId, startDate, endDate);
                for (Booking booking : bookings) {
                    if (!bookingRepository.findByOtaBookingIdAndChannelType(
                            booking.getOtaBookingId(), booking.getChannelType()).isPresent()) {
                        // Save the booking
                        booking = bookingRepository.save(booking);
                        
                        // Update availability based on this booking
                        updateAvailabilityForBooking(booking);
                        
                        // Sync updated availability to OTHER channels (not the source channel)
                        syncAvailabilityToOtherChannels(booking, credential.getChannelType());
                        
                        log.info("Processed booking {} from {} - availability updated and synced to other channels", 
                                booking.getOtaBookingId(), credential.getChannelType());
                    }
                }
                log.info("Fetched {} bookings from {} for property {}", bookings.size(), credential.getChannelType(), propertyId);
            } catch (Exception e) {
                log.error("Error fetching bookings from {} for property {}", credential.getChannelType(), propertyId, e);
            }
        }
    }
    
    /**
     * Update availability when a booking is received
     * Decrements available rooms for each date in the booking period
     */
    @Transactional
    public void updateAvailabilityForBooking(Booking booking) {
        Room room = booking.getRoom();
        LocalDate checkIn = booking.getCheckIn();
        LocalDate checkOut = booking.getCheckOut();
        Integer numberOfRooms = booking.getNumberOfRooms();
        
        // Iterate through each date in the booking period
        LocalDate currentDate = checkIn;
        while (currentDate.isBefore(checkOut)) {
            Optional<Availability> availabilityOpt = availabilityRepository.findByRoomIdAndDate(
                    room.getId(), currentDate);
            
            Availability availability;
            if (availabilityOpt.isPresent()) {
                availability = availabilityOpt.get();
                // Decrement available rooms
                int newAvailable = availability.getAvailableRooms() - numberOfRooms;
                if (newAvailable < 0) {
                    log.warn("Available rooms would be negative for room {} on {}. Setting to 0.", 
                            room.getId(), currentDate);
                    newAvailable = 0;
                }
                availability.setAvailableRooms(newAvailable);
            } else {
                // Create new availability record if it doesn't exist
                availability = new Availability();
                availability.setRoom(room);
                availability.setDate(currentDate);
                availability.setTotalRooms(room.getTotalRooms());
                // Calculate available: total - booked
                int available = room.getTotalRooms() - numberOfRooms;
                availability.setAvailableRooms(Math.max(0, available));
            }
            
            availabilityRepository.save(availability);
            currentDate = currentDate.plusDays(1);
        }
        
        log.info("Updated availability for booking {}: {} rooms from {} to {}", 
                booking.getOtaBookingId(), numberOfRooms, checkIn, checkOut);
    }
    
    /**
     * Update availability when a booking is cancelled
     * Increments available rooms for each date in the booking period
     */
    @Transactional
    public void updateAvailabilityForCancellation(Booking booking) {
        Room room = booking.getRoom();
        LocalDate checkIn = booking.getCheckIn();
        LocalDate checkOut = booking.getCheckOut();
        Integer numberOfRooms = booking.getNumberOfRooms();
        
        // Iterate through each date in the booking period
        LocalDate currentDate = checkIn;
        while (currentDate.isBefore(checkOut)) {
            Optional<Availability> availabilityOpt = availabilityRepository.findByRoomIdAndDate(
                    room.getId(), currentDate);
            
            Availability availability;
            if (availabilityOpt.isPresent()) {
                availability = availabilityOpt.get();
                // Increment available rooms
                int newAvailable = availability.getAvailableRooms() + numberOfRooms;
                // Don't exceed total rooms
                if (newAvailable > availability.getTotalRooms()) {
                    newAvailable = availability.getTotalRooms();
                }
                availability.setAvailableRooms(newAvailable);
            } else {
                // Create new availability record if it doesn't exist (shouldn't happen, but handle it)
                availability = new Availability();
                availability.setRoom(room);
                availability.setDate(currentDate);
                availability.setTotalRooms(room.getTotalRooms());
                availability.setAvailableRooms(numberOfRooms);
            }
            
            availabilityRepository.save(availability);
            currentDate = currentDate.plusDays(1);
        }
        
        log.info("Updated availability for cancelled booking {}: {} rooms from {} to {}", 
                booking.getOtaBookingId(), numberOfRooms, checkIn, checkOut);
    }
    
    /**
     * Sync updated availability to other OTAs (excluding the source channel)
     * This ensures all channels reflect the correct availability after a booking
     */
    private void syncAvailabilityToOtherChannels(Booking booking, ChannelType sourceChannelType) {
        Room room = booking.getRoom();
        Long propertyId = room.getProperty().getId();
        Long roomId = room.getId();
        LocalDate checkIn = booking.getCheckIn();
        LocalDate checkOut = booking.getCheckOut();
        
        // Get all active credentials for this property
        List<OtaCredential> allCredentials = otaCredentialRepository.findByPropertyId(propertyId);
        
        for (OtaCredential credential : allCredentials) {
            // Skip the source channel (e.g., don't sync back to Agoda if booking came from Agoda)
            if (!credential.getActive() || credential.getChannelType().equals(sourceChannelType)) {
                continue;
            }
            
            OtaService otaService = getOtaService(credential.getChannelType());
            
            try {
                // Sync availability for the affected date range
                boolean success = otaService.syncAvailability(propertyId, roomId, checkIn, checkOut);
                if (success) {
                    log.info("Synced availability to {} after booking from {}", 
                            credential.getChannelType(), sourceChannelType);
                } else {
                    log.warn("Failed to sync availability to {} after booking from {}", 
                            credential.getChannelType(), sourceChannelType);
                }
            } catch (Exception e) {
                log.error("Error syncing availability to {} after booking from {}", 
                        credential.getChannelType(), sourceChannelType, e);
            }
        }
    }
    
    // OTA Credential Management
    @Transactional
    public OtaCredential saveOtaCredential(OtaCredentialDto dto) {
        Property property = propertyRepository.findById(dto.getPropertyId())
                .orElseThrow(() -> new RuntimeException("Property not found: " + dto.getPropertyId()));
        
        Optional<OtaCredential> existingOpt = otaCredentialRepository.findByPropertyIdAndChannelType(
                dto.getPropertyId(), dto.getChannelType());
        
        OtaCredential credential;
        if (existingOpt.isPresent()) {
            credential = existingOpt.get();
        } else {
            credential = new OtaCredential();
            credential.setProperty(property);
            credential.setChannelType(dto.getChannelType());
        }
        
        credential.setApiKey(dto.getApiKey());
        credential.setApiSecret(dto.getApiSecret());
        credential.setAccessToken(dto.getAccessToken());
        credential.setRefreshToken(dto.getRefreshToken());
        credential.setOtaPropertyId(dto.getPropertyIdOta());
        credential.setAdditionalConfig(dto.getAdditionalConfig());
        credential.setActive(dto.getActive() != null ? dto.getActive() : true);
        
        return otaCredentialRepository.save(credential);
    }
    
    // Room Mapping Management
    @Transactional
    public RoomMapping createRoomMapping(RoomMappingDto dto) {
        Room room = roomRepository.findById(dto.getRoomId())
                .orElseThrow(() -> new RuntimeException("Room not found: " + dto.getRoomId()));
        
        RoomMapping mapping = new RoomMapping();
        mapping.setRoom(room);
        mapping.setChannelType(dto.getChannelType());
        mapping.setOtaRoomId(dto.getOtaRoomId());
        mapping.setOtaRoomName(dto.getOtaRoomName());
        mapping.setActive(dto.getActive() != null ? dto.getActive() : true);
        
        return roomMappingRepository.save(mapping);
    }
}

