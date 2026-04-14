package home.e_learning.controller.teacher;

import home.e_learning.entity.*;
import home.e_learning.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teacher/courses/{courseId}/lessons/{lessonId}/quiz/questions")
@RequiredArgsConstructor
public class TeacherQuestionController {

    private final LessonService lessonService;
    private final QuestionService questionService;

    // 🔹 CREATE FORM
    @GetMapping("/new")
    public String createForm(@PathVariable Long courseId,
                             @PathVariable Long lessonId,
                             Authentication auth,
                             Model model) {

        Lesson lesson = lessonService.getById(lessonId);
        validateOwner(lesson, auth);

        model.addAttribute("lesson", lesson);
        model.addAttribute("quiz", lesson.getQuiz());
        model.addAttribute("question", new Question());

        return "teacher/question-form";
    }

    // 🔹 CREATE
    @PostMapping
    public String create(@PathVariable Long courseId,
                         @PathVariable Long lessonId,
                         @ModelAttribute Question question,
                         Authentication auth) {

        Lesson lesson = lessonService.getById(lessonId);
        validateOwner(lesson, auth);

        questionService.create(lesson.getQuiz(), question);

        return "redirect:/teacher/courses/" + courseId +
                "/lessons/" + lessonId + "/quiz";
    }

    // 🔹 EDIT FORM
    @GetMapping("/{questionId}/edit")
    public String editForm(@PathVariable Long courseId,
                           @PathVariable Long lessonId,
                           @PathVariable Long questionId,
                           Authentication auth,
                           Model model) {

        Lesson lesson = lessonService.getById(lessonId);
        validateOwner(lesson, auth);

        Question question = questionService.getById(questionId);

        model.addAttribute("lesson", lesson);
        model.addAttribute("quiz", lesson.getQuiz());
        model.addAttribute("question", question);

        return "teacher/question-form";
    }

    // 🔹 UPDATE
    @PostMapping("/{questionId}")
    public String update(@PathVariable Long courseId,
                         @PathVariable Long lessonId,
                         @PathVariable Long questionId,
                         @ModelAttribute Question updated,
                         Authentication auth) {

        Lesson lesson = lessonService.getById(lessonId);
        validateOwner(lesson, auth);

        questionService.update(questionId, updated);

        return "redirect:/teacher/courses/" + courseId +
                "/lessons/" + lessonId + "/quiz";
    }

    // 🔹 DELETE
    @PostMapping("/{questionId}/delete")
    public String delete(@PathVariable Long courseId,
                         @PathVariable Long lessonId,
                         @PathVariable Long questionId,
                         Authentication auth) {

        Lesson lesson = lessonService.getById(lessonId);
        validateOwner(lesson, auth);

        questionService.delete(questionId);

        return "redirect:/teacher/courses/" + courseId +
                "/lessons/" + lessonId + "/quiz";
    }

    private void validateOwner(Lesson lesson, Authentication auth) {
        if (!lesson.getCourse().getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your lesson");
        }
    }
}
