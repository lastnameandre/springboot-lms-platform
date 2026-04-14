package home.e_learning.controller.student;

import home.e_learning.entity.Enrollment;
import home.e_learning.entity.Lesson;
import home.e_learning.entity.User;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.LessonService;
import home.e_learning.service.UserService;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/student/enrollments/{enrollmentId}/lessons")
@RequiredArgsConstructor
public class StudentLectureController {

    private final EnrollmentService enrollmentService;
    private final LessonService lessonService;
    private final UserService userService;

    @GetMapping("/{lessonId}")
    public String viewLesson(@PathVariable Long enrollmentId,
                             @PathVariable Long lessonId,
                             Authentication auth,
                             Model model) {

        // 1️⃣ Отримуємо студента
        User student = userService.findByUsername(auth.getName());

        // 2️⃣ Отримуємо enrollment
        Enrollment enrollment = enrollmentService.getById(enrollmentId);

        // 3️⃣ Перевірка що це його enrollment
        if (!enrollment.getStudent().getId().equals(student.getId())) {
            throw new AccessDeniedException("Not your enrollment");
        }

        // 4️⃣ Перевірка ACTIVE
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new RuntimeException("Course not active");
        }

        // 5️⃣ Отримуємо lesson
        Lesson lesson = lessonService.getById(lessonId);

        // 6️⃣ Перевірка що lesson належить курсу
        if (!lesson.getCourse().getId()
                .equals(enrollment.getCourse().getId())) {
            throw new AccessDeniedException("Lesson not in this course");
        }
        model.addAttribute("lesson", lesson);
        model.addAttribute("course", enrollment.getCourse());
        model.addAttribute("enrollment", enrollment);

        return "student/lesson-view";
    }
}
