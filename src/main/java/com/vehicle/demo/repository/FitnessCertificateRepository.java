package com.vehicle.demo.repository;

import com.vehicle.demo.entity.FitnessCertificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FitnessCertificateRepository extends JpaRepository<FitnessCertificate, Long> {

    // ✅ vehicle_Id → tells Spring to traverse vehicle object then get id
    Optional<FitnessCertificate> findByVehicle_Id(Long vehicleId);

    FitnessCertificate findTopByVehicle_IdOrderByExpiryDateDesc(Long vehicleId);
}