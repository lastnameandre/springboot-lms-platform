package home.e_learning.service;

import home.e_learning.entity.Course;
import home.e_learning.entity.User;
import home.e_learning.repository.CourseRepository;
import home.e_learning.util.CourseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseService {

    private final CourseRepository courseRepository;
@Transactional(readOnly = true)
    public Page<Course> getTeacherCourses(User teacher, int page) {
        return courseRepository.findByTeacher(
                teacher,
                PageRequest.of(page, 5, Sort.by("id").descending())
        );
    }
    @Transactional(readOnly = true)
    public Page<Course> getAllCourses(String q, int page) {
        if (q != null && !q.isBlank()) {
            return courseRepository.findByTitleContainingIgnoreCase(
                    q, PageRequest.of(page, 6)
            );
        }
        return courseRepository.findAll(PageRequest.of(page, 6));
    }
    @Transactional(readOnly = true)
    public Page<Course> getPublishedCourses(String q, int page) {
        Pageable pageable = PageRequest.of(page, 10, Sort.by("id").descending());
        if (q != null && !q.isEmpty()) {
            return courseRepository.findByStatusAndTitleContainingIgnoreCase(CourseStatus.PUBLISHED, q, pageable);
        } else {
            return courseRepository.findByStatus(CourseStatus.PUBLISHED, pageable);
        }
    }

    @Transactional
    public Course saveCourse(Course formCourse, User teacher) {

        if (formCourse.getId() == null) {
            // CREATE
            formCourse.setTeacher(teacher);
            formCourse.setStatus(CourseStatus.DRAFT);
            return courseRepository.save(formCourse);
        }

        // UPDATE
        Course existing = courseRepository.findById(formCourse.getId())
                .orElseThrow();

        if (!existing.getTeacher().getId().equals(teacher.getId())) {
            throw new AccessDeniedException("Not your course");
        }

        if (existing.getStatus() != CourseStatus.DRAFT) {
            throw new IllegalStateException("Cannot edit published course");
        }

        existing.setTitle(formCourse.getTitle());
        existing.setDescription(formCourse.getDescription());

        return existing;
    }
    @Transactional(readOnly = true)
    public Course getById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));
    }
    @Transactional(readOnly = true)
    public Page<Course> findByTeacherUsername(String username, int page) {
        Pageable pageable = PageRequest.of(page, 5, Sort.by("id").descending());
        return courseRepository.findByTeacherUsername(username, pageable);
    }
    @Transactional
    public void delete(Long id) {
        courseRepository.deleteById(id);
    }
    @Transactional
    public void publish(Long id, String username) {

        Course course = getOwnedCourse(id, username);

        if (course.getLessons().isEmpty()) {
            throw new IllegalStateException("Course must have at least 1 lesson");
        }

        course.setStatus(CourseStatus.PUBLISHED);
        courseRepository.save(course);
    }
    @Transactional
    public void archive(Long id, String username) {

        Course course = getOwnedCourse(id, username);

        course.setStatus(CourseStatus.ARCHIVED);
        courseRepository.save(course);
    }
    private Course getOwnedCourse(Long id, String username) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getTeacher().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }

        return course;
    }
}
