package com.klm.channel.manger.repository;

import com.klm.channel.manger.entity.Property;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PropertyRepository extends JpaRepository<Property, Long> {
    Optional<Property> findByPmsPropertyId(String pmsPropertyId);
    boolean existsByPmsPropertyId(String pmsPropertyId);
}

