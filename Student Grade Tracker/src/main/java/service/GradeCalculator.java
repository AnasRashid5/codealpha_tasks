package main.java.service;

import main.java.model.Student;
import java.util.ArrayList;

public class GradeCalculator {

    public float calculateAverage(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return 0;
        }

        float sum = 0;
        for (Student s : students) {
            sum += s.getGrade();
        }
        return sum / students.size();
    }

    public Student getHighestStudent(ArrayList<Student> students) {
        if (students == null || students.isEmpty()) {
            return null;
        }

        Student highest = students.get(0);
        for (Student s : students) {
            if (s.getGrade() > highest.getGrade()) {
                highest = s;
            }
        }
        return highest;
    }

    public Student getLowestStudent(ArrayList<Student> students) {
        if (students == null || students.isEmpty())
            return null;

        Student lowest = students.get(0);
        for (Student s : students) {
            if (s.getGrade() < lowest.getGrade()) {
                lowest = s;
            }
        }
        return lowest;
    }
}
