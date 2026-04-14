package home.e_learning.controller.teacher;

import home.e_learning.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@RequiredArgsConstructor
@Controller
@RequestMapping("/teacher")
public class TeacherGradeController {
    private final EnrollmentService enrollmentService;

    @PostMapping("/enrollments/{id}/grade")
    public String gradeFinal(@PathVariable Long id,
                             @RequestParam Integer score,
                             Authentication auth,
                             RedirectAttributes redirectAttributes) {

        enrollmentService.setFinalExamScore(id, score, auth.getName());

        redirectAttributes.addFlashAttribute("success",
                "Final grade saved");

        return "redirect:/teacher/courses";
    }
}
