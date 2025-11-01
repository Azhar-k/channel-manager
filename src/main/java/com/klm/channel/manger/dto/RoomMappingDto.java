package com.klm.channel.manger.dto;

import com.klm.channel.manger.model.ChannelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomMappingDto {
    private Long id;
    
    @NotNull(message = "Room ID is required")
    private Long roomId;
    
    @NotNull(message = "Channel type is required")
    private ChannelType channelType;
    
    @NotBlank(message = "OTA Room ID is required")
    private String otaRoomId;
    
    private String otaRoomName;
    private Boolean active;
}

