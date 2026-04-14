package home.e_learning.repository;

import home.e_learning.entity.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByCourseIdOrderByIdAsc(Long courseId);
    @Query("""
       SELECT l FROM Lesson l
       JOIN FETCH l.course c
       JOIN FETCH c.teacher
       LEFT JOIN FETCH l.quiz q
       LEFT JOIN FETCH q.questions
       WHERE l.id = :id
       """)
    Optional<Lesson> findFullById(Long id);


}
