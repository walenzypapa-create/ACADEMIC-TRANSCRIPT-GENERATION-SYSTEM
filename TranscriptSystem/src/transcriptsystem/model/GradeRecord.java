package transcriptsystem.model;

import java.io.Serializable;

/**
 * An immutable record tying a completed Course to the Semester it was
 * taken in and the Grade earned. Immutability here protects the
 * integrity of a student's academic history once recorded.
 */
public class GradeRecord implements Serializable {

    private final Course course;
    private final Semester semester;
    private final Grade grade;

    public GradeRecord(Course course, Semester semester, Grade grade) {
        this.course = course;
        this.semester = semester;
        this.grade = grade;
    }

    public Course getCourse() {
        return course;
    }

    public Semester getSemester() {
        return semester;
    }

    public Grade getGrade() {
        return grade;
    }

    public double getQualityPoints() {
        return grade.getPoints() * course.getCreditHours();
    }

    @Override
    public String toString() {
        return semester + " | " + course.getCode() + " - " + course.getTitle()
                + " (" + course.getCreditHours() + " cr) : " + grade.getLabel();
    }
}
