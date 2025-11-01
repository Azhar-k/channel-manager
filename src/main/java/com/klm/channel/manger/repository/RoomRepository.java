package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {
    Optional<Room> findByPmsRoomId(String pmsRoomId);
    List<Room> findByPropertyId(Long propertyId);
    @Query("SELECT r FROM Room r WHERE r.property.pmsPropertyId = :pmsPropertyId AND r.active = true")
    List<Room> findByPmsPropertyId(@Param("pmsPropertyId") String pmsPropertyId);
}

