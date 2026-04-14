package home.e_learning.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Data
public class LessonProgress {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Enrollment enrollment;

    @ManyToOne
    private Lesson lesson;

    private boolean completed = false;
    private LocalDateTime completedAt;

    private Double score; // опціонально, якщо урок має оцінку
}
