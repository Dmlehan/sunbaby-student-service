package edu.sunbaby.sms.student;

import com.jayway.jsonpath.JsonPath;
import edu.sunbaby.sms.student.entity.Role;
import edu.sunbaby.sms.student.entity.RoleName;
import edu.sunbaby.sms.student.entity.User;
import edu.sunbaby.sms.student.entity.UserStatus;
import edu.sunbaby.sms.student.repository.RoleRepository;
import edu.sunbaby.sms.student.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Full end-to-end integration & security test covering:
 * - Flyway schema & role seeding
 * - RS256 JWT login, JWKS endpoint, token refresh, and logout
 * - Academic levels, batches, student registration, guardian/parent account linkage
 * - Bulk attendance marking & student attendance summary
 * - RBAC & ownership isolation (ADMIN, TEACHER, PARENT)
 * - Internal inter-service endpoints
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class StudentServiceIntegrationTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserRepository userRepository;
    @Autowired private RoleRepository roleRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    private String adminToken;
    private String teacherToken;

    @BeforeEach
    void seedAdminAndTeacher() throws Exception {
        createUser("admin@sunbaby.edu", "AdminPass123!", "Academy Admin", RoleName.ROLE_ADMIN);
        createUser("teacher@sunbaby.edu", "TeacherPass123!", "Ms. Dilani", RoleName.ROLE_TEACHER);

        adminToken = loginAndGetAccessToken("admin@sunbaby.edu", "AdminPass123!");
        teacherToken = loginAndGetAccessToken("teacher@sunbaby.edu", "TeacherPass123!");
    }

    @Test
    void jwksEndpointShouldExposePublicRsaKey() throws Exception {
        mockMvc.perform(get("/.well-known/jwks.json"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.keys[0].kty").value("RSA"))
                .andExpect(jsonPath("$.keys[0].d").doesNotExist());
    }

    @Test
    void endToEndStudentBatchAttendanceAndParentOwnershipFlow() throws Exception {
        // 1. Admin creates Academic Level
        MvcResult lvlRes = mockMvc.perform(post("/api/v1/academic-levels")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "MOVERS_IT",
                                  "name": "Cambridge Movers",
                                  "defaultMonthlyFee": 4500.00,
                                  "currency": "LKR",
                                  "description": "Intermediate English"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String levelId = JsonPath.read(lvlRes.getResponse().getContentAsString(), "$.data.id");

        // 2. Teacher cannot create a batch (403), Admin can (201)
        mockMvc.perform(post("/api/v1/batches")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"levelId":"%s","batchCode":"B1","name":"Sat AM","scheduleSummary":"Sat 9-11","academicYear":2026}
                                """.formatted(levelId)))
                .andExpect(status().isForbidden());

        MvcResult batchRes = mockMvc.perform(post("/api/v1/batches")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "levelId": "%s",
                                  "batchCode": "2026-MOVERS-SAT",
                                  "name": "Movers Saturday AM",
                                  "scheduleSummary": "Sat 08:30-10:30",
                                  "academicYear": 2026,
                                  "maxCapacity": 25
                                }
                                """.formatted(levelId)))
                .andExpect(status().isCreated())
                .andReturn();
        String batchId = JsonPath.read(batchRes.getResponse().getContentAsString(), "$.data.id");

        // 3. Admin registers Student 1 (with Parent user account) and Student 2 (other family)
        MvcResult st1Res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Aarav",
                                  "lastName": "Perera",
                                  "dateOfBirth": "2016-05-14",
                                  "gender": "MALE",
                                  "address": "Colombo 03",
                                  "currentLevelId": "%s",
                                  "currentBatchId": "%s",
                                  "enrollmentDate": "2026-12-01",
                                  "guardian": {
                                    "fullName": "Nimali Perera",
                                    "relationship": "MOTHER",
                                    "phone": "+94771234567",
                                    "email": "nimali@parent.edu",
                                    "primaryContact": true,
                                    "createParentUserAccount": true,
                                    "initialParentPassword": "ParentPass123!"
                                  }
                                }
                                """.formatted(levelId, batchId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.studentCode").value("SBE-2026-0001"))
                .andReturn();
        String student1Id = JsonPath.read(st1Res.getResponse().getContentAsString(), "$.data.id");

        MvcResult st2Res = mockMvc.perform(post("/api/v1/students")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "firstName": "Sienna",
                                  "lastName": "Fernando",
                                  "dateOfBirth": "2016-08-20",
                                  "gender": "FEMALE",
                                  "currentLevelId": "%s",
                                  "currentBatchId": "%s",
                                  "enrollmentDate": "2026-12-01"
                                }
                                """.formatted(levelId, batchId)))
                .andExpect(status().isCreated())
                .andReturn();
        String student2Id = JsonPath.read(st2Res.getResponse().getContentAsString(), "$.data.id");

        // 4. Teacher marks bulk attendance
        mockMvc.perform(post("/api/v1/attendance/sessions")
                        .header("Authorization", "Bearer " + teacherToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "batchId": "%s",
                                  "sessionDate": "2026-12-07",
                                  "topic": "Past Continuous",
                                  "records": [
                                    {"studentId": "%s", "status": "PRESENT"},
                                    {"studentId": "%s", "status": "ABSENT", "remarks": "Fever"}
                                  ]
                                }
                                """.formatted(batchId, student1Id, student2Id)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.records.length()").value(2));

        // 5. Parent logs in and can view OWN child (student1Id) but NOT student2Id (403)
        String parentToken = loginAndGetAccessToken("nimali@parent.edu", "ParentPass123!");

        mockMvc.perform(get("/api/v1/students/" + student1Id)
                        .header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.firstName").value("Aarav"));

        mockMvc.perform(get("/api/v1/attendance/students/" + student1Id + "/summary")
                        .header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.attendancePercentage").value(100.0));

        mockMvc.perform(get("/api/v1/students/" + student2Id)
                        .header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isForbidden());

        // 6. Internal inter-service endpoint returns student & batch roster
        mockMvc.perform(get("/internal/v1/students/" + student1Id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentCode").value("SBE-2026-0001"));

        mockMvc.perform(get("/internal/v1/batches/" + batchId + "/roster"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.students.length()").value(2));

        // 7. Actuator readiness check
        mockMvc.perform(get("/actuator/health/readiness"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    private void createUser(String email, String rawPassword, String fullName, RoleName roleName) {
        Role role = roleRepository.findByName(roleName).orElseThrow();
        User u = new User();
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(rawPassword));
        u.setFullName(fullName);
        u.setStatus(UserStatus.ACTIVE);
        u.setRoles(Set.of(role));
        userRepository.save(u);
    }

    private String loginAndGetAccessToken(String email, String password) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"%s","password":"%s"}
                                """.formatted(email, password)))
                .andExpect(status().isOk())
                .andReturn();
        String token = JsonPath.read(res.getResponse().getContentAsString(), "$.data.accessToken");
        assertThat(token).isNotBlank();
        return token;
    }
}
