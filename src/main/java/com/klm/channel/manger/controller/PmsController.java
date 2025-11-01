package com.klm.channel.manger.controller;

import com.klm.channel.manger.dto.*;
import com.klm.channel.manger.entity.*;
import com.klm.channel.manger.repository.*;
import com.klm.channel.manger.service.ChannelManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "PMS Integration API", description = "APIs for Property Management System integration with channel manager")
public class PmsController {
    
    private final ChannelManagerService channelManagerService;
    private final PropertyRepository propertyRepository;
    private final RoomRepository roomRepository;
    private final BookingRepository bookingRepository;
    
    // Property endpoints
    @Operation(summary = "Create a new property", description = "Register a new property in the channel manager system")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Property created successfully",
                    content = @Content(schema = @Schema(implementation = Property.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data")
    })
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
    
    @Operation(summary = "Get property by PMS ID", description = "Retrieve a property using its PMS property ID")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Property found",
                    content = @Content(schema = @Schema(implementation = Property.class))),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Property not found")
    })
    @GetMapping("/properties/{pmsPropertyId}")
    public ResponseEntity<ApiResponse<Property>> getProperty(
            @Parameter(description = "PMS Property ID", required = true) @PathVariable String pmsPropertyId) {
        return propertyRepository.findByPmsPropertyId(pmsPropertyId)
                .map(property -> ResponseEntity.ok(ApiResponse.success(property)))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(ApiResponse.error("Property not found")));
    }
    
    @Operation(summary = "Get all properties", description = "Retrieve a list of all registered properties")
    @GetMapping("/properties")
    public ResponseEntity<ApiResponse<List<Property>>> getAllProperties() {
        List<Property> properties = propertyRepository.findAll();
        return ResponseEntity.ok(ApiResponse.success(properties));
    }
    
    // Room endpoints
    @Operation(summary = "Create a new room", description = "Register a new room type for a property")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Room created successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Invalid input data")
    })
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
    
    @Operation(summary = "Get rooms by property", description = "Retrieve all rooms for a specific property")
    @GetMapping("/properties/{pmsPropertyId}/rooms")
    public ResponseEntity<ApiResponse<List<Room>>> getRoomsByProperty(
            @Parameter(description = "PMS Property ID", required = true) @PathVariable String pmsPropertyId) {
        List<Room> rooms = roomRepository.findByPmsPropertyId(pmsPropertyId);
        return ResponseEntity.ok(ApiResponse.success(rooms));
    }
    
    // Availability endpoints
    @Operation(summary = "Update availability", description = "Update room availability for a specific date")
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
    
    @Operation(summary = "Bulk update availability", description = "Update availability for multiple dates at once")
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
    @Operation(summary = "Update rate", description = "Update room rate for a specific date and channel")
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
    
    @Operation(summary = "Bulk update rates", description = "Update rates for multiple dates at once")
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
    @Operation(summary = "Sync to channels", description = "Synchronize availability and/or rates to all connected OTA channels")
    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<String>> syncToChannels(
            @Parameter(description = "Property ID", required = true) @RequestParam Long propertyId,
            @Parameter(description = "Room ID (optional, if not provided all rooms will be synced)") @RequestParam(required = false) Long roomId,
            @Parameter(description = "Start date (ISO format: yyyy-MM-dd)", required = true) @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (ISO format: yyyy-MM-dd)", required = true) @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Sync type: AVAILABILITY, RATE, or FULL (default: FULL)") @RequestParam(defaultValue = "FULL") String syncType) {
        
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
    
    @Operation(summary = "Fetch bookings from channels", description = "Manually trigger fetching of bookings from all connected OTA channels")
    @PostMapping("/bookings/fetch")
    public ResponseEntity<ApiResponse<String>> fetchBookings(
            @Parameter(description = "Property ID", required = true) @RequestParam Long propertyId,
            @Parameter(description = "Start date (ISO format: yyyy-MM-dd)", required = true) @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (ISO format: yyyy-MM-dd)", required = true) @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        
        try {
            channelManagerService.fetchBookingsFromAllChannels(propertyId, startDate, endDate);
            return ResponseEntity.ok(ApiResponse.success("Bookings fetched successfully", null));
        } catch (Exception e) {
            log.error("Error fetching bookings", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @Operation(summary = "Get bookings", description = "Retrieve bookings, optionally filtered by property or room")
    @GetMapping("/bookings")
    public ResponseEntity<ApiResponse<List<Booking>>> getBookings(
            @Parameter(description = "Property ID (optional)") @RequestParam(required = false) Long propertyId,
            @Parameter(description = "Room ID (optional)") @RequestParam(required = false) Long roomId) {
        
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
    @Operation(summary = "Save OTA credentials", description = "Configure OTA API credentials for a property")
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
    @Operation(summary = "Create room mapping", description = "Map a PMS room to an OTA-specific room type")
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

