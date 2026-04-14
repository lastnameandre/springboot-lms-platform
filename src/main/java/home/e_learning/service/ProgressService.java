package home.e_learning.service;

import home.e_learning.entity.*;
import home.e_learning.repository.EnrollmentRepository;
import home.e_learning.repository.QuizAttemptRepository;
import home.e_learning.repository.QuizRepository;
import home.e_learning.util.AttemptStatus;
import home.e_learning.util.EnrollmentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
@RequiredArgsConstructor
public class ProgressService {

    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final EnrollmentRepository enrollmentRepository;

    public int calculateProgress(Enrollment enrollment) {

        List<Quiz> quizzes =
                quizRepository.findByCourse(enrollment.getCourse())
                        .stream()
                        .filter(q -> !q.isFinalExam())
                        .toList();

        int total = quizzes.size();
        int passed = 0;

        for (Quiz quiz : quizzes) {

            Optional<QuizAttempt> best =
                    attemptRepository
                            .findTopByEnrollmentAndQuizOrderByScoreDesc(
                                    enrollment, quiz);

            if (best.isPresent()) {

                QuizAttempt attempt = best.get();

                if (attempt.getStatus() == AttemptStatus.FINISHED
                        && attempt.getScore() != null
                        && attempt.getScore() >= 60) {
                    passed++;
                }
            }
        }

        if (total == 0) {
            return 0;
        }

        return (passed * 100) / total;
    }

    public boolean isCourseCompleted(Enrollment enrollment) {

        boolean allQuizzesPassed =
                areAllCourseQuizzesPassed(enrollment);

        boolean finalPassed =
                enrollment.getFinalExamScore() != null
                        && enrollment.getFinalExamScore() >= 60;

        return allQuizzesPassed && finalPassed;
    }

    public boolean areAllCourseQuizzesPassed(Enrollment enrollment) {

        List<Quiz> quizzes =
                quizRepository.findByCourse(enrollment.getCourse())
                        .stream()
                        .filter(q -> !q.isFinalExam())
                        .toList();

        for (Quiz quiz : quizzes) {

            Optional<QuizAttempt> best =
                    attemptRepository
                            .findTopByEnrollmentAndQuizOrderByScoreDesc(
                                    enrollment, quiz);

            if (best.isEmpty()) {
                return false;
            }

            QuizAttempt attempt = best.get();

            if (attempt.getStatus() != AttemptStatus.FINISHED
                    || attempt.getScore() == null
                    || attempt.getScore() < 60) {
                return false;
            }
        }

        return true;
    }
    public void updateEnrollmentStatusIfCompleted(Enrollment enrollment) {
        if (enrollment.getStatus() != null &&
                enrollment.getStatus() != EnrollmentStatus.COMPLETED &&
                isCourseCompleted(enrollment)) {

            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now()); // якщо є поле completedAt
            enrollmentRepository.save(enrollment);
        }
    }
}