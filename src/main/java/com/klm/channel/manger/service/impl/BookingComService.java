package com.klm.channel.manger.service.impl;

import com.klm.channel.manger.entity.*;
import com.klm.channel.manger.model.ChannelType;
import com.klm.channel.manger.repository.*;
import com.klm.channel.manger.service.OtaService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Booking.com API Integration Service
 * Note: Actual API endpoints and authentication will vary based on Booking.com's partner API documentation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class BookingComService implements OtaService {
    
    private final OtaCredentialRepository credentialRepository;
    private final AvailabilityRepository availabilityRepository;
    private final RateRepository rateRepository;
    private final RoomMappingRepository roomMappingRepository;
    private final RestTemplate restTemplate;
    
    private static final String BOOKING_COM_API_BASE_URL = "https://api.booking.com/v2"; // Placeholder URL
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public boolean syncAvailability(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate) {
        try {
            Optional<OtaCredential> credentialOpt = credentialRepository.findByPropertyIdAndChannelType(propertyId, ChannelType.BOOKING_COM);
            if (credentialOpt.isEmpty() || !credentialOpt.get().getActive()) {
                log.error("Booking.com credentials not found or inactive for property: {}", propertyId);
                return false;
            }
            
            Optional<RoomMapping> mappingOpt = roomMappingRepository.findByRoomIdAndChannelType(roomId, ChannelType.BOOKING_COM);
            if (mappingOpt.isEmpty()) {
                log.error("Room mapping not found for Booking.com, roomId: {}", roomId);
                return false;
            }
            
            OtaCredential credential = credentialOpt.get();
            RoomMapping mapping = mappingOpt.get();
            
            // Fetch availability from database
            List<Availability> availabilities = availabilityRepository.findByRoomIdAndDateRange(roomId, startDate, endDate);
            
            // Transform and send to Booking.com API
            Map<String, Object> requestBody = buildAvailabilityRequest(mapping.getOtaRoomId(), availabilities, startDate, endDate);
            
            HttpHeaders headers = createHeaders(credential);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            String url = BOOKING_COM_API_BASE_URL + "/hotels/" + credential.getOtaPropertyId() + "/availability";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.PUT, request, new ParameterizedTypeReference<Map<String, Object>>() {});
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully synced availability to Booking.com for room: {}", roomId);
                return true;
            }
            
            log.error("Failed to sync availability to Booking.com: {}", response.getStatusCode());
            return false;
            
        } catch (Exception e) {
            log.error("Error syncing availability to Booking.com", e);
            return false;
        }
    }
    
    @Override
    public boolean syncRates(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate) {
        try {
            Optional<OtaCredential> credentialOpt = credentialRepository.findByPropertyIdAndChannelType(propertyId, ChannelType.BOOKING_COM);
            if (credentialOpt.isEmpty() || !credentialOpt.get().getActive()) {
                log.error("Booking.com credentials not found or inactive for property: {}", propertyId);
                return false;
            }
            
            Optional<RoomMapping> mappingOpt = roomMappingRepository.findByRoomIdAndChannelType(roomId, ChannelType.BOOKING_COM);
            if (mappingOpt.isEmpty()) {
                log.error("Room mapping not found for Booking.com, roomId: {}", roomId);
                return false;
            }
            
            OtaCredential credential = credentialOpt.get();
            RoomMapping mapping = mappingOpt.get();
            
            // Fetch rates from database
            List<Rate> rates = rateRepository.findByRoomIdAndChannelTypeAndDateRange(roomId, ChannelType.BOOKING_COM, startDate, endDate);
            
            // Transform and send to Booking.com API
            Map<String, Object> requestBody = buildRateRequest(mapping.getOtaRoomId(), rates, startDate, endDate);
            
            HttpHeaders headers = createHeaders(credential);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            String url = BOOKING_COM_API_BASE_URL + "/hotels/" + credential.getOtaPropertyId() + "/rates";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.PUT, request, new ParameterizedTypeReference<Map<String, Object>>() {});
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully synced rates to Booking.com for room: {}", roomId);
                return true;
            }
            
            log.error("Failed to sync rates to Booking.com: {}", response.getStatusCode());
            return false;
            
        } catch (Exception e) {
            log.error("Error syncing rates to Booking.com", e);
            return false;
        }
    }
    
    @Override
    public List<Booking> fetchBookings(Long propertyId, LocalDate startDate, LocalDate endDate) {
        List<Booking> bookings = new ArrayList<>();
        
        try {
            Optional<OtaCredential> credentialOpt = credentialRepository.findByPropertyIdAndChannelType(propertyId, ChannelType.BOOKING_COM);
            if (credentialOpt.isEmpty() || !credentialOpt.get().getActive()) {
                log.error("Booking.com credentials not found or inactive for property: {}", propertyId);
                return bookings;
            }
            
            OtaCredential credential = credentialOpt.get();
            
            HttpHeaders headers = createHeaders(credential);
            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            String url = BOOKING_COM_API_BASE_URL + "/hotels/" + credential.getOtaPropertyId() + "/bookings" +
                    "?checkin_from=" + startDate.format(DATE_FORMATTER) +
                    "&checkin_to=" + endDate.format(DATE_FORMATTER);
            
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, new ParameterizedTypeReference<Map<String, Object>>() {});
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                // Parse response and convert to Booking entities
                // This is a simplified version - actual implementation would parse the response structure
                log.info("Successfully fetched bookings from Booking.com for property: {}", propertyId);
            }
            
        } catch (Exception e) {
            log.error("Error fetching bookings from Booking.com", e);
        }
        
        return bookings;
    }
    
    @Override
    public boolean confirmBooking(String otaBookingId) {
        // Implementation for confirming booking with Booking.com
        log.info("Confirming booking with Booking.com: {}", otaBookingId);
        return true;
    }
    
    @Override
    public boolean cancelBooking(String otaBookingId, String reason) {
        // Implementation for cancelling booking with Booking.com
        log.info("Cancelling booking with Booking.com: {}, reason: {}", otaBookingId, reason);
        return true;
    }
    
    @Override
    public boolean updateAvailability(Long roomId, List<Availability> availabilities) {
        // Implementation for updating availability
        return syncAvailability(availabilities.get(0).getRoom().getProperty().getId(), roomId, 
                availabilities.get(0).getDate(), availabilities.get(availabilities.size() - 1).getDate());
    }
    
    @Override
    public boolean updateRates(Long roomId, List<Rate> rates) {
        // Implementation for updating rates
        return syncRates(rates.get(0).getRoom().getProperty().getId(), roomId,
                rates.get(0).getDate(), rates.get(rates.size() - 1).getDate());
    }
    
    private HttpHeaders createHeaders(OtaCredential credential) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-API-Key", credential.getApiKey());
        if (credential.getAccessToken() != null) {
            headers.setBearerAuth(credential.getAccessToken());
        }
        return headers;
    }
    
    private Map<String, Object> buildAvailabilityRequest(String otaRoomId, List<Availability> availabilities, 
                                                         LocalDate startDate, LocalDate endDate) {
        Map<String, Object> request = new HashMap<>();
        request.put("room_id", otaRoomId);
        request.put("start_date", startDate.format(DATE_FORMATTER));
        request.put("end_date", endDate.format(DATE_FORMATTER));
        
        List<Map<String, Object>> availabilityData = new ArrayList<>();
        for (Availability availability : availabilities) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", availability.getDate().format(DATE_FORMATTER));
            dayData.put("available_rooms", availability.getAvailableRooms());
            dayData.put("total_rooms", availability.getTotalRooms());
            availabilityData.add(dayData);
        }
        request.put("availability", availabilityData);
        
        return request;
    }
    
    private Map<String, Object> buildRateRequest(String otaRoomId, List<Rate> rates, 
                                                  LocalDate startDate, LocalDate endDate) {
        Map<String, Object> request = new HashMap<>();
        request.put("room_id", otaRoomId);
        request.put("start_date", startDate.format(DATE_FORMATTER));
        request.put("end_date", endDate.format(DATE_FORMATTER));
        
        List<Map<String, Object>> rateData = new ArrayList<>();
        for (Rate rate : rates) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", rate.getDate().format(DATE_FORMATTER));
            dayData.put("rate", rate.getFinalRate());
            dayData.put("currency", rate.getCurrency());
            if (rate.getMinStay() != null) {
                dayData.put("min_stay", rate.getMinStay());
            }
            if (rate.getMaxStay() != null) {
                dayData.put("max_stay", rate.getMaxStay());
            }
            if (rate.getClosedToArrival() != null) {
                dayData.put("closed_to_arrival", rate.getClosedToArrival());
            }
            if (rate.getClosedToDeparture() != null) {
                dayData.put("closed_to_departure", rate.getClosedToDeparture());
            }
            rateData.add(dayData);
        }
        request.put("rates", rateData);
        
        return request;
    }
}

