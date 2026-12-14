package edu.sunbaby.sms.student.security;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

/**
 * Enforces resource-level ownership for STUDENT and PARENT roles while allowing
 * ADMIN and TEACHER roles to read student profiles and attendance.
 */
@Component("studentAccessGuard")
public class StudentAccessGuard {

    public boolean canAccessStudent(Authentication authentication, String studentId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof UserPrincipal principal)) {
            return false;
        }
        if (principal.roles().contains("ROLE_ADMIN") || principal.roles().contains("ROLE_TEACHER")) {
            return true;
        }
        return principal.linkedStudentIds() != null && principal.linkedStudentIds().contains(studentId);
    }
}
