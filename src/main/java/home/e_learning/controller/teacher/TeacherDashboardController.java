package home.e_learning.controller.teacher;

import home.e_learning.entity.User;
import home.e_learning.service.TeacherDashboardService;
import home.e_learning.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/teacher")
@RequiredArgsConstructor
public class TeacherDashboardController {

    private final TeacherDashboardService dashboardService;
    private final UserService userService;

    @GetMapping("/dashboard")
    public String dashboard(Authentication auth, Model model) {

        User teacher = userService.findByUsername(auth.getName());

        model.addAttribute("courseCount",
                dashboardService.getCourseCount(teacher));

        model.addAttribute("enrollmentCount",
                dashboardService.getEnrollmentCount(teacher));

        model.addAttribute("studentCount",
                dashboardService.getStudentCount(teacher));

        model.addAttribute("topCourses",
                dashboardService.getTopCourses(teacher));

        return "teacher/dashboard";
    }
}