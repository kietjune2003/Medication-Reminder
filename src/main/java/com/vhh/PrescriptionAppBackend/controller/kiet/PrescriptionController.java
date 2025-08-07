package com.vhh.PrescriptionAppBackend.controller.kiet;

import com.vhh.PrescriptionAppBackend.exception.UnauthorizedException;
import com.vhh.PrescriptionAppBackend.model.response.PrescriptionResponseKiet;
import com.vhh.PrescriptionAppBackend.service.prescription.PrescriptionServiceKiet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/prescription")
public class PrescriptionController {

    @Autowired
    private PrescriptionServiceKiet prescriptionServiceKiet;

    private Long getUserIdFromAuth() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        Long userId = 1L; // default userId cho test nếu chưa đăng nhập

        if (authentication != null && !authentication.getName().equals("anonymousUser")) {
            try {
                userId = Long.valueOf(authentication.getName());
            } catch (NumberFormatException e) {
                throw new UnauthorizedException("User ID không hợp lệ.");
            }
        }
        return userId;
    }

    /**
     * API lấy danh sách đơn thuốc theo trạng thái (0 hoặc 1)
     * @param status trạng thái đơn thuốc
     * @return danh sách PrescriptionResponse
     */
    @GetMapping("/getByStatus")
    public ResponseEntity<List<PrescriptionResponseKiet>> getPrescriptionsByStatus(@RequestParam int status) {
        if (status != 0 && status != 1) {
            return ResponseEntity.badRequest().build();
        }

        Long userId = getUserIdFromAuth();
        List<PrescriptionResponseKiet> prescriptions = prescriptionServiceKiet.getPrescriptionsByUserIdAndStatus(userId, status);
        return ResponseEntity.ok(prescriptions);
    }

    /**
     * API xóa đơn thuốc theo id
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePrescription(@PathVariable Long id) {
        Long userId = getUserIdFromAuth();

        boolean deleted = prescriptionServiceKiet.deletePrescriptionById(id, userId);
        if (deleted) {
            return ResponseEntity.noContent().build(); // 204 No Content nếu xoá thành công
        } else {
            return ResponseEntity.notFound().build(); // 404 nếu không tìm thấy để xoá
        }
    }

    /**
     * API cập nhật trạng thái đơn thuốc
     */
    @PutMapping("/updateStatus")
    public ResponseEntity<Void> updatePrescriptionStatus(@RequestParam Long id, @RequestParam int status) {
        Long userId = getUserIdFromAuth();

        prescriptionServiceKiet.updateStatus(id, status, userId);
        return ResponseEntity.ok().build();
    }

}
