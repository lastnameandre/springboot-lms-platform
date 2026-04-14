package home.e_learning.service;

import home.e_learning.entity.AnswerOption;
import home.e_learning.entity.Question;
import home.e_learning.repository.AnswerOptionRepository;
import home.e_learning.repository.AnswerRepository;
import home.e_learning.repository.QuestionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AnswerOptionService {

    private final AnswerOptionRepository answerOptionRepository;
    private final QuestionRepository questionRepository;

    public AnswerOption save(Long questionId, AnswerOption answerOption) {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));

        // Якщо нова відповідь correct=true, скидаємо correct у всіх інших
        if (answerOption.isCorrect()) {
            question.getAnswers().forEach(a -> {
                a.setCorrect(false);
                answerOptionRepository.save(a);
            });
            answerOptionRepository.flush();
        }

        answerOption.setQuestion(question);
        return answerOptionRepository.saveAndFlush(answerOption);
    }

    public AnswerOption update(Long answerId, AnswerOption updated) {
        AnswerOption existing = answerOptionRepository.findById(answerId)
                .orElseThrow(() -> new IllegalArgumentException("Answer not found"));

        if (updated.isCorrect()) {
            existing.getQuestion().getAnswers().forEach(a -> {
                if (!a.getId().equals(answerId)) {
                    a.setCorrect(false);
                    answerOptionRepository.save(a); // обов’язково save
                }
            });
            answerOptionRepository.flush();
        }

        existing.setText(updated.getText());
        existing.setCorrect(updated.isCorrect());
        return answerOptionRepository.saveAndFlush(existing);
    }

    public void delete(Long answerId) {
        answerOptionRepository.deleteById(answerId);
    }

    public AnswerOption getById(Long answerId) {
        return answerOptionRepository.findById(answerId)
                .orElseThrow(() -> new IllegalArgumentException("Answer not found"));
    }
}
