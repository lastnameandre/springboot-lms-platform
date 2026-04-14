package home.e_learning.repository;

import home.e_learning.entity.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    @Query("select q from Question q left join fetch q.answers where q.id = :id")
    Optional<Question> findByIdWithAnswers(@Param("id") Long id);

    @Query("select q from Question q left join fetch q.answers where q.quiz.id = :quizId order by q.id")
    List<Question> findByQuizIdWithAnswers(@Param("quizId") Long quizId);
}