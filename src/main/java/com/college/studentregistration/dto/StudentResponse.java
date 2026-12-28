package com.college.studentregistration.dto;

import com.college.studentregistration.entity.Student;

import java.time.Instant;
import java.time.LocalDate;

public record StudentResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        LocalDate dateOfBirth,
        String phoneNumber,
        String department,
        Integer enrollmentYear,
        Instant createdAt,
        Instant updatedAt
) {
    public static StudentResponse fromEntity(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getFirstName(),
                student.getLastName(),
                student.getEmail(),
                student.getDateOfBirth(),
                student.getPhoneNumber(),
                student.getDepartment(),
                student.getEnrollmentYear(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}
