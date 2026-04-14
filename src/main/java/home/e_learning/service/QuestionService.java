package home.e_learning.service;

import home.e_learning.entity.Question;
import home.e_learning.entity.Quiz;
import home.e_learning.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class QuestionService {

    private final QuestionRepository questionRepository;

    public Question getById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Question not found"));
    }

    public void create(Quiz quiz, Question question) {
        question.setQuiz(quiz);
        questionRepository.save(question);
    }

    public void update(Long id, Question updated) {
        Question question = getById(id);
        question.setText(updated.getText());
    }

    public void delete(Long id) {
        questionRepository.deleteById(id);
    }
    public List<Question> findByQuizIdWithAnswers(Long quizId) {
        return questionRepository.findByQuizIdWithAnswers(quizId);
    }
    public Question findByIdWithAnswers(Long questionId) {
        return questionRepository.findById(questionId)
                .map(q -> {
                    // примусово завантажуємо answers
                    q.getAnswers().size();
                    return q;
                })
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
    }
}