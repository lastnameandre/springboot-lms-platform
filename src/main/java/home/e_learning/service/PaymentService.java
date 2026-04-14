package home.e_learning.service;

import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import home.e_learning.repository.EnrollmentRepository;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final EnrollmentService enrollmentService;

    public String createFakeCheckout(Long enrollmentId, String username) {

        Enrollment enrollment = enrollmentService.getById(enrollmentId);

        if (!enrollment.getStudent().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your enrollment");
        }

        if (enrollment.getStatus() != EnrollmentStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Already paid or invalid status");
        }

        // Імітація створення checkout
        return "/payment/checkout?enrollmentId=" + enrollmentId;
    }

    @Transactional
    public void confirmPayment(Long enrollmentId, String username) {

        Enrollment enrollment = enrollmentService.getById(enrollmentId);

        if (!enrollment.getStudent().getUsername().equals(username)) {
            throw new AccessDeniedException("Not your enrollment");
        }

        if (enrollment.getStatus() != EnrollmentStatus.PENDING_PAYMENT) {
            throw new IllegalStateException("Payment already processed");
        }

        enrollmentService.markAsPaid(enrollmentId, username);
    }
}
