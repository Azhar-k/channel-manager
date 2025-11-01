package com.klm.channel.manger.entity;

import com.klm.channel.manger.model.ChannelType;
import com.klm.channel.manger.model.SyncStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "sync_logs")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SyncLog {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ChannelType channelType;
    
    private Long propertyId;
    
    @Column(nullable = false)
    private String syncType; // AVAILABILITY, RATE, BOOKING, FULL
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SyncStatus status;
    
    private String message;
    
    private String errorDetails;
    
    private Integer recordsProcessed;
    
    private Integer recordsSuccess;
    
    private Integer recordsFailed;
    
    @Column(nullable = false)
    private LocalDateTime startTime;
    
    private LocalDateTime endTime;
    
    private Long durationMillis;
    
    @PrePersist
    protected void onCreate() {
        startTime = LocalDateTime.now();
    }
}

