package com.college.studentregistration;

import com.college.studentregistration.dto.StudentRegistrationRequest;
import com.college.studentregistration.dto.StudentResponse;
import com.college.studentregistration.entity.Student;
import com.college.studentregistration.exception.DuplicateEmailException;
import com.college.studentregistration.exception.StudentNotFoundException;
import com.college.studentregistration.repository.StudentRepository;
import com.college.studentregistration.service.impl.StudentServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private StudentServiceImpl studentService;

    private StudentRegistrationRequest validRequest(String email) {
        return new StudentRegistrationRequest(
                " Aarav ",
                " Sharma ",
                email,
                LocalDate.of(2004, 5, 15),
                "+91 9876543210",
                "Computer Science",
                2026
        );
    }

    private Student persistedStudent(Long id, String email) {
        Student student = new Student(
                "Aarav",
                "Sharma",
                email,
                LocalDate.of(2004, 5, 15),
                "+91 9876543210",
                "Computer Science",
                2026
        );
        Instant now = Instant.parse("2026-12-28T05:30:00Z");
        ReflectionTestUtils.setField(student, "id", id);
        ReflectionTestUtils.setField(student, "createdAt", now);
        ReflectionTestUtils.setField(student, "updatedAt", now);
        return student;
    }

    @Test
    void registerStudent_normalizesEmailAndSaves() {
        when(studentRepository.existsByEmail("aarav.sharma@college.edu")).thenReturn(false);
        when(studentRepository.saveAndFlush(any(Student.class)))
                .thenReturn(persistedStudent(1L, "aarav.sharma@college.edu"));

        StudentResponse response = studentService.registerStudent(validRequest("Aarav.Sharma@College.EDU"));

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getFirstName()).isEqualTo("Aarav");
        assertThat(captor.getValue().getLastName()).isEqualTo("Sharma");
        assertThat(captor.getValue().getEmail()).isEqualTo("aarav.sharma@college.edu");

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("aarav.sharma@college.edu");
        assertThat(response.department()).isEqualTo("Computer Science");
    }

    @Test
    void registerStudent_throwsWhenEmailAlreadyExists() {
        when(studentRepository.existsByEmail("aarav.sharma@college.edu")).thenReturn(true);

        assertThatThrownBy(() -> studentService.registerStudent(validRequest("AARAV.SHARMA@college.edu")))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("aarav.sharma@college.edu");

        verify(studentRepository, never()).saveAndFlush(any(Student.class));
    }

    @Test
    void registerStudent_translatesEmailUniqueConstraintViolation() {
        when(studentRepository.existsByEmail("aarav.sharma@college.edu")).thenReturn(false);
        when(studentRepository.saveAndFlush(any(Student.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Constraint failed",
                        new RuntimeException("Duplicate entry 'aarav.sharma@college.edu' for key 'students.uk_students_email'")
                ));

        assertThatThrownBy(() -> studentService.registerStudent(validRequest("aarav.sharma@college.edu")))
                .isInstanceOf(DuplicateEmailException.class)
                .hasMessageContaining("aarav.sharma@college.edu");
    }

    @Test
    void registerStudent_rethrowsNonEmailIntegrityViolation() {
        when(studentRepository.existsByEmail("aarav.sharma@college.edu")).thenReturn(false);
        DataIntegrityViolationException ex = new DataIntegrityViolationException(
                "Constraint failed",
                new RuntimeException("Check constraint violated")
        );
        when(studentRepository.saveAndFlush(any(Student.class))).thenThrow(ex);

        assertThatThrownBy(() -> studentService.registerStudent(validRequest("aarav.sharma@college.edu")))
                .isSameAs(ex);
    }

    @Test
    void getAllStudents_returnsStudentsSortedById() {
        when(studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id")))
                .thenReturn(List.of(persistedStudent(1L, "one@college.edu"), persistedStudent(2L, "two@college.edu")));

        List<StudentResponse> students = studentService.getAllStudents();

        assertThat(students).hasSize(2);
        assertThat(students.get(0).id()).isEqualTo(1L);
        assertThat(students.get(1).id()).isEqualTo(2L);
    }

    @Test
    void getStudentById_returnsStudentWhenFound() {
        when(studentRepository.findById(10L)).thenReturn(Optional.of(persistedStudent(10L, "ten@college.edu")));

        StudentResponse response = studentService.getStudentById(10L);

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.email()).isEqualTo("ten@college.edu");
    }

    @Test
    void getStudentById_throwsWhenNotFound() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> studentService.getStudentById(99L))
                .isInstanceOf(StudentNotFoundException.class)
                .hasMessageContaining("99");
    }
}
