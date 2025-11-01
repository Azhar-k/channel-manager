package com.klm.channel.manger.dto;

import com.klm.channel.manger.model.BookingStatus;
import com.klm.channel.manger.model.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingDto {
    private Long id;
    
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotBlank(message = "PMS Booking ID is required")
    private String pmsBookingId;
    
    @NotNull(message = "Channel type is required")
    private ChannelType channelType;
    
    @NotBlank(message = "OTA Booking ID is required")
    private String otaBookingId;
    
    @NotBlank(message = "Guest name is required")
    private String guestName;
    
    private String guestEmail;
    private String guestPhone;
    
    @NotNull(message = "Check-in date is required")
    private LocalDate checkIn;
    
    @NotNull(message = "Check-out date is required")
    private LocalDate checkOut;
    
    @NotNull(message = "Number of rooms is required")
    @Positive(message = "Number of rooms must be positive")
    private Integer numberOfRooms;
    
    @NotNull(message = "Number of guests is required")
    @Positive(message = "Number of guests must be positive")
    private Integer numberOfGuests;
    
    @NotNull(message = "Total amount is required")
    @Positive(message = "Total amount must be positive")
    private BigDecimal totalAmount;
    
    private String currency;
    private BookingStatus status;
    private String specialRequests;
}

