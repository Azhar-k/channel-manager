package com.klm.channel.manger.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityDto {
    private Long id;
    
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotNull(message = "Date is required")
    private LocalDate date;
    
    @NotNull(message = "Available rooms is required")
    @PositiveOrZero(message = "Available rooms must be zero or positive")
    private Integer availableRooms;
    
    @NotNull(message = "Total rooms is required")
    @PositiveOrZero(message = "Total rooms must be zero or positive")
    private Integer totalRooms;
}

