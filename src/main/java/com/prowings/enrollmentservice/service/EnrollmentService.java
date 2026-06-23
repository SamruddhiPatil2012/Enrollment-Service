package com.prowings.enrollmentservice.service;

import com.prowings.enrollmentservice.dto.EnrollmentDto;
import com.prowings.enrollmentservice.exception.EnrollmentAlreadyExistsException;
import com.prowings.enrollmentservice.exception.EnrollmentNotFoundException;
import com.prowings.enrollmentservice.model.Enrollment;
import com.prowings.enrollmentservice.repository.EnrollmentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;

    @Transactional
    public EnrollmentDto.EnrollmentResponse enroll(EnrollmentDto.EnrollRequest req) {
        if (enrollmentRepository.existsByStudentIdAndCourseId(req.getStudentId(), req.getCourseId())) {
            throw new EnrollmentAlreadyExistsException(
                    "Student " + req.getStudentId() + " already enrolled in course " + req.getCourseId());
        }
        Enrollment e = Enrollment.builder()
                .studentId(req.getStudentId())
                .studentName(req.getStudentName())
                .studentEmail(req.getStudentEmail())
                .courseId(req.getCourseId())
                .courseTitle(req.getCourseTitle())
                .totalLessons(req.getTotalLessons() != null ? req.getTotalLessons() : 0)
                .amountPaid(req.getAmountPaid())
                .paymentStatus(req.getPaymentStatus() != null ? req.getPaymentStatus() : Enrollment.PaymentStatus.FREE)
                .enrolledAt(LocalDateTime.now())
                .build();
        return toResponse(enrollmentRepository.save(e));
    }

    @Transactional(readOnly = true)
    public EnrollmentDto.EnrollmentResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto.EnrollmentResponse> getByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto.EnrollmentResponse> getByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<EnrollmentDto.EnrollmentResponse> getAll() {
        return enrollmentRepository.findAll()
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public EnrollmentDto.EnrollmentResponse getByStudentAndCourse(Long studentId, Long courseId) {
        Enrollment e = enrollmentRepository.findByStudentIdAndCourseId(studentId, courseId)
                .orElseThrow(() -> new EnrollmentNotFoundException(
                        "Enrollment not found for student=" + studentId + " course=" + courseId));
        return toResponse(e);
    }

    @Transactional
    public EnrollmentDto.EnrollmentResponse updateProgress(Long id, Integer completedLessons) {
        Enrollment e = findOrThrow(id);
        e.setCompletedLessons(completedLessons);
        e.setLastAccessedAt(LocalDateTime.now());

        if (e.getTotalLessons() > 0) {
            double pct = (double) completedLessons / e.getTotalLessons() * 100.0;
            e.setProgressPercentage(Math.min(100.0, Math.round(pct * 10.0) / 10.0));
        }

        if (e.getProgressPercentage() >= 100.0 && e.getStatus() == Enrollment.EnrollmentStatus.ACTIVE) {
            e.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
            e.setCompletedAt(LocalDateTime.now());
            log.info("Enrollment {} marked COMPLETED", id);
        }
        return toResponse(enrollmentRepository.save(e));
    }

    @Transactional
    public EnrollmentDto.EnrollmentResponse changeStatus(Long id, Enrollment.EnrollmentStatus status) {
        Enrollment e = findOrThrow(id);
        e.setStatus(status);
        if (status == Enrollment.EnrollmentStatus.COMPLETED && e.getCompletedAt() == null) {
            e.setCompletedAt(LocalDateTime.now());
        }
        return toResponse(enrollmentRepository.save(e));
    }

    @Transactional
    public EnrollmentDto.EnrollmentResponse markCertificateIssued(Long id) {
        Enrollment e = findOrThrow(id);
        e.setCertificateIssued(true);
        return toResponse(enrollmentRepository.save(e));
    }

    @Transactional
    public void deleteEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id))
            throw new EnrollmentNotFoundException("Enrollment not found: " + id);
        enrollmentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public boolean isEnrolled(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    private Enrollment findOrThrow(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() -> new EnrollmentNotFoundException("Enrollment not found: " + id));
    }

    private EnrollmentDto.EnrollmentResponse toResponse(Enrollment e) {
        return EnrollmentDto.EnrollmentResponse.builder()
                .id(e.getId())
                .studentId(e.getStudentId())
                .studentName(e.getStudentName())
                .studentEmail(e.getStudentEmail())
                .courseId(e.getCourseId())
                .courseTitle(e.getCourseTitle())
                .status(e.getStatus())
                .progressPercentage(e.getProgressPercentage())
                .completedLessons(e.getCompletedLessons())
                .totalLessons(e.getTotalLessons())
                .paymentStatus(e.getPaymentStatus())
                .amountPaid(e.getAmountPaid())
                .certificateIssued(e.getCertificateIssued())
                .enrolledAt(e.getEnrolledAt())
                .completedAt(e.getCompletedAt())
                .lastAccessedAt(e.getLastAccessedAt())
                .createdAt(e.getCreatedAt())
                .updatedAt(e.getUpdatedAt())
                .build();
    }
}

