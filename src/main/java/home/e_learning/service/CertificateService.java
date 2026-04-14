package home.e_learning.service;

import home.e_learning.entity.Certificate;
import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import home.e_learning.repository.CertificateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class CertificateService {

    private final CertificateRepository certificateRepository;

    public Certificate issueCertificate(Enrollment enrollment) {

        // якщо вже існує — не створюємо дубль
        Optional<Certificate> existing = certificateRepository
                .findByStudentAndCourse(enrollment.getStudent(), enrollment.getCourse());

        if (existing.isPresent()) return existing.get();

        Certificate cert = new Certificate();
        cert.setStudent(enrollment.getStudent());
        cert.setCourse(enrollment.getCourse());
        cert.setIssuedAt(LocalDateTime.now());
        cert.setCertificateCode(UUID.randomUUID().toString());

        return certificateRepository.save(cert);
    }

    @Transactional(readOnly = true)
    public Optional<Certificate> getCertificate(Enrollment enrollment) {
        return certificateRepository.findByStudentAndCourse(
                enrollment.getStudent(),
                enrollment.getCourse()
        );
    }
}