package home.e_learning.controller.student;

import home.e_learning.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create/{id}")
    public String createPayment(@PathVariable Long id,
                                Authentication auth) {

        String checkoutUrl =
                paymentService.createFakeCheckout(id, auth.getName());

        return "redirect:" + checkoutUrl;
    }

    @GetMapping("/checkout")
    public String checkout(@RequestParam Long enrollmentId,
                           Model model) {

        model.addAttribute("enrollmentId", enrollmentId);
        return "payment/checkout";
    }

    @PostMapping("/success")
    public String success(@RequestParam Long enrollmentId,
                          Authentication auth,
                          RedirectAttributes redirectAttributes) {

        paymentService.confirmPayment(enrollmentId, auth.getName());

        redirectAttributes.addFlashAttribute(
                "paymentSuccess",
                "Payment completed successfully 🎉");

        return "redirect:/student/dashboard";
    }

    @GetMapping("/cancel")
    public String cancel() {
        return "redirect:/student/dashboard";
    }
}
