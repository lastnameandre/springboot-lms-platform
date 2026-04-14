package home.e_learning.service;

import home.e_learning.entity.Course;
import home.e_learning.entity.Enrollment;
import home.e_learning.entity.User;
import home.e_learning.repository.EnrollmentRepository;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentDashboardService {
    private final ProgressService progressService;
    private final EnrollmentRepository enrollmentRepository;

    public long getEnrollmentCount(User student) {
        return enrollmentRepository.countByStudent(student);
    }

    public long getPaidCount(User student) {
        return enrollmentRepository.countByStudentAndStatusIn(student, List.of(EnrollmentStatus.ACTIVE, EnrollmentStatus.COMPLETED));
    }

    public List<Enrollment> getRecentEnrollments(User student) {
        Pageable top3 = PageRequest.of(0, 3);
        return enrollmentRepository.findRecentByStudent(student, top3);
    }
    public Map<Course, Integer> getProgressForStudent(User student) {

        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student);

        Map<Course,Integer> map = new HashMap<>();

        for (Enrollment e : enrollments) {
            // Перевірка завершення курсу
            progressService.updateEnrollmentStatusIfCompleted(e);

            int progress = progressService.calculateProgress(e);
            map.put(e.getCourse(), progress);
        }

        return map;
    }
}
