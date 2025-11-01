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
public class OtaCredentialDto {
    private Long id;
    
    @NotNull(message = "Property ID is required")
    private Long propertyId;
    
    @NotNull(message = "Channel type is required")
    private ChannelType channelType;
    
    @NotBlank(message = "API Key is required")
    private String apiKey;
    
    private String apiSecret;
    private String accessToken;
    private String refreshToken;
    private String propertyIdOta; // OTA's property ID
    private String additionalConfig;
    private Boolean active;
}

