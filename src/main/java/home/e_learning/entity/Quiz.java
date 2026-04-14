package home.e_learning.entity;

import home.e_learning.util.QuizStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Quiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    //  1:1 з Lesson
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id")
    private Lesson lesson;

    // Питання
    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Question> questions = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    private QuizStatus status = QuizStatus.DRAFT;
    // скільки хвилин дається
    private Integer timeLimitMinutes = 15;
    // скільки дозволено спроб
    private Integer maxAttempts = 3;
    @Column(nullable = false)
    private boolean finalExam = false;
}