package com.prowings.enrollmentservice.dto;

import com.prowings.enrollmentservice.model.Enrollment;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class EnrollmentDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class EnrollRequest {
        @NotNull(message = "studentId is required")
        private Long studentId;

        private String studentName;
        private String studentEmail;

        @NotNull(message = "courseId is required")
        private Long courseId;

        private String courseTitle;
        private Integer totalLessons;
        private BigDecimal amountPaid;
        private Enrollment.PaymentStatus paymentStatus;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class UpdateProgressRequest {
        @NotNull
        private Integer completedLessons;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class EnrollmentResponse {
        private Long id;
        private Long studentId;
        private String studentName;
        private String studentEmail;
        private Long courseId;
        private String courseTitle;
        private Enrollment.EnrollmentStatus status;
        private Double progressPercentage;
        private Integer completedLessons;
        private Integer totalLessons;
        private Enrollment.PaymentStatus paymentStatus;
        private BigDecimal amountPaid;
        private Boolean certificateIssued;
        private LocalDateTime enrolledAt;
        private LocalDateTime completedAt;
        private LocalDateTime lastAccessedAt;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

}
