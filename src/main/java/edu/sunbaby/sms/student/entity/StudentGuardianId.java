package edu.sunbaby.sms.student.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class StudentGuardianId implements Serializable {

    @Column(name = "student_id", length = 36, columnDefinition = "CHAR(36)")
    private String studentId;

    @Column(name = "guardian_id", length = 36, columnDefinition = "CHAR(36)")
    private String guardianId;

    public StudentGuardianId() {}

    public StudentGuardianId(String studentId, String guardianId) {
        this.studentId = studentId;
        this.guardianId = guardianId;
    }

    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getGuardianId() { return guardianId; }
    public void setGuardianId(String guardianId) { this.guardianId = guardianId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof StudentGuardianId that)) return false;
        return Objects.equals(studentId, that.studentId) && Objects.equals(guardianId, that.guardianId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(studentId, guardianId);
    }
}
