package com.klm.channel.manger.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomDto {
    private Long id;
    
    @NotBlank(message = "PMS Room ID is required")
    private String pmsRoomId;
    
    @NotBlank(message = "Room name is required")
    private String name;
    
    private String description;
    
    @NotNull(message = "Total rooms is required")
    @Positive(message = "Total rooms must be positive")
    private Integer totalRooms;
    
    @NotNull(message = "Max occupancy is required")
    @Positive(message = "Max occupancy must be positive")
    private Integer maxOccupancy;
    
    private Integer bedCount;
    private String bedType;
    private Double sizeInSquareMeters;
    private Boolean active;
    
    @NotBlank(message = "PMS Property ID is required")
    private String pmsPropertyId;
}

