package com.college.studentregistration.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudentRegistrationRequest(
        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must not exceed 50 characters")
        @Pattern(
                regexp = "^[\\p{L}][\\p{L}\\s'.-]*$",
                message = "First name may only contain letters, spaces, hyphens, apostrophes, and periods"
        )
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must not exceed 50 characters")
        @Pattern(
                regexp = "^[\\p{L}][\\p{L}\\s'.-]*$",
                message = "Last name may only contain letters, spaces, hyphens, apostrophes, and periods"
        )
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be a valid email address")
        @Size(max = 254, message = "Email must not exceed 254 characters")
        String email,

        @NotNull(message = "Date of birth is required")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^\\+?[0-9][0-9\\s().-]{6,18}[0-9]$",
                message = "Phone number must be 8 to 20 characters and contain only digits, spaces, +, -, ., or parentheses"
        )
        String phoneNumber,

        @NotBlank(message = "Department is required")
        @Size(min = 2, max = 100, message = "Department must be between 2 and 100 characters")
        String department,

        @NotNull(message = "Enrollment year is required")
        @Min(value = 1950, message = "Enrollment year must be 1950 or later")
        @Max(value = 2100, message = "Enrollment year must be 2100 or earlier")
        Integer enrollmentYear
) {
    public StudentRegistrationRequest {
        firstName = trim(firstName);
        lastName = trim(lastName);
        email = trim(email);
        phoneNumber = trim(phoneNumber);
        department = trim(department);
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
