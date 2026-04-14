package home.e_learning.controller;

import home.e_learning.service.CourseService;
import home.e_learning.entity.Course;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class CoursesController {

    private final CourseService courseService;

    @GetMapping("/courses")
    public String courses(
            @RequestParam(name = "q", required = false) String keyword,
            @RequestParam(name = "page", defaultValue = "0") int page,
            Model model
    ) {
        Page<Course> courses = courseService.getPublishedCourses(keyword, page);
        model.addAttribute("courses", courses);
        model.addAttribute("q", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", courses.getTotalPages());
        return "courses";
    }
}
