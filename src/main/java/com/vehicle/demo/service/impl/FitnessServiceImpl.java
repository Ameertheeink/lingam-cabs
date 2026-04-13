package com.vehicle.demo.service.impl;

import com.vehicle.demo.dto.FitnessReminderDTO;
import com.vehicle.demo.dto.FitnessRequestDTO;
import com.vehicle.demo.dto.FitnessResponseDTO;
import com.vehicle.demo.entity.FitnessCertificate;
import com.vehicle.demo.entity.Vehicle;
import com.vehicle.demo.enums.CertificateStatus;
import com.vehicle.demo.enums.ReminderStatus;
import com.vehicle.demo.repository.FitnessCertificateRepository;
import com.vehicle.demo.repository.VehicleRepository;
import com.vehicle.demo.service.FitnessService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class FitnessServiceImpl implements FitnessService {

    private final FitnessCertificateRepository fitnessRepository;
    private final VehicleRepository vehicleRepository;

    // 👉 change folder as per your project
    private final String UPLOAD_DIR = "uploads/fitness/";

    // ✅ CREATE
    @Override
    public FitnessResponseDTO create(FitnessRequestDTO dto) {

        Vehicle vehicle = vehicleRepository.findById(dto.getVehicleId())
                .orElseThrow(() -> new RuntimeException("Vehicle not found"));

        if (fitnessRepository.findByVehicle_Id(dto.getVehicleId()).isPresent()) {
            throw new RuntimeException("Fitness already exists for this vehicle");
        }

        FitnessCertificate cert = new FitnessCertificate();
        cert.setVehicle(vehicle);          // ✅ set vehicle object
        cert.setIssueDate(dto.getIssueDate());
        cert.setExpiryDate(dto.getExpiryDate());
        cert.setCreatedAt(LocalDateTime.now());

        return mapToDTO(fitnessRepository.save(cert));
    }


    // ✅ GET
    @Override
    public FitnessResponseDTO getByVehicleId(Long vehicleId) {

        FitnessCertificate cert = fitnessRepository.findByVehicle_Id(vehicleId)
                .orElseThrow(() -> new RuntimeException("Fitness not found"));

        return mapToDTO(cert);
    }

    // ✅ UPDATE
    @Override
    public FitnessResponseDTO update(Long id, FitnessRequestDTO dto) {

        FitnessCertificate cert = fitnessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fitness not found"));

        cert.setIssueDate(dto.getIssueDate());
        cert.setExpiryDate(dto.getExpiryDate());
        cert.setUpdatedAt(LocalDateTime.now());

        return mapToDTO(fitnessRepository.save(cert));
    }

    // ✅ DELETE (WITH FILE DELETE)
    @Override
    public void delete(Long id) {

        FitnessCertificate cert = fitnessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fitness not found"));

        // delete file
        if (cert.getDocumentPath() != null) {
            new File(cert.getDocumentPath()).delete();
        }

        fitnessRepository.delete(cert);
    }

    // ✅ UPLOAD DOCUMENT (REPLACE OLD)
    @Override
    public void uploadDocument(Long id, MultipartFile file) {

        FitnessCertificate cert = fitnessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fitness not found"));

        try {
            // create folder if not exists
            File dir = new File(UPLOAD_DIR);
            if (!dir.exists()) dir.mkdirs();

            // delete old file
            if (cert.getDocumentPath() != null) {
                new File(cert.getDocumentPath()).delete();
            }

            // generate unique filename
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();

            String filePath = UPLOAD_DIR + fileName;

            // save file
            Files.write(Paths.get(filePath), file.getBytes());

            cert.setDocumentPath(filePath);
            cert.setDocumentType(file.getContentType());

            fitnessRepository.save(cert);

        } catch (IOException e) {
            throw new RuntimeException("File upload failed", e);
        }
    }

    // ✅ DOWNLOAD DOCUMENT
    @Override
    public byte[] downloadDocument(Long id) {

        FitnessCertificate cert = fitnessRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Fitness not found"));

        try {
            return Files.readAllBytes(Paths.get(cert.getDocumentPath()));
        } catch (IOException e) {
            throw new RuntimeException("File not found");
        }
    }

    // ✅ GET DOCUMENT TYPE
    @Override
    public String getDocumentType(Long id) {

        return fitnessRepository.findById(id)
                .map(FitnessCertificate::getDocumentType)
                .orElse(null);
    }

    // ✅ REMINDER
    @Override
    public List<FitnessReminderDTO> getReminders(int thresholdDays) {

        List<Vehicle> vehicles = vehicleRepository.findAll();

        return vehicles.stream()
                .map(vehicle -> {

                    FitnessCertificate f = fitnessRepository
                            .findTopByVehicle_IdOrderByExpiryDateDesc(vehicle.getId());

                    if (f == null) return null;

                    long remainingDays = ChronoUnit.DAYS.between(
                            LocalDate.now(),
                            f.getExpiryDate()
                    );

                    ReminderStatus status = calculateStatus(remainingDays, thresholdDays);

                    FitnessReminderDTO dto = FitnessReminderDTO.builder()
                            .vehicleId(vehicle.getId())
                            .vehicleNumber(vehicle.getVehicleNumber())
                            .remainingDays(remainingDays)
                            .expiryDate(f.getExpiryDate())
                            .status(status)
                            .build();

                    return dto;
                })
                .filter(Objects::nonNull)
                .sorted((a, b) -> {

                    int p1 = getPriority(a.getStatus());
                    int p2 = getPriority(b.getStatus());

                    if (p1 != p2) return Integer.compare(p1, p2);

                    return Long.compare(a.getRemainingDays(), b.getRemainingDays());
                })
                .toList();
    }
    // ✅ DTO MAPPER
    private FitnessResponseDTO mapToDTO(FitnessCertificate cert) {

        FitnessResponseDTO dto = new FitnessResponseDTO();
        dto.setId(cert.getId());
        dto.setVehicleId(cert.getVehicleId());   // ✅ uses helper method
        dto.setIssueDate(cert.getIssueDate());
        dto.setExpiryDate(cert.getExpiryDate());

        if (cert.getDocumentPath() != null) {
            dto.setDocumentUrl("/fitness/" + cert.getId() + "/document");
        }

        return dto;
    }
    @Override
    public FitnessReminderDTO getTopReminder(int thresholdDays) {

        return getReminders(thresholdDays)
                .stream()
                .findFirst()
                .orElse(null);
    }

    private ReminderStatus calculateStatus(long remainingDays, int threshold) {

        if (remainingDays <= 0) return ReminderStatus.OVERDUE;
        else if (remainingDays <= threshold) return ReminderStatus.DUE_SOON;
        else return ReminderStatus.SAFE;
    }

    private int getPriority(ReminderStatus status) {
        return switch (status) {
            case OVERDUE -> 1;
            case DUE_SOON -> 2;
            case SAFE -> 3;
        };
    }
}