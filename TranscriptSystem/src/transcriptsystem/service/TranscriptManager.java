package transcriptsystem.service;

import transcriptsystem.exceptions.*;
import transcriptsystem.model.*;

import java.io.*;
import java.util.*;

/**
 * Business/service layer for the Academic Transcript Generation System.
 * Demonstrates the COLLECTIONS FRAMEWORK (LinkedHashMap for indexed,
 * order-preserving storage of both students and the course catalog) and
 * centralises all checked-exception-throwing business rules so the GUI
 * layer stays thin.
 */
public class TranscriptManager {

    private final Map<String, Student> students = new LinkedHashMap<>();
    private final Map<String, Course> courses = new LinkedHashMap<>();
    private static final String DATA_FILE = "transcript_data.dat";

    // ---------------- Student management ----------------

    public void registerStudent(Student student) throws DuplicateRecordException {
        if (students.containsKey(student.getId())) {
            throw new DuplicateRecordException("A student with ID '" + student.getId() + "' already exists.");
        }
        students.put(student.getId(), student);
    }

    public Student getStudent(String id) throws RecordNotFoundException {
        Student s = students.get(id);
        if (s == null) {
            throw new RecordNotFoundException("No student found with ID '" + id + "'.");
        }
        return s;
    }

    public void deleteStudent(String id) throws RecordNotFoundException {
        if (students.remove(id) == null) {
            throw new RecordNotFoundException("Cannot delete: no student found with ID '" + id + "'.");
        }
    }

    public List<Student> getAllStudents() {
        return new ArrayList<>(students.values());
    }

    public List<Student> search(String keyword) {
        List<Student> results = new ArrayList<>();
        String k = keyword.toLowerCase().trim();
        for (Student s : students.values()) {
            if (s.getId().toLowerCase().contains(k)
                    || s.getFullName().toLowerCase().contains(k)
                    || s.getProgramme().toLowerCase().contains(k)) {
                results.add(s);
            }
        }
        return results;
    }

    // ---------------- Course catalog management ----------------

    public void registerCourse(Course course) throws DuplicateRecordException {
        if (courses.containsKey(course.getCode())) {
            throw new DuplicateRecordException("Course code '" + course.getCode() + "' already exists.");
        }
        courses.put(course.getCode(), course);
    }

    public Course getCourse(String code) throws RecordNotFoundException {
        Course c = courses.get(code.trim().toUpperCase());
        if (c == null) {
            throw new RecordNotFoundException("No course found with code '" + code + "'.");
        }
        return c;
    }

    public List<Course> getAllCourses() {
        return new ArrayList<>(courses.values());
    }

    // ---------------- Grade recording ----------------

    public void recordGrade(String studentId, String courseCode, Semester semester, Grade grade)
            throws RecordNotFoundException {
        Student student = getStudent(studentId);
        Course course = getCourse(courseCode);
        student.addGradeRecord(new GradeRecord(course, semester, grade));
    }

    // ---------------- Transcript generation ----------------

    public String generateTranscript(String studentId) throws RecordNotFoundException, InsufficientDataException {
        Student student = getStudent(studentId);
        if (student.getGradeHistory().isEmpty()) {
            throw new InsufficientDataException(
                    "Cannot generate transcript: " + student.getFullName() + " has no recorded grades yet.");
        }
        return student.generateReport(); // polymorphic call via Reportable
    }

    // ---------------- Aggregate statistics ----------------

    public int getTotalStudents() {
        return students.size();
    }

    public int getTotalCourses() {
        return courses.size();
    }

    public double getOverallAverageCgpa() {
        List<Student> withData = studentsWithData();
        if (withData.isEmpty()) return 0.0;
        double sum = 0;
        for (Student s : withData) sum += s.getCgpa();
        return sum / withData.size();
    }

    private List<Student> studentsWithData() {
        List<Student> result = new ArrayList<>();
        for (Student s : students.values()) {
            if (!s.getGradeHistory().isEmpty()) result.add(s);
        }
        return result;
    }

    public Map<String, Integer> getClassificationDistribution() {
        Map<String, Integer> distribution = new LinkedHashMap<>();
        for (Student s : studentsWithData()) {
            distribution.merge(s.getClassification(), 1, Integer::sum);
        }
        return distribution;
    }

    public Map<String, Double> getAverageCgpaByProgramme() {
        Map<String, List<Double>> grouped = new LinkedHashMap<>();
        for (Student s : studentsWithData()) {
            grouped.computeIfAbsent(s.getProgramme(), k -> new ArrayList<>()).add(s.getCgpa());
        }
        Map<String, Double> averages = new LinkedHashMap<>();
        for (Map.Entry<String, List<Double>> e : grouped.entrySet()) {
            double avg = e.getValue().stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            averages.put(e.getKey(), avg);
        }
        return averages;
    }

    // ---------------- Persistence ----------------

    @SuppressWarnings("unchecked")
    public void saveToFile() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(DATA_FILE))) {
            out.writeObject(new ArrayList<>(students.values()));
            out.writeObject(new ArrayList<>(courses.values()));
        }
    }

    @SuppressWarnings("unchecked")
    public void loadFromFile() throws IOException, ClassNotFoundException {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            List<Student> loadedStudents = (List<Student>) in.readObject();
            List<Course> loadedCourses = (List<Course>) in.readObject();
            students.clear();
            for (Student s : loadedStudents) students.put(s.getId(), s);
            courses.clear();
            for (Course c : loadedCourses) courses.put(c.getCode(), c);
        }
    }
}
