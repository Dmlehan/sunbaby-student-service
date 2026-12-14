package edu.sunbaby.sms.student.repository;

import edu.sunbaby.sms.student.entity.StudentGuardian;
import edu.sunbaby.sms.student.entity.StudentGuardianId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StudentGuardianRepository extends JpaRepository<StudentGuardian, StudentGuardianId> {
    @Query("SELECT sg FROM StudentGuardian sg JOIN FETCH sg.guardian WHERE sg.student.id = :studentId")
    List<StudentGuardian> findByStudentIdWithGuardian(@Param("studentId") String studentId);

    @Query("SELECT sg.student.id FROM StudentGuardian sg WHERE sg.guardian.user.id = :userId")
    List<String> findLinkedStudentIdsByGuardianUserId(@Param("userId") String userId);
}
