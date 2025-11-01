package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.SyncLog;
import com.klm.channel.manger.model.ChannelType;
import com.klm.channel.manger.model.SyncStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SyncLogRepository extends JpaRepository<SyncLog, Long> {
    List<SyncLog> findByChannelType(ChannelType channelType);
    List<SyncLog> findByChannelTypeAndStatus(ChannelType channelType, SyncStatus status);
    List<SyncLog> findByStartTimeAfter(LocalDateTime startTime);
}

