//package home.e_learning.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//
//import java.time.LocalDateTime;
//import java.util.ArrayList;
//import java.util.List;

//@Entity
//@Data
//public class Homework {
//    @Id @GeneratedValue
//    private Long id;
//
//    private String title;
//
//    @Lob
//    private String description;
//
//    @OneToOne
//    private Lesson lesson;
//
//    private LocalDateTime dueDate;
//
//    @OneToMany(mappedBy = "homework")
//    private List<HomeworkSubmission> submissions = new ArrayList<>();
//
//}
