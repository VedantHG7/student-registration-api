package com.college.studentregistration.service.impl;

import com.college.studentregistration.dto.StudentRegistrationRequest;
import com.college.studentregistration.dto.StudentResponse;
import com.college.studentregistration.entity.Student;
import com.college.studentregistration.exception.DuplicateEmailException;
import com.college.studentregistration.exception.StudentNotFoundException;
import com.college.studentregistration.repository.StudentRepository;
import com.college.studentregistration.service.StudentService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;

    public StudentServiceImpl(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Override
    @Transactional
    public StudentResponse registerStudent(StudentRegistrationRequest request) {
        String normalizedEmail = request.email().toLowerCase(Locale.ROOT);

        if (studentRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateEmailException(normalizedEmail);
        }

        Student student = new Student(
                request.firstName(),
                request.lastName(),
                normalizedEmail,
                request.dateOfBirth(),
                request.phoneNumber(),
                request.department(),
                request.enrollmentYear()
        );

        try {
            Student saved = studentRepository.saveAndFlush(student);
            return StudentResponse.fromEntity(saved);
        } catch (DataIntegrityViolationException ex) {
            String causeMessage = ex.getMostSpecificCause().getMessage();
            if (causeMessage != null && causeMessage.toLowerCase(Locale.ROOT).contains("email")) {
                throw new DuplicateEmailException(normalizedEmail);
            }
            throw ex;
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getAllStudents() {
        return studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
                .stream()
                .map(StudentResponse::fromEntity)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException(id));
        return StudentResponse.fromEntity(student);
    }
}
