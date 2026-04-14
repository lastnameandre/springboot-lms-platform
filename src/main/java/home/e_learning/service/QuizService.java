package home.e_learning.service;

import home.e_learning.entity.*;
import home.e_learning.repository.AnswerOptionRepository;
import home.e_learning.repository.QuizAttemptRepository;
import home.e_learning.repository.QuizRepository;
import home.e_learning.util.AttemptStatus;
import home.e_learning.util.EnrollmentStatus;
import home.e_learning.util.MaxAttemptsReachedException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.MultiValueMap;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;


@Service
@RequiredArgsConstructor
@Transactional
public class QuizService {
    private final EnrollmentService enrollmentService;
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final ProgressService progressService;
    private final CertificateService certificateService;

    public void saveOrUpdate(Lesson lesson, Quiz quiz) {

        Quiz existing = lesson.getQuiz();

        if (existing != null) {
            existing.setTitle(quiz.getTitle());
        } else {
            quiz.setLesson(lesson);
            lesson.setQuiz(quiz);
            quizRepository.save(quiz);
        }
    }

    public void deleteByLesson(Lesson lesson) {
        Quiz quiz = lesson.getQuiz();
        if (quiz != null) {
            lesson.setQuiz(null);
            quizRepository.delete(quiz);
        }
    }

    public Quiz findByLessonId(Long lessonId) {
        return quizRepository.findByLessonId(lessonId);
    }
    @Transactional
    public QuizAttempt startAttempt(User student, Long quizId) {

        Quiz quiz = quizRepository.findById(quizId).orElseThrow();
        long attemptCount = attemptRepository.countByEnrollmentStudentAndQuiz(student, quiz);
        if (attemptCount >= quiz.getMaxAttempts()) {
            throw new MaxAttemptsReachedException("You have reached the maximum number of attempts for this quiz.");
        }
        Course course = quiz.getLesson().getCourse();

        Enrollment enrollment =
                enrollmentService.findByStudentAndCourse(student, course);

        long attempts =
                attemptRepository.countByEnrollmentAndQuiz(enrollment, quiz);

        if (quiz.getMaxAttempts() != null &&
                attempts >= quiz.getMaxAttempts()) {
            throw new RuntimeException("Max attempts reached");
        }

        //  Якщо фінальний екзамен — перевірити прогрес
        if (quiz.isFinalExam()) {

            int progress =
                    progressService.calculateProgress(enrollment);

            if (progress < 100) {
                throw new RuntimeException(
                        "Complete all quizzes first");
            }
        }

        QuizAttempt attempt = new QuizAttempt();
        attempt.setEnrollment(enrollment);
        attempt.setQuiz(quiz);
        attempt.setStartedAt(LocalDateTime.now());
        attempt.setStatus(AttemptStatus.IN_PROGRESS);

        return attemptRepository.save(attempt);
    }

    public List<QuizAttempt> getAttempts(User student, Long quizId) {
        Quiz quiz = quizRepository.findById(quizId).orElseThrow();
        Course course = quiz.getLesson().getCourse();
        Enrollment enrollment = enrollmentService.findByStudentAndCourse(student, course);

        return attemptRepository.findByEnrollmentAndQuiz(enrollment, quiz);
    }
    @Transactional
    public QuizAttempt submitAttempt(Long attemptId, MultiValueMap<String,String> formData) {

        QuizAttempt attempt = attemptRepository.findFullById(attemptId).orElseThrow();

        if (attempt.getFinishedAt() != null) {
            throw new RuntimeException("Attempt already submitted");
        }

        int correctCount = 0;

        for (Question q : attempt.getQuiz().getQuestions()) {

            String selectedOptionIdStr = formData.getFirst("question_" + q.getId());
            if (selectedOptionIdStr == null) continue;

            Long selectedOptionId = Long.parseLong(selectedOptionIdStr);
            AnswerOption selected = answerOptionRepository.findById(selectedOptionId).orElse(null);

            boolean correct = selected != null && selected.isCorrect();

            QuizAnswer answer = new QuizAnswer();
            answer.setAttempt(attempt);
            answer.setQuestion(q);
            answer.setSelectedOption(selected);
            answer.setCorrect(correct);

            attempt.addAnswer(answer);

            if (correct) correctCount++;
        }

        int score = (int) ((correctCount * 100.0) / attempt.getQuiz().getQuestions().size());
        attempt.setScore(score);
        attempt.setFinishedAt(LocalDateTime.now());
        attempt.setStatus(AttemptStatus.FINISHED);
        System.out.println("STATUS = " + attempt.getStatus());
        QuizAttempt saved = attemptRepository.save(attempt);

        // автоматично оновлюємо прогрес курсу
        Enrollment enrollment = attempt.getEnrollment();
        if (progressService.areAllCourseQuizzesPassed(enrollment)) {
            // якщо студент пройшов всі НЕ фінальні квізи
            enrollment.setStatus(EnrollmentStatus.WAITING_FINAL);
        }
        if (progressService.isCourseCompleted(enrollment)) {
            enrollment.setStatus(EnrollmentStatus.COMPLETED);
            enrollment.setCompletedAt(LocalDateTime.now());

            certificateService.issueCertificate(enrollment);
        }
        return saved;
    }
}
