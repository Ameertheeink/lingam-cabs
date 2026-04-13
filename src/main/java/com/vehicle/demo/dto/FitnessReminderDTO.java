package com.vehicle.demo.dto;



import com.vehicle.demo.enums.CertificateStatus;
import com.vehicle.demo.enums.ReminderStatus;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Data
@Builder
@Getter
@Setter
public class FitnessReminderDTO {

    private Long vehicleId;
    private String vehicleNumber;
    private long remainingDays;
    private LocalDate expiryDate;
    private ReminderStatus status;
}