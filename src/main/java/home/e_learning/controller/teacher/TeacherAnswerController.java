package home.e_learning.controller.teacher;

import home.e_learning.entity.AnswerOption;
import home.e_learning.entity.Question;
import home.e_learning.service.AnswerOptionService;
import home.e_learning.service.QuestionService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;

@Controller
@RequestMapping("/teacher/courses/{courseId}/lessons/{lessonId}/quiz/questions/{questionId}/answers")
@RequiredArgsConstructor
public class TeacherAnswerController {

    private final AnswerOptionService answerOptionService;
    private final QuestionService questionService;

    // 🔹 CREATE FORM
    @GetMapping("/new")
    public String newAnswer(@PathVariable Long courseId,
                            @PathVariable Long lessonId,
                            @PathVariable Long questionId,
                            Model model) {

        model.addAttribute("question", questionService.getById(questionId));
        model.addAttribute("answerOption", new AnswerOption());
        model.addAttribute("courseId", courseId);
        model.addAttribute("lessonId", lessonId);

        return "teacher/answer-form";
    }
    // 🔹 SAVE
    @PostMapping
    public String saveAnswer(@PathVariable Long courseId,
                             @PathVariable Long lessonId,
                             @PathVariable Long questionId,
                             @ModelAttribute AnswerOption answerOption,
                             HttpServletRequest request) {
        System.out.println("ALL PARAMS: " + Arrays.toString(request.getParameterValues("correct")));
        System.out.println("MODEL correct: " + answerOption.isCorrect());
        answerOptionService.save(questionId, answerOption);
        return "redirect:/teacher/courses/" + courseId + "/lessons/" + lessonId + "/quiz";
    }

    // UPDATE
    @PostMapping("/{answerId}")
    public String updateAnswer(@PathVariable Long courseId,
                               @PathVariable Long lessonId,
                               @PathVariable Long questionId,
                               @PathVariable Long answerId,
                               @ModelAttribute AnswerOption answerOption) {
        System.out.println("CORRECT VALUE FROM FORM: " + answerOption.isCorrect());
        answerOptionService.update(answerId, answerOption);
        return "redirect:/teacher/courses/" + courseId + "/lessons/" + lessonId + "/quiz";
    }
    // EDIT FORM
    @GetMapping("/{answerId}/edit")
    public String editAnswer(@PathVariable Long courseId,
                             @PathVariable Long lessonId,
                             @PathVariable Long questionId,
                             @PathVariable Long answerId,
                             Model model) {

        AnswerOption existingAnswer = answerOptionService.getById(answerId);
        model.addAttribute("answerOption", existingAnswer);
        model.addAttribute("question", existingAnswer.getQuestion());
        model.addAttribute("courseId", courseId);
        model.addAttribute("lessonId", lessonId);

        return "teacher/answer-form";
    }

    // 🔹 DELETE
    @PostMapping("/{answerId}/delete")
    public String deleteAnswer(@PathVariable Long courseId,
                               @PathVariable Long lessonId,
                               @PathVariable Long questionId,
                               @PathVariable Long answerId) {

        answerOptionService.delete(answerId);
        return "redirect:/teacher/courses/" + courseId + "/lessons/" + lessonId + "/quiz";
    }
    // 🔹 LIST ANSWERS / Manage page
    @GetMapping
    public String listAnswers(@PathVariable Long courseId,
                              @PathVariable Long lessonId,
                              @PathVariable Long questionId,
                              Model model) {

        Question question = questionService.getById(questionId);
        model.addAttribute("question", question);
        model.addAttribute("answers", question.getAnswers());
        model.addAttribute("courseId", courseId);
        model.addAttribute("lessonId", lessonId);

        return "teacher/answer-list"; // нова сторінка для менеджу відповідей
    }
}