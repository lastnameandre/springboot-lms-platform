package home.e_learning.repository;

import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import home.e_learning.util.EnrollmentStatus;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // ============================
    // ✅ STUDENT METHODS
    // ============================

    List<Enrollment> findByStudent(User student);

    Optional<Enrollment> findByStudentAndCourse(User student, Course course);

    boolean existsByStudentAndCourse(User student, Course course);

    Page<Enrollment> findByStudentUsername(String username, Pageable pageable);

    @Query("""
       SELECT e
       FROM Enrollment e
       WHERE e.student = :student
       ORDER BY e.enrolledAt DESC
    """)
    List<Enrollment> findRecentByStudent(@Param("student") User student, Pageable pageable);

    @Query("""
       SELECT COUNT(e)
       FROM Enrollment e
       WHERE e.student = :student
    """)
    long countByStudent(@Param("student") User student);

    long countByStudentAndStatus(User student, EnrollmentStatus status);

    long countByStudentAndStatusIn(User student, Collection<EnrollmentStatus> statuses);

    Optional<Enrollment> findByStudentAndCourseAndStatus(User student,
                                                         Course course,
                                                         EnrollmentStatus status);

    @Query("""
       SELECT e
       FROM Enrollment e
       JOIN FETCH e.course
       WHERE e.student = :student
    """)
    List<Enrollment> findByStudentWithCourse(@Param("student") User student);

    // ============================
    // ✅ TEACHER METHODS
    // ============================

    @Query("""
        SELECT COUNT(e)
        FROM Enrollment e
        WHERE e.course.teacher = :teacher
    """)
    long countByTeacher(@Param("teacher") User teacher);

    @Query("""
        SELECT COUNT(DISTINCT e.student)
        FROM Enrollment e
        WHERE e.course.teacher = :teacher
    """)
    long countDistinctStudentsByTeacher(@Param("teacher") User teacher);

    @Query("""
        SELECT e.course.id, e.course.title, COUNT(e)
        FROM Enrollment e
        WHERE e.course.teacher = :teacher
        GROUP BY e.course.id, e.course.title
        ORDER BY COUNT(e) DESC
    """)
    List<Object[]> topCourses(@Param("teacher") User teacher, Pageable pageable);

    @Query("""
        SELECT e
        FROM Enrollment e
        WHERE e.course.id = :courseId
    """)
    List<Enrollment> findByCourseId(@Param("courseId") Long courseId);

    Page<Enrollment> findByStudent(User student, Pageable pageable);
}
