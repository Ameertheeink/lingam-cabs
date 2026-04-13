package com.vehicle.demo.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "fitness_certificate")
public class FitnessCertificate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ Proper relationship
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "vehicle_id", nullable = false)
    private Vehicle vehicle;

    private LocalDate issueDate;
    private LocalDate expiryDate;

    private String documentPath;
    private String documentType;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // ✅ Helper to get vehicleId directly
    public Long getVehicleId() {
        return vehicle != null ? vehicle.getId() : null;
    }
}