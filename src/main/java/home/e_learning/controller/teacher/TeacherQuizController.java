package home.e_learning.controller.teacher;

import home.e_learning.entity.Lesson;
import home.e_learning.entity.Question;
import home.e_learning.entity.Quiz;
import home.e_learning.service.LessonService;
import home.e_learning.service.QuestionService;
import home.e_learning.service.QuizService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/teacher/courses/{courseId}/lessons/{lessonId}/quiz")
@RequiredArgsConstructor
public class TeacherQuizController {

    private final LessonService lessonService;
    private final QuizService quizService;
    private final QuestionService questionService;

    // 🔹 VIEW / EDIT QUIZ
    @GetMapping
    public String quizForm(@PathVariable Long courseId,
                           @PathVariable Long lessonId,
                           Authentication auth,
                           Model model) {

        Lesson lesson = lessonService.getFullLessonById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));

        validateOwner(lesson, auth);

        Quiz quiz = lesson.getQuiz();
        if (quiz == null) quiz = new Quiz();

        List<Question> questions = questionService.findByQuizIdWithAnswers(quiz.getId());
        quiz.setQuestions(questions);

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", lesson.getCourse());
        model.addAttribute("quiz", quiz);
        model.addAttribute("questions", questions);
        model.addAttribute("courseId", courseId);
        model.addAttribute("lessonId", lessonId);

        return "teacher/quiz-form";
    }

    // 🔹 PREVIEW QUIZ
    @GetMapping("/preview")
    public String previewQuiz(@PathVariable Long courseId,
                              @PathVariable Long lessonId,
                              Model model) {

        Quiz quiz = quizService.findByLessonId(lessonId);
        List<Question> questions = questionService.findByQuizIdWithAnswers(quiz.getId());

        model.addAttribute("questions", questions);
        model.addAttribute("courseId", courseId);
        model.addAttribute("lessonId", lessonId);

        return "teacher/quiz-preview";
    }

    // 🔹 CREATE OR UPDATE QUIZ
    @PostMapping
    public String saveQuiz(@PathVariable Long courseId,
                           @PathVariable Long lessonId,
                           @ModelAttribute Quiz quiz,
                           Authentication auth) {

        Lesson lesson = lessonService.getFullLessonById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));

        validateOwner(lesson, auth);

        quizService.saveOrUpdate(lesson, quiz);

        return "redirect:/teacher/courses/" + courseId + "/lessons/" + lessonId + "/quiz";
    }

    // 🔹 DELETE QUIZ
    @PostMapping("/delete")
    public String deleteQuiz(@PathVariable Long courseId,
                             @PathVariable Long lessonId,
                             Authentication auth) {

        Lesson lesson = lessonService.getFullLessonById(lessonId)
                .orElseThrow(() -> new IllegalArgumentException("Lesson not found"));

        validateOwner(lesson, auth);

        quizService.deleteByLesson(lesson);

        return "redirect:/teacher/courses/" + courseId + "/lessons/" + lessonId + "/view";
    }

    // 🔹 OWNER CHECK
    private void validateOwner(Lesson lesson, Authentication auth) {
        if (!lesson.getCourse().getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your lesson");
        }
    }
}