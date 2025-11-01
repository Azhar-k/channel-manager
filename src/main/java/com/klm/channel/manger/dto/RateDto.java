package com.klm.channel.manger.dto;

import com.klm.channel.manger.model.ChannelType;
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
public class RateDto {
    private Long id;
    
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotNull(message = "Channel type is required")
    private ChannelType channelType;
    
    @NotNull(message = "Date is required")
    private LocalDate date;
    
    @NotNull(message = "Base rate is required")
    @Positive(message = "Base rate must be positive")
    private BigDecimal baseRate;
    
    private BigDecimal finalRate;
    private String currency;
    private Integer minStay;
    private Integer maxStay;
    private Boolean closedToArrival;
    private Boolean closedToDeparture;
}

