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
 * Agoda API Integration Service
 * Note: Actual API endpoints and authentication will vary based on Agoda's partner API documentation
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgodaService implements OtaService {
    
    private final OtaCredentialRepository credentialRepository;
    private final AvailabilityRepository availabilityRepository;
    private final RateRepository rateRepository;
    private final RoomMappingRepository roomMappingRepository;
    private final RestTemplate restTemplate;
    
    private static final String AGODA_API_BASE_URL = "https://api.agoda.com/v1"; // Placeholder URL
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    
    @Override
    public boolean syncAvailability(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate) {
        try {
            Optional<OtaCredential> credentialOpt = credentialRepository.findByPropertyIdAndChannelType(propertyId, ChannelType.AGODA);
            if (credentialOpt.isEmpty() || !credentialOpt.get().getActive()) {
                log.error("Agoda credentials not found or inactive for property: {}", propertyId);
                return false;
            }
            
            Optional<RoomMapping> mappingOpt = roomMappingRepository.findByRoomIdAndChannelType(roomId, ChannelType.AGODA);
            if (mappingOpt.isEmpty()) {
                log.error("Room mapping not found for Agoda, roomId: {}", roomId);
                return false;
            }
            
            OtaCredential credential = credentialOpt.get();
            RoomMapping mapping = mappingOpt.get();
            
            List<Availability> availabilities = availabilityRepository.findByRoomIdAndDateRange(roomId, startDate, endDate);
            
            Map<String, Object> requestBody = buildAvailabilityRequest(mapping.getOtaRoomId(), availabilities, startDate, endDate);
            
            HttpHeaders headers = createHeaders(credential);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            String url = AGODA_API_BASE_URL + "/properties/" + credential.getOtaPropertyId() + "/inventory";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.PUT, request, new ParameterizedTypeReference<Map<String, Object>>() {});
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully synced availability to Agoda for room: {}", roomId);
                return true;
            }
            
            log.error("Failed to sync availability to Agoda: {}", response.getStatusCode());
            return false;
            
        } catch (Exception e) {
            log.error("Error syncing availability to Agoda", e);
            return false;
        }
    }
    
    @Override
    public boolean syncRates(Long propertyId, Long roomId, LocalDate startDate, LocalDate endDate) {
        try {
            Optional<OtaCredential> credentialOpt = credentialRepository.findByPropertyIdAndChannelType(propertyId, ChannelType.AGODA);
            if (credentialOpt.isEmpty() || !credentialOpt.get().getActive()) {
                log.error("Agoda credentials not found or inactive for property: {}", propertyId);
                return false;
            }
            
            Optional<RoomMapping> mappingOpt = roomMappingRepository.findByRoomIdAndChannelType(roomId, ChannelType.AGODA);
            if (mappingOpt.isEmpty()) {
                log.error("Room mapping not found for Agoda, roomId: {}", roomId);
                return false;
            }
            
            OtaCredential credential = credentialOpt.get();
            RoomMapping mapping = mappingOpt.get();
            
            List<Rate> rates = rateRepository.findByRoomIdAndChannelTypeAndDateRange(roomId, ChannelType.AGODA, startDate, endDate);
            
            Map<String, Object> requestBody = buildRateRequest(mapping.getOtaRoomId(), rates, startDate, endDate);
            
            HttpHeaders headers = createHeaders(credential);
            HttpEntity<Map<String, Object>> request = new HttpEntity<>(requestBody, headers);
            
            String url = AGODA_API_BASE_URL + "/properties/" + credential.getOtaPropertyId() + "/pricing";
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.PUT, request, new ParameterizedTypeReference<Map<String, Object>>() {});
            
            if (response.getStatusCode().is2xxSuccessful()) {
                log.info("Successfully synced rates to Agoda for room: {}", roomId);
                return true;
            }
            
            log.error("Failed to sync rates to Agoda: {}", response.getStatusCode());
            return false;
            
        } catch (Exception e) {
            log.error("Error syncing rates to Agoda", e);
            return false;
        }
    }
    
    @Override
    public List<Booking> fetchBookings(Long propertyId, LocalDate startDate, LocalDate endDate) {
        List<Booking> bookings = new ArrayList<>();
        
        try {
            Optional<OtaCredential> credentialOpt = credentialRepository.findByPropertyIdAndChannelType(propertyId, ChannelType.AGODA);
            if (credentialOpt.isEmpty() || !credentialOpt.get().getActive()) {
                log.error("Agoda credentials not found or inactive for property: {}", propertyId);
                return bookings;
            }
            
            OtaCredential credential = credentialOpt.get();
            
            HttpHeaders headers = createHeaders(credential);
            HttpEntity<Void> request = new HttpEntity<>(headers);
            
            String url = AGODA_API_BASE_URL + "/properties/" + credential.getOtaPropertyId() + "/reservations" +
                    "?check_in_from=" + startDate.format(DATE_FORMATTER) +
                    "&check_in_to=" + endDate.format(DATE_FORMATTER);
            
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    url, HttpMethod.GET, request, new ParameterizedTypeReference<Map<String, Object>>() {});
            
            if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
                log.info("Successfully fetched bookings from Agoda for property: {}", propertyId);
            }
            
        } catch (Exception e) {
            log.error("Error fetching bookings from Agoda", e);
        }
        
        return bookings;
    }
    
    @Override
    public boolean confirmBooking(String otaBookingId) {
        log.info("Confirming booking with Agoda: {}", otaBookingId);
        return true;
    }
    
    @Override
    public boolean cancelBooking(String otaBookingId, String reason) {
        log.info("Cancelling booking with Agoda: {}, reason: {}", otaBookingId, reason);
        return true;
    }
    
    @Override
    public boolean updateAvailability(Long roomId, List<Availability> availabilities) {
        return syncAvailability(availabilities.get(0).getRoom().getProperty().getId(), roomId, 
                availabilities.get(0).getDate(), availabilities.get(availabilities.size() - 1).getDate());
    }
    
    @Override
    public boolean updateRates(Long roomId, List<Rate> rates) {
        return syncRates(rates.get(0).getRoom().getProperty().getId(), roomId,
                rates.get(0).getDate(), rates.get(rates.size() - 1).getDate());
    }
    
    private HttpHeaders createHeaders(OtaCredential credential) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("X-Agoda-API-Key", credential.getApiKey());
        if (credential.getApiSecret() != null) {
            headers.set("X-Agoda-API-Secret", credential.getApiSecret());
        }
        return headers;
    }
    
    private Map<String, Object> buildAvailabilityRequest(String otaRoomId, List<Availability> availabilities, 
                                                         LocalDate startDate, LocalDate endDate) {
        Map<String, Object> request = new HashMap<>();
        request.put("room_type_id", otaRoomId);
        request.put("start_date", startDate.format(DATE_FORMATTER));
        request.put("end_date", endDate.format(DATE_FORMATTER));
        
        List<Map<String, Object>> inventoryData = new ArrayList<>();
        for (Availability availability : availabilities) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", availability.getDate().format(DATE_FORMATTER));
            dayData.put("available_units", availability.getAvailableRooms());
            dayData.put("total_units", availability.getTotalRooms());
            inventoryData.add(dayData);
        }
        request.put("inventory", inventoryData);
        
        return request;
    }
    
    private Map<String, Object> buildRateRequest(String otaRoomId, List<Rate> rates, 
                                                  LocalDate startDate, LocalDate endDate) {
        Map<String, Object> request = new HashMap<>();
        request.put("room_type_id", otaRoomId);
        request.put("start_date", startDate.format(DATE_FORMATTER));
        request.put("end_date", endDate.format(DATE_FORMATTER));
        
        List<Map<String, Object>> pricingData = new ArrayList<>();
        for (Rate rate : rates) {
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", rate.getDate().format(DATE_FORMATTER));
            dayData.put("price", rate.getFinalRate());
            dayData.put("currency_code", rate.getCurrency());
            if (rate.getMinStay() != null) {
                dayData.put("minimum_nights", rate.getMinStay());
            }
            pricingData.add(dayData);
        }
        request.put("pricing", pricingData);
        
        return request;
    }
}

