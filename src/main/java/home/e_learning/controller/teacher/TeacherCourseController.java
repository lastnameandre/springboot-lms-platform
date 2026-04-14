package home.e_learning.controller.teacher;

import home.e_learning.entity.Course;
import home.e_learning.entity.User;
import home.e_learning.entity.Enrollment;
import home.e_learning.service.CourseService;
import home.e_learning.service.EnrollmentService;
import home.e_learning.service.LessonService;
import home.e_learning.service.UserService;
import home.e_learning.util.CourseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@Controller
@RequestMapping("/teacher/courses")
@RequiredArgsConstructor
public class TeacherCourseController {

    private final CourseService courseService;
    private final UserService userService;
    private final LessonService lessonService;
    private final EnrollmentService enrollmentService;

    @GetMapping
    public String list(Model model,
                       Authentication auth,
                       @RequestParam(defaultValue = "0") int page) {

        User teacher = userService.findByUsername(auth.getName());
        Page<Course> courses = courseService.getTeacherCourses(teacher, page);

        model.addAttribute("courses", courses);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", courses.getTotalPages());

        return "teacher/course-list";
    }

    @GetMapping("/new")
    public String form(Model model) {
        model.addAttribute("course", new Course());
        return "teacher/course-form";
    }

    @PostMapping
    public String save(@ModelAttribute Course course,
                       Authentication auth) {

        User teacher = userService.findByUsername(auth.getName());
        courseService.saveCourse(course, teacher);

        return "redirect:/teacher/courses";
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       Model model,
                       Authentication auth) {

        Course course = courseService.getById(id);
        if (course.getStatus() != CourseStatus.DRAFT) {
            throw new IllegalStateException("Cannot edit published course");
        }

        if (!course.getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your course");
        }

        model.addAttribute("course", course);
        return "teacher/course-form";
    }

    //  VIEW / DETAIL COURSE
    @GetMapping("/{id}")
    public String view(@PathVariable Long id,
                       Authentication auth,
                       Model model) {

        Course course = courseService.getById(id);

        if (!course.getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your course");
        }

        model.addAttribute("course", course);
        model.addAttribute("lessons", lessonService.findByCourse(id));
        model.addAttribute("students", enrollmentService.findByCourse(id));

        return "teacher/course-detail";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id,
                         Authentication auth) {

        Course course = courseService.getById(id);
        if (!course.getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your course");
        }

        courseService.delete(id);
        return "redirect:/teacher/courses";
    }

    @PostMapping("/{id}/publish")
    public String publish(@PathVariable Long id,
                          Authentication auth) {

        courseService.publish(id, auth.getName());
        return "redirect:/teacher/courses";
    }

    @PostMapping("/{id}/archive")
    public String archive(@PathVariable Long id,
                          Authentication auth) {

        courseService.archive(id, auth.getName());
        return "redirect:/teacher/courses";
    }

    @GetMapping("/{courseId}/students")
    public String courseStudents(@PathVariable Long courseId,
                                 Authentication auth,
                                 Model model) {

        Course course = courseService.getById(courseId);

        if (!course.getTeacher().getUsername().equals(auth.getName())) {
            throw new AccessDeniedException("Not your course");
        }

        List<Enrollment> enrollments =
                enrollmentService.findByCourse(courseId);

        model.addAttribute("course", course);
        model.addAttribute("enrollments", enrollments);

        return "teacher/course-students";
    }
}