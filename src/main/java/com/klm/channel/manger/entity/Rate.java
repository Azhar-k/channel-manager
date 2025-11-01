package com.klm.channel.manger.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "rates", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"room_id", "date", "channel_type"})
})
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Rate {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;
    
    @Enumerated(EnumType.STRING)
    @Column(name = "channel_type", nullable = false)
    private com.klm.channel.manger.model.ChannelType channelType;
    
    @Column(nullable = false)
    private LocalDate date;
    
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal baseRate;
    
    @Column(precision = 10, scale = 2)
    private BigDecimal finalRate;
    
    private String currency = "USD";
    
    private Integer minStay;
    
    private Integer maxStay;
    
    private Boolean closedToArrival;
    
    private Boolean closedToDeparture;
    
    private LocalDateTime lastSyncedAt;
    
    @Column(nullable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (finalRate == null) {
            finalRate = baseRate;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}

