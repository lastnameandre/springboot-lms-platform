package home.e_learning.service;

import home.e_learning.entity.Course;
import home.e_learning.entity.Lesson;
import home.e_learning.entity.Quiz;
import home.e_learning.repository.CourseRepository;
import home.e_learning.repository.LessonRepository;
import home.e_learning.repository.QuizRepository;
import home.e_learning.util.CourseStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;
    private final QuizRepository quizRepository;

    public Lesson getById(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));
    }
    public Optional<Lesson> getFullLessonById(Long lessonId) {
        return lessonRepository.findFullById(lessonId);
    }

    public List<Lesson> findByCourse(Long courseId) {
        return lessonRepository.findByCourseIdOrderByIdAsc(courseId);
    }

    @Transactional
    public void create(Long courseId, Lesson lesson, String username) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new RuntimeException("Course not found"));

        if (!course.getTeacher().getUsername().equals(username)) {
            throw new AccessDeniedException("Not allowed to add lesson to this course");
        }

        lesson.setCourse(course);
        lessonRepository.save(lesson);
    }

    @Transactional
    public void update(Long courseId, Long lessonId, Lesson updatedLesson, String username) {
        Lesson lesson = getById(lessonId);

        if (!lesson.getCourse().getId().equals(courseId)) {
            throw new IllegalArgumentException("Lesson does not belong to this course");
        }

        if (!lesson.getCourse().getTeacher().getUsername().equals(username)) {
            throw new AccessDeniedException("Not allowed to update this lesson");
        }

        lesson.setTitle(updatedLesson.getTitle());
        lesson.setContent(updatedLesson.getContent());
    }

    @Transactional
    public void delete(Long courseId, Long lessonId, String username) {
        Lesson lesson = getById(lessonId);

        if (!lesson.getCourse().getId().equals(courseId)) {
            throw new IllegalArgumentException("Lesson does not belong to this course");
        }

        if (!lesson.getCourse().getTeacher().getUsername().equals(username)) {
            throw new AccessDeniedException("Not allowed to delete this lesson");
        }

        lessonRepository.delete(lesson);
    }
    @Transactional
    public void createQuiz(Long lessonId, Quiz quiz, String username) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found"));

        if (!lesson.getCourse().getTeacher().getUsername().equals(username)) {
            throw new AccessDeniedException("Not allowed");
        }

        lesson.setQuiz(quiz);
        quizRepository.save(quiz);
    }

}