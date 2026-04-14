package home.e_learning.controller.student;

import home.e_learning.entity.Course;
import home.e_learning.entity.User;
import home.e_learning.repository.CourseRepository;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.UserService;
import home.e_learning.util.CourseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequiredArgsConstructor
@RequestMapping("/enroll")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final CourseRepository courseRepository;
    private final UserService userService;

    @PostMapping("/{courseId}")
    public String enroll(@PathVariable Long courseId, Authentication auth) {
        User student = userService.findByUsername(auth.getName());
        Course course = courseRepository.findById(courseId).orElseThrow();
        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new RuntimeException("Cannot enroll in a course that is not published");
        }
        enrollmentService.enroll(student, course);

        return "redirect:/courses";
    }
}
