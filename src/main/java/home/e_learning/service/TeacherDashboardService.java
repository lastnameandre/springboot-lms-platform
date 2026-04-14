package home.e_learning.service;

import home.e_learning.entity.User;
import home.e_learning.repository.CourseRepository;
import home.e_learning.repository.EnrollmentRepository;
import home.e_learning.util.TopCourseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TeacherDashboardService {

    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public long getCourseCount(User teacher) {
        return courseRepository.countByTeacher(teacher);
    }

    public long getEnrollmentCount(User teacher) {
        return enrollmentRepository.countByTeacher(teacher);
    }

    public long getStudentCount(User teacher) {
        return enrollmentRepository.countDistinctStudentsByTeacher(teacher);
    }

    public List<TopCourseDTO> getTopCourses(User teacher) {
        Pageable top3 = PageRequest.of(0, 3);
        List<Object[]> raw = enrollmentRepository.topCourses(teacher, top3);

        return raw.stream()
                .map(r -> new TopCourseDTO(
                        (Long) r[0],
                        (String) r[1],
                        (Long) r[2]
                ))
                .toList();
    }
}
