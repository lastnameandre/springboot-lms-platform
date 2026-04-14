package home.e_learning.controller.student;

import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.Lesson;
import home.e_learning.entity.User;
import home.e_learning.service.CourseService;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.LessonService;
import home.e_learning.service.UserService;
import home.e_learning.util.CourseStatus;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentCourseController {

    private final CourseService courseService;
    private final EnrollmentService enrollmentService;
    private final LessonService lessonService;
    private final UserService userService;

    // ===============================
    // 📚 Course Catalog
    // ===============================
    @GetMapping("/courses")
    public String listCourses(Model model,
                              Authentication auth,
                              @RequestParam(defaultValue = "0") int page,
                              @RequestParam(required = false) String q) {

        User student = userService.findByUsername(auth.getName());

        Page<Course> courses = courseService.getPublishedCourses(q, page);
        Page<Enrollment> enrollments =
                enrollmentService.findByStudentUsername(student.getUsername(), page);

        Set<Long> enrolledIds = enrollments.stream()
                .map(e -> e.getCourse().getId())
                .collect(Collectors.toSet());

        model.addAttribute("courses", courses);
        model.addAttribute("enrolledIds", enrolledIds);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", courses.getTotalPages());
        model.addAttribute("q", q);

        return "student/course-list";
    }

    @PostMapping("/courses/enroll/{courseId}")
    public String enroll(@PathVariable Long courseId,
                         Authentication auth) {

        User student = userService.findByUsername(auth.getName());
        Course course = courseService.getById(courseId);

        enrollmentService.enroll(student, course);

        return "redirect:/student/enrollments";
    }

    // ===============================
    // 📖 My Enrollments
    // ===============================
    @GetMapping("/enrollments")
    public String myEnrollments(Authentication auth,
                                Model model) {

        User student = userService.findByUsername(auth.getName());

        List<Enrollment> enrollments =
                enrollmentService.findByStudent(student);

        model.addAttribute("enrollments", enrollments);

        return "student/my-enrollments";
    }

    // ===============================
    // 📘 Enrollment Details
    // ===============================
    @GetMapping("/enrollments/{enrollmentId}")
    public String enrollmentDetails(@PathVariable Long enrollmentId,
                                    Authentication auth,
                                    Model model) {

        Enrollment enrollment = enrollmentService.getById(enrollmentId);

        // Перевірка власника
        if (!enrollment.getStudent().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not yours");
        }

        // Перевірка статусу курсу
        if (enrollment.getCourse().getStatus() != CourseStatus.PUBLISHED) {
            model.addAttribute("error", "Course is not available yet");
            return "student/dashboard";
        }

        // Якщо курс COMPLETED, можна відображати сертифікат
        if (enrollment.getStatus() == EnrollmentStatus.COMPLETED) {
            model.addAttribute("enrollment", enrollment);
            model.addAttribute("lessons", lessonService.findByCourse(enrollment.getCourse().getId()));
            model.addAttribute("showCertificate", true);
            return "student/course-view";
        }

        // Якщо курс ще чекає на оплату
        if (enrollment.getStatus() == EnrollmentStatus.PENDING_PAYMENT) {
            model.addAttribute("error", "Course is not active yet. Please complete payment.");
            return "student/dashboard";
        }

        // Для ACTIVE та WAITING_FINAL
        if (enrollment.getStatus() == EnrollmentStatus.ACTIVE
                || enrollment.getStatus() == EnrollmentStatus.WAITING_FINAL) {

            List<Lesson> lessons = lessonService.findByCourse(enrollment.getCourse().getId());
            model.addAttribute("enrollment", enrollment);
            model.addAttribute("lessons", lessons);
            return "student/course-view";
        }

        // Для CANCELLED або інших статусів
        model.addAttribute("error", "Course cannot be accessed at this moment.");
        return "student/dashboard";
    }
}