package com.klm.channel.manger.service;

import com.klm.channel.manger.entity.Availability;
import com.klm.channel.manger.entity.Booking;
import com.klm.channel.manger.entity.Rate;

import java.time.LocalDate;
import java.util.List;

/**
 * Common interface for all OTA integrations
 */
public interface OtaService {
    
    /**
     * Sync availability to OTA
     */
    boolean syncAvailability(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Sync rates to OTA
     */
    boolean syncRates(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Fetch bookings from OTA
     */
    List<Booking> fetchBookings(Long propertyId, LocalDate startDate, LocalDate endDate);
    
    /**
     * Confirm booking with OTA
     */
    boolean confirmBooking(String otaBookingId);
    
    /**
     * Cancel booking with OTA
     */
    boolean cancelBooking(String otaBookingId, String reason);
    
    /**
     * Update availability for a specific date range
     */
    boolean updateAvailability(Long roomId, List<Availability> availabilities);
    
    /**
     * Update rates for a specific date range
     */
    boolean updateRates(Long roomId, List<Rate> rates);
}

