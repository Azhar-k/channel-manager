package com.klm.channel.manger.controller;

import com.klm.channel.manger.dto.*;
import com.klm.channel.manger.entity.*;
import com.klm.channel.manger.repository.*;
import com.klm.channel.manger.service.ChannelManagerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for PMS Integration
 * This controller provides endpoints for the PMS to interact with the channel manager
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/pms")
@RequiredArgsConstructor
public class PmsController {
    
    private final ChannelManagerService channelManagerService;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    
    // Property endpoints
    @PostMapping("/properties")
    public ResponseEntity<ApiResponse<Property>> createProperty(@Valid @RequestBody PropertyDto dto) {
        try {
            Property property = channelManagerService.createProperty(dto);
            return ResponseEntity.ok(ApiResponse.success("Property created successfully", property));
        } catch (Exception e) {
            log.error("Error creating property", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/properties/{pmsPropertyId}")
    public ResponseEntity<ApiResponse<Property>> getProperty(@PathVariable String pmsPropertyId) {
        return propertyRepository.findByPmsPropertyId(pmsPropertyId)
                .map(property -> ResponseEntity.ok(ApiResponse.success(property)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Property not found")));
    }
    
    @GetMapping("/properties")
    public ResponseEntity<ApiResponse<List<Property>>> getAllProperties() {
        List<Property> properties = propertyRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(properties));
    }
    
    // Room endpoints
    @PostMapping("/rooms")
    public ResponseEntity<ApiResponse<Room>> createRoom(@Valid @RequestBody RoomDto dto) {
        try {
            Room room = channelManagerService.createRoom(dto);
            return ResponseEntity.ok(ApiResponse.success("Room created successfully", room));
        } catch (Exception e) {
            log.error("Error creating room", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/properties/{pmsPropertyId}/rooms")
    public ResponseEntity<ApiResponse<List<Room>>> getRoomsByProperty(@PathVariable String pmsPropertyId) {
        List<Room> rooms = roomRepository.findByPmsPropertyId(pmsPropertyId);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
    
    // Availability endpoints
    @PostMapping("/availability")
    public ResponseEntity<ApiResponse<Availability>> updateAvailability(@Valid @RequestBody AvailabilityDto dto) {
        try {
            Availability availability = channelManagerService.updateAvailability(dto);
            return ResponseEntity.ok(ApiResponse.success("Availability updated successfully", availability));
        } catch (Exception e) {
            log.error("Error updating availability", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/availability/bulk")
    public ResponseEntity<ApiResponse<String>> updateAvailabilityBulk(@Valid @RequestBody List<AvailabilityDto> dtos) {
        try {
            for (AvailabilityDto dto : dtos) {
                channelManagerService.updateAvailability(dto);
            }
            return ResponseEntity.ok(ApiResponse.success("Bulk availability updated successfully", null));
        } catch (Exception e) {
            log.error("Error updating bulk availability", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Rate endpoints
    @PostMapping("/rates")
    public ResponseEntity<ApiResponse<Rate>> updateRate(@Valid @RequestBody RateDto dto) {
        try {
            Rate rate = channelManagerService.updateRate(dto);
            return ResponseEntity.ok(ApiResponse.success("Rate updated successfully", rate));
        } catch (Exception e) {
            log.error("Error updating rate", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/rates/bulk")
    public ResponseEntity<ApiResponse<String>> updateRatesBulk(@Valid @RequestBody List<RateDto> dtos) {
        try {
            for (RateDto dto : dtos) {
                channelManagerService.updateRate(dto);
            }
            return ResponseEntity.ok(ApiResponse.success("Bulk rates updated successfully", null));
        } catch (Exception e) {
            log.error("Error updating bulk rates", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Sync endpoints
    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<String>> syncToChannels(
            @RequestParam Long propertyId,
            @RequestParam(required = false) Long roomId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(defaultValue = "FULL") String syncType) {
        
        try {
            if (roomId != null) {
                channelManagerService.syncToAllChannels(propertyId, roomId, startDate, endDate, syncType);
            } else {
                // Sync all rooms for the property
                List<Room> rooms = roomRepository.findByPropertyId(propertyId);
                for (Room room : rooms) {
                    channelManagerService.syncToAllChannels(propertyId, room.getId(), startDate, endDate, syncType);
                }
            }
            return ResponseEntity.ok(ApiResponse.success("Synchronization initiated successfully", null));
        } catch (Exception e) {
            log.error("Error syncing to channels", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @PostMapping("/bookings/fetch")
    public ResponseEntity<ApiResponse<String>> fetchBookings(
            @RequestParam Long propertyId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            channelManagerService.fetchBookingsFromAllChannels(propertyId, startDate, endDate);
            return ResponseEntity.ok(ApiResponse.success("Bookings fetched successfully", null));
        } catch (Exception e) {
            log.error("Error fetching bookings", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookings(
            @RequestParam(required = false) Long propertyId,
            @RequestParam(required = false) Long roomId) {
        
        List<Booking> bookings;
        if (roomId != null) {
            bookings = bookingRepository.findByRoomId(roomId);
        } else if (propertyId != null) {
            // Get all bookings for all rooms in the property
            List<Room> rooms = roomRepository.findByPropertyId(propertyId);
            bookings = rooms.stream()
                    .flatMap(room -> bookingRepository.findByRoomId(room.getId()).stream())
                    .toList();
        } else {
            bookings = bookingRepository.findAll();
        }
        
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }
    
    // OTA Credential endpoints
    @PostMapping("/ota-credentials")
    public ResponseEntity<ApiResponse<OtaCredential>> saveOtaCredential(@Valid @RequestBody OtaCredentialDto dto) {
        try {
            OtaCredential credential = channelManagerService.saveOtaCredential(dto);
            return ResponseEntity.ok(ApiResponse.success("OTA credential saved successfully", credential));
        } catch (Exception e) {
            log.error("Error saving OTA credential", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    // Room Mapping endpoints
    @PostMapping("/room-mappings")
    public ResponseEntity<ApiResponse<RoomMapping>> createRoomMapping(@Valid @RequestBody RoomMappingDto dto) {
        try {
            RoomMapping mapping = channelManagerService.createRoomMapping(dto);
            return ResponseEntity.ok(ApiResponse.success("Room mapping created successfully", mapping));
        } catch (Exception e) {
            log.error("Error creating room mapping", e);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
}

