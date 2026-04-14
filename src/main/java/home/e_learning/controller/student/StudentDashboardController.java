package home.e_learning.controller.student;

import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import home.e_learning.security.CustomUserDetails;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.StudentDashboardService;
import home.e_learning.service.UserService;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.Map;

@Controller
@RequestMapping("/student")
@RequiredArgsConstructor
public class StudentDashboardController {

    private final StudentDashboardService dashboardService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {

        User student = userService.findByUsername(auth.getName());

        model.addAttribute("totalEnrollments",
                dashboardService.getEnrollmentCount(student));

        model.addAttribute("paidCount",
                dashboardService.getPaidCount(student));

        model.addAttribute("recentEnrollments",
                dashboardService.getRecentEnrollments(student));
        // ==== PROGRESS ====
        Map<Course, Integer> progressMap = dashboardService.getProgressForStudent(student);
        model.addAttribute("progressMap", progressMap);
        return "student/dashboard";
    }
}