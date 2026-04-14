package home.e_learning.repository;

import home.e_learning.entity.Enrollment;
import home.e_learning.entity.Quiz;
import home.e_learning.entity.QuizAttempt;
import home.e_learning.entity.User;
import home.e_learning.util.AttemptStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface QuizAttemptRepository
        extends JpaRepository<QuizAttempt, Long> {

    long countByEnrollmentAndQuiz(Enrollment enrollment, Quiz quiz);

    List<QuizAttempt> findByEnrollmentAndQuiz(
            Enrollment enrollment, Quiz quiz);

    // Найкраща спроба студента по квізу
    Optional<QuizAttempt> findTopByEnrollmentStudentAndQuizOrderByScoreDesc(User student, Quiz quiz);


    Optional<QuizAttempt>
    findTopByEnrollmentAndQuizOrderByScoreDesc(
            Enrollment enrollment, Quiz quiz);

    List<QuizAttempt>
    findByEnrollment(Enrollment enrollment);

    @Query("""
                select a
                from QuizAttempt a
                join fetch a.quiz q
                join fetch q.questions
                where a.id = :id
            """)
    Optional<QuizAttempt> findFullById(Long id);


        long countByEnrollmentStudentAndQuiz(User student, Quiz quiz);
    boolean existsByEnrollmentAndQuizAndStatus(
            Enrollment enrollment,
            Quiz quiz,
            AttemptStatus status
    );
    @Query("""
       select count(a) > 0
       from QuizAttempt a
       where a.enrollment = :enrollment
       and a.quiz = :quiz
       and a.status = home.e_learning.util.AttemptStatus.FINISHED
       and a.score >= :minScore
       """)
    boolean existsPassedAttempt(@Param("enrollment") Enrollment enrollment,
                                @Param("quiz") Quiz quiz,
                                @Param("minScore") Integer minScore);
}
