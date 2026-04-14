package home.e_learning.controller.admin;

import home.e_learning.service.AdminUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminUserService adminUserService;

    @GetMapping("/dashboard")
    public String dashboard(Model model) {

        model.addAttribute("userCount",
                adminUserService.getUserCount());

        model.addAttribute("adminCount",
                adminUserService.getRoleCount("ADMIN"));

        model.addAttribute("teacherCount",
                adminUserService.getRoleCount("TEACHER"));

        model.addAttribute("studentCount",
                adminUserService.getRoleCount("STUDENT"));

        model.addAttribute("latestUsers",
                adminUserService.getLatestUsers());

        return "admin/dashboard";
    }
}
