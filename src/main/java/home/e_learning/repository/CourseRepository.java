package home.e_learning.repository;

import home.e_learning.entity.Course;
import home.e_learning.entity.User;
import home.e_learning.util.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {

    Page<Course> findByTeacher(User teacher, Pageable pageable);

    Page<Course> findByTitleContainingIgnoreCase(String keyword, Pageable pageable);
    Page<Course> findByTeacherUsername(String username, Pageable pageable);
    long countByTeacher(User teacher);

    Page<Course> findByStatus(CourseStatus status, Pageable pageable);

    Page<Course> findByStatusAndTitleContainingIgnoreCase(CourseStatus status, String title, Pageable pageable);
}
