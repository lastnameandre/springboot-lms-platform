package home.e_learning.controller.teacher;

import home.e_learning.entity.Course;
import home.e_learning.entity.Lesson;
import home.e_learning.service.CourseService;
import home.e_learning.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/teacher/courses/{courseId}/lessons")
@RequiredArgsConstructor
public class TeacherLessonController {

    private final LessonService lessonService;
    private final CourseService courseService;

    @GetMapping("/new")
    public String createForm(@PathVariable Long courseId,
                             Authentication auth,
                             Model model) {

        Course course = courseService.getById(courseId);
        validateOwner(course, auth);

        model.addAttribute("lesson", new Lesson());
        model.addAttribute("course", course);

        return "teacher/lesson-form";
    }

    @PostMapping
    public String create(@PathVariable Long courseId,
                         @ModelAttribute Lesson lesson,
                         Authentication auth) {

        lessonService.create(courseId, lesson, auth.getName());
        return "redirect:/teacher/courses/" + courseId;
    }

    @GetMapping("/{lessonId}/edit")
    public String editForm(@PathVariable Long courseId,
                           @PathVariable Long lessonId,
                           Authentication auth,
                           Model model) {

        Course course = courseService.getById(courseId);
        validateOwner(course, auth);

        Lesson lesson = lessonService.getById(lessonId);

        model.addAttribute("lesson", lesson);
        model.addAttribute("course", course);

        return "teacher/lesson-form";
    }

    @PostMapping("/{lessonId}")
    public String update(@PathVariable Long courseId,
                         @PathVariable Long lessonId,
                         @ModelAttribute Lesson lesson,
                         Authentication auth) {

        lessonService.update(courseId, lessonId, lesson, auth.getName());
        return "redirect:/teacher/courses/" + courseId;
    }


    @PostMapping("/{lessonId}/delete")
    public String delete(@PathVariable Long courseId,
                         @PathVariable Long lessonId,
                         Authentication auth) {

        lessonService.delete(courseId, lessonId, auth.getName());
        return "redirect:/teacher/courses/" + courseId;
    }

    @GetMapping("/{lessonId}/view")
    public String viewLesson(@PathVariable Long courseId,
                             @PathVariable Long lessonId,
                             Authentication auth,
                             Model model) {

        Course course = courseService.getById(courseId);
        validateOwner(course, auth);

        Lesson lesson = lessonService.getById(lessonId);

        model.addAttribute("course", course);
        model.addAttribute("lesson", lesson);

        return "teacher/lesson-view";
    }

    private void validateOwner(Course course, Authentication auth) {
        if (!course.getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your course");
        }
    }
}