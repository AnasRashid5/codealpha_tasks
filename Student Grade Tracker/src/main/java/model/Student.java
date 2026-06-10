package main.java.model;

public class Student {

    private String studentId;
    private String name;
    private int grade;

    public Student() {
    }

    public Student(String name, int grade) {
        setName(name);
        setGrade(grade);
    }

    /** Full constructor used by the web UI (Student ID + name + grade). */
    public Student(String studentId, String name, int grade) {
        setStudentId(studentId);
        setName(name);
        setGrade(grade);
    }

    // Copy constructor
    public Student(Student other) {
        if (other != null) {
            this.studentId = other.studentId;
            this.name = other.name;
            this.grade = other.grade;
        }
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        if (studentId == null || studentId.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be null or empty.");
        }
        this.studentId = studentId.trim();
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public double getGrade() {
        return grade;
    }

    public void setGrade(int grade) {
        if (grade < 0 || grade > 100) {
            throw new IllegalArgumentException("Grade must be between 0 and 100.");
        }
        this.grade = grade;
    }

    @Override
    public String toString() {
        return "ID: " + studentId + ", Name: " + name + ", Grade: " + grade;
    }
}
