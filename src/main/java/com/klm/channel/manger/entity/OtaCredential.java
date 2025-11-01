package com.klm.channel.manger.entity;

import com.klm.channel.manger.model.ChannelType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "ota_credentials", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"property_id", "channel_type"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OtaCredential {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "property_id", nullable = false)
    private Property property;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "channel_type", nullable = false)
    private ChannelType channelType;
    
    @Column(nullable = false)
    private String apiKey;
    
    private String apiSecret;
    
    private String accessToken;
    
    private String refreshToken;
    
    private LocalDateTime tokenExpiresAt;
    
    @Column(name = "ota_property_id")
    private String otaPropertyId; // OTA's property ID (not our property, but OTA's internal ID)
    
    private String additionalConfig; // JSON string for channel-specific config
    
    @Column(nullable = false)
    private Boolean active = true;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

