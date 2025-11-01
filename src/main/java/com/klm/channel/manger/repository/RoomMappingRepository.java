package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.RoomMapping;
import com.klm.channel.manger.model.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomMappingRepository extends JpaRepository<RoomMapping, Long> {
    Optional<RoomMapping> findByRoomIdAndChannelType(Long roomId, ChannelType channelType);
    List<RoomMapping> findByRoomId(Long roomId);
    List<RoomMapping> findByChannelType(ChannelType channelType);
}

