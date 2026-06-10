package main.java.model;

import java.util.ArrayList;
import java.util.Scanner;

public class StudentList {

    Scanner sc = new Scanner(System.in);

    private ArrayList<Student> students = new ArrayList<>();

    public int studentSearcher(Student s) {

        for (int i = 0; i < students.size(); i++) {
            if (students.get(i).getName().equalsIgnoreCase(s.getName())) {
                return i;
            }
        }
        return -1;
    }

    /**
     * UI integration: find a student index by Student ID (used by the web controller).
     */
    public int findIndexByStudentId(String studentId) {
        if (studentId == null) {
            return -1;
        }
        for (int i = 0; i < students.size(); i++) {
            Student current = students.get(i);
            if (current.getStudentId() != null
                    && current.getStudentId().equalsIgnoreCase(studentId.trim())) {
                return i;
            }
        }
        return -1;
    }

    public void addStudent(Student s) {

        if (studentSearcher(s) == -1) {
            students.add(s);
            return;
        }

        System.out.println("Student with name " + s.getName() + " already exists");
    }

    public void removeStudent(Student s) {

        if (studentSearcher(s) == -1) {

            System.out.println("No such student exists to remove.");
            return;
        }

        students.remove(s);
    }

    /**
     * UI integration: remove by Student ID without changing console removeStudent logic.
     */
    public boolean removeStudentById(String studentId) {
        int idx = findIndexByStudentId(studentId);
        if (idx == -1) {
            return false;
        }
        students.remove(idx);
        return true;
    }

    /**
     * UI integration: update name and grade by Student ID (no Scanner — for HTTP API).
     */
    public boolean updateStudentById(String studentId, String name, int grade) {
        int idx = findIndexByStudentId(studentId);
        if (idx == -1) {
            return false;
        }
        Student target = students.get(idx);
        target.setName(name);
        target.setGrade(grade);
        return true;
    }

    // public boolean searchStudent(Student s) {

    // boolean flag = false;
    // for (Student student : students) {
    // if (student.getName().equals(s.getName())) {
    // flag = true;
    // return flag;
    // }
    // }
    // return false;

    // }

    public void update(Student s) {
        int idx = studentSearcher(s);
        if (idx == -1) {
            System.out.println("Student not found to update.");
            return;
        }

        Student target = students.get(idx);
        System.out.println("What would you like to update? (1: Name, 2: Grade, 3: Both)");

        // 1. Read the number
        int choice = sc.nextInt();

        // 2. THE FIX: Clear the leftover "Enter" key from the buffer!
        sc.nextLine();

        if (choice == 1 || choice == 3) {
            System.out.print("Enter new name: ");
            // Now this will correctly wait for your input
            String newName = sc.nextLine();
            target.setName(newName);
        }

        if (choice == 2 || choice == 3) {
            System.out.print("Enter new grade: ");
            int newGrade = sc.nextInt();
            sc.nextLine(); // Clear buffer again after reading grade
            target.setGrade(newGrade);
        }

        System.out.println("Update successful!");
    }

    public void display() {
        for (Student student : students) {
            System.out.println(student.toString());
        }
    }

    public ArrayList<Student> getStudents() {
        return this.students;
    }

}
