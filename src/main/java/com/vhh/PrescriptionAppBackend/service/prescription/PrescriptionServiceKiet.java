package com.vhh.PrescriptionAppBackend.service.prescription;

import com.vhh.PrescriptionAppBackend.model.entity.Prescription;
import com.vhh.PrescriptionAppBackend.model.response.DosageResponseKiet;
import com.vhh.PrescriptionAppBackend.model.response.DrugInPrescriptionResponseKiet;
import com.vhh.PrescriptionAppBackend.model.response.PrescriptionResponseKiet;
import com.vhh.PrescriptionAppBackend.model.response.ScheduleResponseKiet;
import com.vhh.PrescriptionAppBackend.repository.kiet.PrescriptionRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PrescriptionServiceKiet {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    public List<PrescriptionResponseKiet> getPrescriptionsByUserIdAndStatus(Long userId, int status) {
        List<Prescription> prescriptions = prescriptionRepository.findByUserIdAndStatusOrderByCreatedAtDesc(userId, status);

        return prescriptions.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private PrescriptionResponseKiet mapToResponse(Prescription prescription) {
        PrescriptionResponseKiet response = new PrescriptionResponseKiet();
        response.setId(prescription.getId());
        response.setName(prescription.getName());
        response.setHospital(prescription.getHospital());
        response.setDoctorName(prescription.getDoctorName());
        response.setConsultationDate(prescription.getConsultationDate());
        response.setFollowUpDate(prescription.getFollowUpDate());
        response.setStatus(prescription.getStatus());

        List<DrugInPrescriptionResponseKiet> drugs = prescription.getDrugInPrescriptions().stream()
                .map(dip -> {
                    DrugInPrescriptionResponseKiet dipResp = new DrugInPrescriptionResponseKiet();
                    dipResp.setDrugName(dip.getDrug().getName());
                    dipResp.setUnitName(dip.getUnit().getName());

                    dipResp.setDosages(dip.getTimeDosages().stream()
                            .map(dosage -> new DosageResponseKiet(dosage.getDosage()))
                            .collect(Collectors.toList()));

                    dipResp.setSchedules(
                            dip.getSchedules().stream()
                                    .map(schedule -> {
                                        ScheduleResponseKiet scheduleResp = new ScheduleResponseKiet();
                                        scheduleResp.setDate(schedule.getDate().toString());
                                        scheduleResp.setTimeDosages(null);
                                        return scheduleResp;
                                    })
                                    .collect(Collectors.toList())
                    );

                    return dipResp;
                })
                .collect(Collectors.toList());

        response.setDrugs(drugs);
        return response;
    }

    public boolean deletePrescriptionById(Long id, Long userId) {
        Optional<Prescription> optionalPrescription = prescriptionRepository.findById(id);
        if (optionalPrescription.isEmpty()) {
            return false;
        }
        Prescription prescription = optionalPrescription.get();

        // Nếu cần kiểm tra userId có quyền xoá
        if (!prescription.getUser().getId().equals(userId)) {
            // Có thể ném exception hoặc trả false
            return false;
        }

        prescriptionRepository.deleteById(id);
        return true;
    }

    @Transactional
    public void updateStatus(Long prescriptionId, int status, Long userId) {
        Prescription prescription = prescriptionRepository.findById(prescriptionId)
                .orElseThrow(() -> new EntityNotFoundException("Prescription not found with id " + prescriptionId));

        // Nếu cần kiểm tra quyền user
        if (!prescription.getUser().getId().equals(userId)) {
            throw new SecurityException("User không có quyền cập nhật đơn thuốc này.");
        }

        prescription.setStatus(status);
        prescriptionRepository.save(prescription);
    }

}
