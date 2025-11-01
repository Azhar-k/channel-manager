package com.klm.channel.manger.scheduler;

import com.klm.channel.manger.entity.OtaCredential;
import com.klm.channel.manger.entity.Room;
import com.klm.channel.manger.entity.SyncLog;
import com.klm.channel.manger.model.ChannelType;
import com.klm.channel.manger.model.SyncStatus;
import com.klm.channel.manger.repository.*;
import com.klm.channel.manger.service.ChannelManagerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Scheduled tasks for automatic synchronization
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SyncScheduler {
    
    private final OtaCredentialRepository credentialRepository;
    private final RoomRepository roomRepository;
    private final SyncLogRepository syncLogRepository;
    private final ChannelManagerService channelManagerService;
    
    /**
     * Sync availability and rates every hour
     */
    @Scheduled(cron = "0 0 * * * ?") // Every hour
    public void syncAvailabilityAndRates() {
        log.info("Starting scheduled sync for availability and rates");
        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(365); // Sync next 365 days
        
        List<OtaCredential> activeCredentials = credentialRepository.findAll().stream()
                .filter(OtaCredential::getActive)
                .toList();
        
        for (OtaCredential credential : activeCredentials) {
            SyncLog syncLog = createSyncLog(credential.getChannelType(), credential.getProperty().getId(), "FULL");
            
            try {
                List<Room> rooms = roomRepository.findByPropertyId(credential.getProperty().getId());
                int successCount = 0;
                int failCount = 0;
                
                for (Room room : rooms) {
                    try {
                        channelManagerService.syncToAllChannels(
                                credential.getProperty().getId(),
                                room.getId(),
                                startDate,
                                endDate,
                                "FULL"
                        );
                        successCount++;
                    } catch (Exception e) {
                        log.error("Error syncing room {} to {}", room.getId(), credential.getChannelType(), e);
                        failCount++;
                    }
                }
                
                updateSyncLog(syncLog, SyncStatus.SUCCESS, 
                        String.format("Synced %d rooms successfully, %d failed", successCount, failCount),
                        successCount + failCount, successCount, failCount);
                
            } catch (Exception e) {
                log.error("Error in scheduled sync for {}", credential.getChannelType(), e);
                updateSyncLog(syncLog, SyncStatus.FAILED, e.getMessage(), 0, 0, 0);
            }
        }
    }
    
    /**
     * Fetch bookings from all channels every 2 minutes
     * Reduced from 15 minutes to minimize double-booking risk
     * Note: Webhooks (if available) provide real-time updates, this is a fallback
     */
    @Scheduled(cron = "0 */2 * * * ?") // Every 2 minutes (reduced from 15 to minimize risk)
    public void fetchBookings() {
        log.info("Starting scheduled booking fetch");
        
        LocalDate startDate = LocalDate.now().minusDays(1);
        LocalDate endDate = LocalDate.now().plusDays(365);
        
        List<OtaCredential> activeCredentials = credentialRepository.findAll().stream()
                .filter(OtaCredential::getActive)
                .toList();
        
        for (OtaCredential credential : activeCredentials) {
            try {
                channelManagerService.fetchBookingsFromAllChannels(
                        credential.getProperty().getId(),
                        startDate,
                        endDate
                );
                log.info("Successfully fetched bookings for {} - {}", 
                        credential.getChannelType(), credential.getProperty().getId());
            } catch (Exception e) {
                log.error("Error fetching bookings for {} - {}", 
                        credential.getChannelType(), credential.getProperty().getId(), e);
            }
        }
    }
    
    /**
     * Sync availability updates more frequently (every 2 minutes)
     * Reduced from 15 minutes to keep availability synchronized more often
     */
    @Scheduled(cron = "0 */2 * * * ?") // Every 2 minutes (reduced from 15)
    public void syncAvailabilityUpdates() {
        log.info("Starting scheduled availability sync");
        
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = LocalDate.now().plusDays(90);
        
        List<OtaCredential> activeCredentials = credentialRepository.findAll().stream()
                .filter(OtaCredential::getActive)
                .toList();
        
        for (OtaCredential credential : activeCredentials) {
            try {
                List<Room> rooms = roomRepository.findByPropertyId(credential.getProperty().getId());
                for (Room room : rooms) {
                    channelManagerService.syncToAllChannels(
                            credential.getProperty().getId(),
                            room.getId(),
                            startDate,
                            endDate,
                            "AVAILABILITY"
                    );
                }
            } catch (Exception e) {
                log.error("Error in scheduled availability sync for {}", credential.getChannelType(), e);
            }
        }
    }
    
    private SyncLog createSyncLog(ChannelType channelType, Long propertyId, String syncType) {
        SyncLog syncLog = new SyncLog();
        syncLog.setChannelType(channelType);
        syncLog.setPropertyId(propertyId);
        syncLog.setSyncType(syncType);
        syncLog.setStatus(SyncStatus.IN_PROGRESS);
        syncLog.setStartTime(LocalDateTime.now());
        return syncLogRepository.save(syncLog);
    }
    
    private void updateSyncLog(SyncLog syncLog, SyncStatus status, String message, 
                               Integer recordsProcessed, Integer recordsSuccess, Integer recordsFailed) {
        syncLog.setStatus(status);
        syncLog.setMessage(message);
        syncLog.setEndTime(LocalDateTime.now());
        syncLog.setRecordsProcessed(recordsProcessed);
        syncLog.setRecordsSuccess(recordsSuccess);
        syncLog.setRecordsFailed(recordsFailed);
        if (syncLog.getStartTime() != null && syncLog.getEndTime() != null) {
            syncLog.setDurationMillis(
                    java.time.Duration.between(syncLog.getStartTime(), syncLog.getEndTime()).toMillis()
            );
        }
        syncLogRepository.save(syncLog);
    }
}

