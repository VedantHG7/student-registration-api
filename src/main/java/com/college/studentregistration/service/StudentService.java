package com.college.studentregistration.service;

import com.college.studentregistration.dto.StudentRegistrationRequest;
import com.college.studentregistration.dto.StudentResponse;

import java.util.List;

public interface StudentService {

    StudentResponse registerStudent(StudentRegistrationRequest request);

    List<StudentResponse> getAllStudents();

    StudentResponse getStudentById(Long id);
}
