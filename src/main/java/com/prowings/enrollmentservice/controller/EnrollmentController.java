package com.prowings.enrollmentservice.controller;

import com.prowings.enrollmentservice.dto.EnrollmentDto;
import com.prowings.enrollmentservice.model.Enrollment;
import com.prowings.enrollmentservice.service.EnrollmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @Value("${server.port}")
    String serverport;

    // POST /api/enrollments
    @PostMapping
    public ResponseEntity<EnrollmentDto.EnrollmentResponse> enroll(
            @Valid @RequestBody EnrollmentDto.EnrollRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enroll(request));
    }

    // GET /api/enrollments
    @GetMapping
    public ResponseEntity<List<EnrollmentDto.EnrollmentResponse>> getAll() {
        return ResponseEntity.ok(enrollmentService.getAll());
    }

    // GET /api/enrollments/{id}
    @GetMapping("/{id}")
    public ResponseEntity<EnrollmentDto.EnrollmentResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.getById(id));
    }

    // GET /api/enrollments/student/{studentId}
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<EnrollmentDto.EnrollmentResponse>> getByStudent(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(enrollmentService.getByStudent(studentId));
    }

    // GET /api/enrollments/course/{courseId}
    @GetMapping("/course/{courseId}")
    public ResponseEntity<List<EnrollmentDto.EnrollmentResponse>> getByCourse(
            @PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getByCourse(courseId));
    }

    // GET /api/enrollments/check?studentId=1&courseId=2
    @GetMapping("/check")
    public ResponseEntity<Boolean> isEnrolled(@RequestParam Long studentId,
                                              @RequestParam Long courseId) {
        return ResponseEntity.ok(enrollmentService.isEnrolled(studentId, courseId));
    }

    // GET /api/enrollments/student/{studentId}/course/{courseId}
    @GetMapping("/student/{studentId}/course/{courseId}")
    public ResponseEntity<EnrollmentDto.EnrollmentResponse> getByStudentAndCourse(
            @PathVariable Long studentId, @PathVariable Long courseId) {
        return ResponseEntity.ok(enrollmentService.getByStudentAndCourse(studentId, courseId));
    }

    // PATCH /api/enrollments/{id}/progress?completedLessons=5
    @PatchMapping("/{id}/progress")
    public ResponseEntity<EnrollmentDto.EnrollmentResponse> updateProgress(
            @PathVariable Long id,
            @RequestParam Integer completedLessons) {
        return ResponseEntity.ok(enrollmentService.updateProgress(id, completedLessons));
    }

    // PATCH /api/enrollments/{id}/status?status=DROPPED
    @PatchMapping("/{id}/status")
    public ResponseEntity<EnrollmentDto.EnrollmentResponse> changeStatus(
            @PathVariable Long id,
            @RequestParam Enrollment.EnrollmentStatus status) {
        return ResponseEntity.ok(enrollmentService.changeStatus(id, status));
    }

    // PATCH /api/enrollments/{id}/certificate
    @PatchMapping("/{id}/certificate")
    public ResponseEntity<EnrollmentDto.EnrollmentResponse> markCertificate(@PathVariable Long id) {
        return ResponseEntity.ok(enrollmentService.markCertificateIssued(id));
    }

    // DELETE /api/enrollments/{id}
    @DeleteMapping("/{id}")
    public ResponseEntity<String> delete(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.ok("Enrollment deleted successfully");
    }

    @GetMapping("/test")
    public String enrollStudent() {

        return "Response from Enrollment Service : " + serverport;
    }
    @GetMapping("/status")
    public String getenrollStatus() {
        return "Enrollment processed successfully";
    }
}
