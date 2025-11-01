package com.klm.channel.manger.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertyDto {
    private Long id;
    
    @NotBlank(message = "PMS Property ID is required")
    private String pmsPropertyId;
    
    @NotBlank(message = "Property name is required")
    private String name;
    
    private String description;
    private String address;
    private String city;
    private String country;
    private String postalCode;
    private Double latitude;
    private Double longitude;
    private Integer starRating;
    private Boolean active;
}

