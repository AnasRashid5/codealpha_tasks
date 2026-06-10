package main.java.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

import main.java.model.Student;
import main.java.model.StudentList;
import main.java.service.GradeCalculator;

/**
 * MVC Controller — owns UI/business orchestration.
 *
 * Model:  Student, StudentList
 * Service: GradeCalculator (statistics — do not duplicate its math here)
 * View:   HTML/JS in /web (updated via HTTP JSON responses)
 *
 * The browser never calls Java directly; WebServer routes HTTP requests here.
 */
public class GradeTrackerController {

    public static final int PASSING_GRADE = 60;

    private final StudentList studentList;
    private final GradeCalculator gradeCalculator;

    public GradeTrackerController() {
        this.studentList = new StudentList();
        this.gradeCalculator = new GradeCalculator();
        seedSampleData();
    }

    /** Optional demo data so the dashboard is not empty on first load. */
    private void seedSampleData() {
        try {
            studentList.addStudent(new Student("S001", "Yahya", 74));
            studentList.addStudent(new Student("S002", "Moiz", 80));
            studentList.addStudent(new Student("S003", "Muneeb", 55));
            studentList.addStudent(new Student("S004", "Munni", 88));
        } catch (IllegalArgumentException ignored) {
            // Seed data is static; ignore if validation ever fails.
        }
    }

    public ArrayList<Student> getAllStudents() {
        return studentList.getStudents();
    }

    public Student addStudent(String studentId, String name, int grade) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID is required.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required.");
        }
        if (studentList.findIndexByStudentId(studentId) != -1) {
            throw new IllegalArgumentException("Student ID already exists.");
        }

        Student student = new Student(studentId.trim(), name.trim(), grade);
        studentList.addStudent(student);
        return student;
    }

    public Student updateStudent(String studentId, String name, int grade) {
        boolean updated = studentList.updateStudentById(studentId, name.trim(), grade);
        if (!updated) {
            throw new IllegalArgumentException("Student not found.");
        }
        int idx = studentList.findIndexByStudentId(studentId);
        return studentList.getStudents().get(idx);
    }

    public void deleteStudent(String studentId) {
        boolean removed = studentList.removeStudentById(studentId);
        if (!removed) {
            throw new IllegalArgumentException("Student not found.");
        }
    }

    public String getPassStatus(double grade) {
        return grade >= PASSING_GRADE ? "Pass" : "Fail";
    }

    public int countPassing() {
        int count = 0;
        for (Student s : getAllStudents()) {
            if (s.getGrade() >= PASSING_GRADE) {
                count++;
            }
        }
        return count;
    }

    public int countFailing() {
        return getAllStudents().size() - countPassing();
    }

    /**
     * Dashboard stat cards — uses GradeCalculator for average/high/low.
     */
    public Map<String, Object> getDashboardStats() {
        ArrayList<Student> data = getAllStudents();
        Map<String, Object> stats = new LinkedHashMap<>();

        stats.put("totalStudents", data.size());
        stats.put("averageGrade", round(gradeCalculator.calculateAverage(data)));

        Student highest = gradeCalculator.getHighestStudent(data);
        Student lowest = gradeCalculator.getLowestStudent(data);

        stats.put("highestGrade", highest == null ? 0 : highest.getGrade());
        stats.put("lowestGrade", lowest == null ? 0 : lowest.getGrade());

        return stats;
    }

    /**
     * Report panel — reuses GradeCalculator + pass/fail counts from controller.
     */
    public Map<String, Object> getReport() {
        ArrayList<Student> data = getAllStudents();
        Map<String, Object> report = new LinkedHashMap<>();

        float avg = gradeCalculator.calculateAverage(data);
        Student highest = gradeCalculator.getHighestStudent(data);
        Student lowest = gradeCalculator.getLowestStudent(data);

        report.put("averageGrade", round(avg));
        report.put("highestGrade", highest == null ? 0 : highest.getGrade());
        report.put("lowestGrade", lowest == null ? 0 : lowest.getGrade());
        report.put("passingCount", countPassing());
        report.put("failingCount", countFailing());
        report.put("totalStudents", data.size());

        return report;
    }

    private double round(float value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
