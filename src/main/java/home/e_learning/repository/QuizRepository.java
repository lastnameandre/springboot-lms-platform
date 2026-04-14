package home.e_learning.repository;

import home.e_learning.entity.Course;
import home.e_learning.entity.Quiz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuizRepository extends JpaRepository<Quiz, Long> {
    Quiz findByLessonId(Long lessonId);
    @Query("""
        select q from Quiz q
        where q.lesson.course = :course
    """)
    List<Quiz> findByCourse(Course course);

    @Query("""
        select q from Quiz q
        where q.lesson.course = :course
        and q.finalExam = true
    """)
    Optional<Quiz> findFinalExamByCourse(Course course);
}
