/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package sdams.student;

/**
 *
 * @author Cheong Wen Kang
 */
import java.time.LocalDate;

public class InstructorRating {

    private String RatingID;
    private String InstructorID;
    private String StudentID;
    private String ClassID;
    private int score;
    private String feedback;
    private LocalDate ratingDate;

    
    public InstructorRating(String RatingID, String InstructorID, String StudentID,
                            String ClassID, int score, String feedback, LocalDate ratingDate) {

        Validator.checkID(RatingID, "Rating ID", "T");
        Validator.checkID(InstructorID, "Instructor ID", "I");
        Validator.checkID(StudentID, "Student ID", "S");
        Validator.checkID(ClassID, "Class ID", "C");
        Validator.checkLocalDate(ratingDate, "Rating Date");
        Validator.checkRange(score, "Score", 1, 5);
        Validator.checkFreeText(feedback, "Feedback");

        this.RatingID = RatingID;
        this.InstructorID = InstructorID;
        this.StudentID = StudentID;
        this.ClassID = ClassID;
        this.score = score;
        this.feedback = Validator.checkFreeText(feedback, "Feedback");
        this.ratingDate = ratingDate;


    }

    public String getRatingID() {
        return RatingID;
    }
 
    public String getInstructorID() {
        return InstructorID;
    }

    public String getStudentID() {
        return StudentID;
    }

    public String getClassID() {
        return ClassID;
    }

    public int getScore() {
        return score;
    }

    public String getFeedback() {
        return feedback;
    }

    public LocalDate getRatingDate() {
        return ratingDate;
    }


}
