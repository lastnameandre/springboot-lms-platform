//package home.e_learning.entity;
//
//import jakarta.persistence.*;
//import lombok.Data;
//import java.time.LocalDateTime;
//
//@Entity
//@Data
//public class HomeworkSubmission {
//    @Id @GeneratedValue
//    private Long id;
//
//    @ManyToOne
//    private Homework homework;
//
//    @ManyToOne
//    private Enrollment enrollment; // хто здав
//
//    @Lob
//    private String answerText;
//
//    private String filePath; // опціонально: шлях до збереженого файлу
//
//    private LocalDateTime submittedAt;
//
//    private Double grade; // оцінка вчителя
//    private String teacherComment;
//}
