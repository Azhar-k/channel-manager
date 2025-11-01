package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.OtaCredential;
import com.klm.channel.manger.model.ChannelType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OtaCredentialRepository extends JpaRepository<OtaCredential, Long> {
    Optional<OtaCredential> findByPropertyIdAndChannelType(Long propertyId, ChannelType channelType);
    List<OtaCredential> findByPropertyId(Long propertyId);
    List<OtaCredential> findByChannelTypeAndActive(ChannelType channelType, Boolean active);
}

