package com.example.monitoring.repository;

import com.example.monitoring.entity.HourlyEnergy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface HourlyEnergyRepository extends JpaRepository<HourlyEnergy, UUID> {
    @Query("SELECT h FROM HourlyEnergy h WHERE h.deviceId = :deviceId AND DATE(h.hourStart) = :day")
    List<HourlyEnergy> findForDay(@Param("deviceId") UUID deviceId, @Param("day") LocalDate day);

}