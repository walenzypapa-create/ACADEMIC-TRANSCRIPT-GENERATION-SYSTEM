package transcriptsystem.model;

import transcriptsystem.exceptions.InvalidInputException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Concrete class representing a student's academic file.
 * Demonstrates INHERITANCE (extends Person), POLYMORPHISM (overrides
 * getRole(), toString(), and implements Reportable.generateReport() with
 * transcript-specific formatting), and ENCAPSULATION (the grade history
 * is private and only ever exposed as a defensive copy).
 */
public class Student extends Person implements Reportable {

    private String programme;
    private final List<GradeRecord> gradeHistory = new ArrayList<>(); // Collections usage

    public Student(String id, String firstName, String lastName, String email, String programme)
            throws InvalidInputException {
        super(id, firstName, lastName, email);
        setProgramme(programme);
    }

    public String getProgramme() {
        return programme;
    }

    public void setProgramme(String programme) throws InvalidInputException {
        if (programme == null || programme.trim().isEmpty()) {
            throw new InvalidInputException("Programme cannot be empty.");
        }
        this.programme = programme.trim();
    }

    public void addGradeRecord(GradeRecord record) {
        gradeHistory.add(record);
    }

    public List<GradeRecord> getGradeHistory() {
        return new ArrayList<>(gradeHistory); // defensive copy preserves encapsulation
    }

    /** Groups grade records by semester, preserving the order semesters were first seen. */
    public Map<Semester, List<GradeRecord>> getRecordsBySemester() {
        Map<Semester, List<GradeRecord>> map = new LinkedHashMap<>();
        for (GradeRecord r : gradeHistory) {
            map.computeIfAbsent(r.getSemester(), k -> new ArrayList<>()).add(r);
        }
        return map;
    }

    /** Grade Point Average for a single semester. */
    public double getGpaForSemester(Semester semester) {
        double qualityPoints = 0;
        int creditHours = 0;
        for (GradeRecord r : gradeHistory) {
            if (r.getSemester() == semester) {
                qualityPoints += r.getQualityPoints();
                creditHours += r.getCourse().getCreditHours();
            }
        }
        return creditHours == 0 ? 0.0 : qualityPoints / creditHours;
    }

    /** Cumulative Grade Point Average across all recorded semesters. */
    public double getCgpa() {
        double qualityPoints = 0;
        int creditHours = 0;
        for (GradeRecord r : gradeHistory) {
            qualityPoints += r.getQualityPoints();
            creditHours += r.getCourse().getCreditHours();
        }
        return creditHours == 0 ? 0.0 : qualityPoints / creditHours;
    }

    public int getTotalCreditHours() {
        int total = 0;
        for (GradeRecord r : gradeHistory) total += r.getCourse().getCreditHours();
        return total;
    }

    public String getClassification() {
        double cgpa = getCgpa();
        if (gradeHistory.isEmpty()) return "No Data";
        if (cgpa >= 3.6) return "First Class";
        if (cgpa >= 3.0) return "Second Class Upper";
        if (cgpa >= 2.5) return "Second Class Lower";
        if (cgpa >= 2.0) return "Third Class";
        return "Pass / Probation";
    }

    /** POLYMORPHISM: overrides the abstract method from Person. */
    @Override
    public String getRole() {
        return "Student";
    }

    /** POLYMORPHISM: implements the Reportable contract with transcript-specific formatting. */
    @Override
    public String generateReport() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("            OFFICIAL ACADEMIC TRANSCRIPT           \n");
        sb.append("==================================================\n");
        sb.append("Student ID   : ").append(getId()).append("\n");
        sb.append("Name         : ").append(getFullName()).append("\n");
        sb.append("Programme    : ").append(programme).append("\n");
        sb.append("--------------------------------------------------\n");

        Map<Semester, List<GradeRecord>> bySemester = getRecordsBySemester();
        for (Map.Entry<Semester, List<GradeRecord>> entry : bySemester.entrySet()) {
            sb.append(entry.getKey()).append("\n");
            for (GradeRecord r : entry.getValue()) {
                sb.append(String.format("   %-10s %-30s %d cr   %s%n",
                        r.getCourse().getCode(), r.getCourse().getTitle(),
                        r.getCourse().getCreditHours(), r.getGrade().getLabel()));
            }
            sb.append(String.format("   Semester GPA: %.2f%n", getGpaForSemester(entry.getKey())));
            sb.append("--------------------------------------------------\n");
        }

        sb.append(String.format("Total Credit Hours : %d%n", getTotalCreditHours()));
        sb.append(String.format("Cumulative GPA (CGPA): %.2f%n", getCgpa()));
        sb.append("Classification       : ").append(getClassification()).append("\n");
        sb.append("==================================================\n");
        return sb.toString();
    }

    /** POLYMORPHISM: overrides Object.toString() inherited via Person. */
    @Override
    public String toString() {
        return super.toString() + " | " + programme + " | CGPA: " + String.format("%.2f", getCgpa());
    }
}
