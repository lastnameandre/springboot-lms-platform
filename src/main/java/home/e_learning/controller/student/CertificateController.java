package home.e_learning.controller.student;

import home.e_learning.entity.Certificate;
import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import home.e_learning.service.CertificateService;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.UserService;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.security.Principal;
import java.util.Optional;
@Controller
@RequestMapping("/student/enrollments")
@RequiredArgsConstructor
public class CertificateController {

    private final CertificateService certificateService;
    private final EnrollmentService enrollmentService;
    private final UserService userService;

    @GetMapping("/{enrollmentId}/certificate")
    public String viewCertificate(
            @PathVariable Long enrollmentId,
            Model model) {

        // Отримуємо поточного студента
        User student = userService.findByUsername(
                SecurityContextHolder.getContext().getAuthentication().getName()
        );

        // Отримуємо enrollment
        Enrollment enrollment = enrollmentService.getById(enrollmentId);

        // Перевірка, що це його курс
        if (!enrollment.getStudent().getId().equals(student.getId())) {
            throw new AccessDeniedException("Not your enrollment");
        }

        // Перевірка статусу курсу
        if (enrollment.getStatus() != EnrollmentStatus.COMPLETED) {
            model.addAttribute("message", "Course not yet completed");
            return "student/certificate-waiting"; // сторінка "Waiting for final grading"
        }

        // Генеруємо / отримуємо сертифікат
        Certificate cert = certificateService.issueCertificate(enrollment);

        model.addAttribute("certificate", cert);
        return "student/certificate"; // твоя сторінка сертифіката
    }
}
