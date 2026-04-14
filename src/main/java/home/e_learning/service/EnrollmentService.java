package home.e_learning.service;

import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import home.e_learning.repository.EnrollmentRepository;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {
    private final ProgressService progressService;
    private final EnrollmentRepository enrollmentRepository;
    private final CertificateService certificateService;
    private final UserService userService;

    public void enroll(User student, Course course) {

        if (enrollmentRepository.existsByStudentAndCourse(student, course)) {
            return;
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setCourse(course);
        enrollment.setStatus(EnrollmentStatus.PENDING_PAYMENT);
        enrollment.setEnrolledAt(LocalDateTime.now());

        enrollmentRepository.save(enrollment);
    }

    public Page<Enrollment> findByStudentUsername(
            String username,
            int page) {

        Pageable pageable =
                PageRequest.of(page, 5,
                        Sort.by("enrolledAt").descending());

        return enrollmentRepository
                .findByStudentUsername(username, pageable);
    }
    @Transactional(readOnly = true)
    public Enrollment getById(Long id) {
        return enrollmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Enrollment not found"));
    }
    @Transactional
    public void markAsPaid(Long enrollmentId, String username) {

        Enrollment enrollment = getById(enrollmentId);

        if (!enrollment.getStudent().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your enrollment");
        }

        enrollment.setStatus(EnrollmentStatus.ACTIVE);
        enrollment.setEnrolledAt(LocalDateTime.now());
    }
    @Transactional(readOnly = true)
    public List<Enrollment> findByCourse(Long courseId) {
        return enrollmentRepository.findByCourseId(courseId);
    }
    public Enrollment findByStudentAndCourse(User student, Course course) {
        return enrollmentRepository.findByStudentAndCourse(student, course)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));
    }
    public Optional<Enrollment> findActiveByStudentAndCourse(User student,
                                                             Course course) {

        return enrollmentRepository
                .findByStudentAndCourseAndStatus(
                        student,
                        course,
                        EnrollmentStatus.ACTIVE
                );
    }
    public List<Enrollment> findByStudent(User student) {
        return enrollmentRepository.findByStudentWithCourse(student);
    }
    @Transactional
    public void setFinalExamScore(Long enrollmentId,
                                  Integer score,
                                  String teacherUsername) {

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new RuntimeException("Enrollment not found"));

        // Перевірка що це курс цього викладача
        if (!enrollment.getCourse().getTeacher().getUsername()
                .equals(teacherUsername)) {
            throw new AccessDeniedException("Not your course");
        }

        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("Score must be 0-100");
        }

        enrollment.setFinalExamScore(score);

        // оновлюємо статус
        if (progressService.isCourseCompleted(enrollment)) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());

            // генеруємо сертифікат
            certificateService.issueCertificate(enrollment);

        } else {
            enrollment.setStatus(EnrollmentStatus.ACTIVE);
        }
    }
    public int getProgress(User student, Course course) {

        Enrollment enrollment =
                findByStudentAndCourse(student, course);

        return progressService.calculateProgress(enrollment);
    }
    @Transactional(readOnly = true)
    public User findStudentByUsername(String username) {
        return userService.findByUsername(username);
    }
}