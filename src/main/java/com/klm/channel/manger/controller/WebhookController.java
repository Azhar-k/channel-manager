package com.klm.channel.manger.controller;

import com.klm.channel.manger.dto.ApiResponse;
import com.klm.channel.manger.model.ChannelType;
import com.klm.channel.manger.service.ChannelManagerService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Webhook controller for receiving real-time booking notifications from OTAs
 * This helps reduce double-booking risk by processing bookings immediately
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/webhooks")
@RequiredArgsConstructor
@Tag(name = "Webhook API", description = "Webhook endpoints for receiving real-time booking notifications from OTAs")
public class WebhookController {
    
    private final ChannelManagerService channelManagerService;
    
    /**
     * Webhook endpoint for Booking.com booking notifications
     */
    @Operation(summary = "Booking.com webhook", description = "Receives real-time booking notifications from Booking.com")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Webhook processed successfully"),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "500", description = "Error processing webhook")
    })
    @PostMapping("/booking-com/booking")
    public ResponseEntity<ApiResponse<String>> handleBookingComWebhook(
            @Parameter(description = "Webhook payload from Booking.com", required = true) @RequestBody Map<String, Object> payload,
            @Parameter(description = "Webhook signature for verification") @RequestHeader(value = "X-Booking-Webhook-Signature", required = false) String signature) {
        
        try {
            log.info("Received Booking.com webhook: {}", payload);
            
            // TODO: Validate webhook signature for security
            // validateSignature(signature, payload);
            
            // Process booking immediately (same logic as scheduler but real-time)
            processBookingFromWebhook(payload, ChannelType.BOOKING_COM);
            
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully", null));
        } catch (Exception e) {
            log.error("Error processing Booking.com webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to process webhook: " + e.getMessage()));
        }
    }
    
    /**
     * Webhook endpoint for Agoda booking notifications
     */
    @Operation(summary = "Agoda webhook", description = "Receives real-time booking notifications from Agoda")
    @PostMapping("/agoda/booking")
    public ResponseEntity<ApiResponse<String>> handleAgodaWebhook(
            @Parameter(description = "Webhook payload from Agoda", required = true) @RequestBody Map<String, Object> payload,
            @Parameter(description = "Webhook signature for verification") @RequestHeader(value = "X-Agoda-Webhook-Signature", required = false) String signature) {
        
        try {
            log.info("Received Agoda webhook: {}", payload);
            
            // TODO: Validate webhook signature for security
            // validateSignature(signature, payload);
            
            processBookingFromWebhook(payload, ChannelType.AGODA);
            
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully", null));
        } catch (Exception e) {
            log.error("Error processing Agoda webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to process webhook: " + e.getMessage()));
        }
    }
    
    /**
     * Webhook endpoint for Goibibo booking notifications
     */
    @Operation(summary = "Goibibo webhook", description = "Receives real-time booking notifications from Goibibo")
    @PostMapping("/goibibo/booking")
    public ResponseEntity<ApiResponse<String>> handleGoibiboWebhook(
            @Parameter(description = "Webhook payload from Goibibo", required = true) @RequestBody Map<String, Object> payload,
            @Parameter(description = "Webhook signature for verification") @RequestHeader(value = "X-Goibibo-Webhook-Signature", required = false) String signature) {
        
        try {
            log.info("Received Goibibo webhook: {}", payload);
            
            // TODO: Validate webhook signature for security
            // validateSignature(signature, payload);
            
            processBookingFromWebhook(payload, ChannelType.GOIBIBO);
            
            return ResponseEntity.ok(ApiResponse.success("Webhook processed successfully", null));
        } catch (Exception e) {
            log.error("Error processing Goibibo webhook", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Failed to process webhook: " + e.getMessage()));
        }
    }
    
    /**
     * Process booking from webhook payload
     * This needs to parse the OTA-specific payload format and create/update booking
     */
    private void processBookingFromWebhook(Map<String, Object> payload, ChannelType channelType) {
        // TODO: Parse payload based on OTA format
        // The actual implementation depends on each OTA's webhook payload structure
        
        // Example structure (this will vary by OTA):
        // - Extract booking ID, property ID, room ID, dates, number of rooms
        // - Create Booking entity
        // - Call channelManagerService methods to update availability and sync
        
        log.info("Processing booking from {} webhook - payload structure will be OTA-specific", channelType);
        
        // Placeholder: Actual implementation would:
        // 1. Parse payload to extract booking details
        // 2. Find or create Booking entity
        // 3. Save booking
        // 4. Update availability (same as fetchBookingsFromAllChannels does)
        // 5. Sync to other channels
        
        // For now, this is a placeholder that shows the structure
        // You'll need to implement based on actual OTA webhook payload formats
    }
}

