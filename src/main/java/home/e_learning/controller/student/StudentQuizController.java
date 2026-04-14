package home.e_learning.controller.student;

import home.e_learning.entity.*;
import home.e_learning.repository.QuizAttemptRepository;
import home.e_learning.repository.QuizRepository;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.QuizService;
import home.e_learning.service.UserService;
import home.e_learning.util.EnrollmentStatus;
import home.e_learning.util.MaxAttemptsReachedException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student/quiz")
@RequiredArgsConstructor
public class StudentQuizController {

    private final QuizService quizService;
    private final QuizRepository quizRepository;
    private final EnrollmentService enrollmentService;
    private final QuizAttemptRepository attemptRepository;
    private final UserService userService;


    // 🔹 Історія спроб
    @GetMapping("/history/{quizId}")
    public String history(@PathVariable Long quizId,
                          Authentication auth,
                          Model model) {

        User student = userService.findByUsername(auth.getName());

        List<QuizAttempt> attempts =
                quizService.getAttempts(student, quizId);

        model.addAttribute("attempts", attempts);

        return "student/quiz-history";
    }

    // Сторінка списку доступних квізів
    @GetMapping("/list")
    public String listQuizzes(Authentication auth, Model model) {
        User student = userService.findByUsername(auth.getName());
        List<Quiz> quizzes = quizRepository.findAll(); // або по курсах студента
        model.addAttribute("quizzes", quizzes);
        return "student/quiz-list";
    }

    // Старт спроби
    @GetMapping("/start/{quizId}")
    public String startQuiz(@PathVariable Long quizId, Authentication auth, Model model, RedirectAttributes redirectAttributes) {
        User student = userService.findByUsername(auth.getName());
        Quiz quiz = quizRepository.findById(quizId).orElseThrow();

        Enrollment enrollment = enrollmentService.findByStudentAndCourse(student, quiz.getLesson().getCourse());
        // 🔹 перевірка статусу курсу
        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new RuntimeException("Course not active");
        }
        QuizAttempt attempt = null;
        try {
             attempt = quizService.startAttempt(student, quiz.getId());
        }
        catch (MaxAttemptsReachedException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/student/dashboard";
        }
        // стартовий час та ліміт
        model.addAttribute("attempt", attempt);
        model.addAttribute("timeLimit", quiz.getTimeLimitMinutes());
        model.addAttribute("startTime", LocalDateTime.now());

        return "student/quiz-take";
    }

    // Submit квізу
    @PostMapping("/{attemptId}/submit")
    public String submitQuiz(@PathVariable Long attemptId,
                             @RequestParam MultiValueMap<String,String> formData,
                             Model model) {

        QuizAttempt attempt = quizService.submitAttempt(attemptId, formData);

        // 🔹 Підготовка правильних відповідей для кожного питання
        Map<Long, AnswerOption> correctAnswers = new HashMap<>();
        attempt.getQuiz().getQuestions().forEach(q ->
                q.getAnswers().stream()
                        .filter(AnswerOption::isCorrect) // правильна відповідь
                        .findFirst()
                        .ifPresent(opt -> correctAnswers.put(q.getId(), opt))
        );

        model.addAttribute("attempt", attempt);
        model.addAttribute("correctAnswers", correctAnswers); // додаємо в модель

        return "student/quiz-result";
    }
}
