package com.college.studentregistration;

import com.college.studentregistration.repository.StudentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.Map;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.notNullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        studentRepository.deleteAll();
    }

    @Test
    void registerStudent_returns201AndLocationHeader() throws Exception {
        Map<String, Object> payload = Map.of(
                "firstName", "Priya",
                "lastName", "Patel",
                "email", "  Priya.Patel@College.EDU  ",
                "dateOfBirth", "2005-03-22",
                "phoneNumber", "+91 9876543210",
                "department", "Electrical Engineering",
                "enrollmentYear", 2026
        );

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString("/api/v1/students/")))
                .andExpect(jsonPath("$.id", notNullValue()))
                .andExpect(jsonPath("$.firstName").value("Priya"))
                .andExpect(jsonPath("$.lastName").value("Patel"))
                .andExpect(jsonPath("$.email").value("priya.patel@college.edu"))
                .andExpect(jsonPath("$.dateOfBirth").value("2005-03-22"))
                .andExpect(jsonPath("$.phoneNumber").value("+91 9876543210"))
                .andExpect(jsonPath("$.department").value("Electrical Engineering"))
                .andExpect(jsonPath("$.enrollmentYear").value(2026))
                .andExpect(jsonPath("$.createdAt", notNullValue()))
                .andExpect(jsonPath("$.updatedAt", notNullValue()));
    }

    @Test
    void registerStudent_duplicateEmailCaseInsensitive_returns409() throws Exception {
        Map<String, Object> firstPayload = Map.of(
                "firstName", "Rohan",
                "lastName", "Verma",
                "email", "rohan.verma@college.edu",
                "dateOfBirth", "2004-11-10",
                "phoneNumber", "9876543210",
                "department", "Computer Science",
                "enrollmentYear", 2025
        );

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstPayload)))
                .andExpect(status().isCreated());

        Map<String, Object> duplicatePayload = Map.of(
                "firstName", "Rohan",
                "lastName", "Kulkarni",
                "email", "ROHAN.VERMA@COLLEGE.EDU",
                "dateOfBirth", "2004-01-01",
                "phoneNumber", "9123456789",
                "department", "Mechanical Engineering",
                "enrollmentYear", 2026
        );

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(duplicatePayload)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message", containsString("rohan.verma@college.edu")))
                .andExpect(jsonPath("$.path").value("/api/v1/students"));
    }

    @Test
    void registerStudent_invalidPayload_returns400WithFieldErrors() throws Exception {
        Map<String, Object> invalidPayload = Map.of(
                "firstName", "   ",
                "lastName", "123Invalid",
                "email", "not-an-email",
                "dateOfBirth", LocalDate.now().plusDays(1).toString(),
                "phoneNumber", "123",
                "department", "A",
                "enrollmentYear", 1800
        );

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidPayload)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.fieldErrors.firstName", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.lastName", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.email", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.dateOfBirth", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.phoneNumber", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.department", notNullValue()))
                .andExpect(jsonPath("$.fieldErrors.enrollmentYear", notNullValue()));
    }

    @Test
    void registerStudent_missingRequiredFields_returns400() throws Exception {
        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.firstName").value("First name is required"))
                .andExpect(jsonPath("$.fieldErrors.lastName").value("Last name is required"))
                .andExpect(jsonPath("$.fieldErrors.email").value("Email is required"))
                .andExpect(jsonPath("$.fieldErrors.dateOfBirth").value("Date of birth is required"))
                .andExpect(jsonPath("$.fieldErrors.phoneNumber").value("Phone number is required"))
                .andExpect(jsonPath("$.fieldErrors.department").value("Department is required"))
                .andExpect(jsonPath("$.fieldErrors.enrollmentYear").value("Enrollment year is required"));
    }

    @Test
    void registerStudent_malformedJsonOrInvalidDate_returns400() throws Exception {
        String malformedBody = """
                {
                  "firstName": "Ananya",
                  "lastName": "Nair",
                  "email": "ananya@college.edu",
                  "dateOfBirth": "32-13-2004",
                  "phoneNumber": "9876543210",
                  "department": "Civil Engineering",
                  "enrollmentYear": 2026
                }
                """;

        mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(malformedBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("Malformed JSON")));
    }

    @Test
    void getStudents_andGetStudentById_returnPersistedRecords() throws Exception {
        Map<String, Object> payload = Map.of(
                "firstName", "Maya",
                "lastName", "Iyer",
                "email", "maya.iyer@college.edu",
                "dateOfBirth", "2003-08-19",
                "phoneNumber", "+1-555-010-9999",
                "department", "Mathematics",
                "enrollmentYear", 2024
        );

        MvcResult createResult = mockMvc.perform(post("/api/v1/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(payload)))
                .andExpect(status().isCreated())
                .andReturn();

        Number createdId = objectMapper.readTree(createResult.getResponse().getContentAsString())
                .get("id").numberValue();

        mockMvc.perform(get("/api/v1/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].email").value("maya.iyer@college.edu"));

        mockMvc.perform(get("/api/v1/students/{id}", createdId.longValue()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(createdId.longValue()))
                .andExpect(jsonPath("$.firstName").value("Maya"))
                .andExpect(jsonPath("$.department").value("Mathematics"));
    }

    @Test
    void getStudentById_notFound_returns404() throws Exception {
        mockMvc.perform(get("/api/v1/students/{id}", 9999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message", containsString("9999")));
    }

    @Test
    void getStudentById_invalidPathVariable_returns400() throws Exception {
        mockMvc.perform(get("/api/v1/students/not-a-number"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message", containsString("not-a-number")));
    }
}
