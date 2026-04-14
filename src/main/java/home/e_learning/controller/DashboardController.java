package home.e_learning.controller;

import home.e_learning.security.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class DashboardController {

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication,
                            RedirectAttributes redirectAttributes) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        var authorities = userDetails.getAuthorities();

        if (authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {
            return "redirect:/admin/dashboard";
        }

        if (authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"))) {
            return "redirect:/teacher/dashboard";
        }

        if (authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_STUDENT"))) {
            return "redirect:/student/dashboard";
        }
        redirectAttributes.addFlashAttribute(
                "errorMessage",
                "Your account is awaiting role assignment by administrator."
        );
        return "redirect:/info/access-denied";
    }
}