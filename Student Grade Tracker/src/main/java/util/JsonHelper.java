package main.java.util;

import java.util.ArrayList;
import java.util.Map;

import main.java.model.Student;

/**
 * Lightweight JSON helpers (no external libraries) for the HTTP API.
 */
public final class JsonHelper {

    private JsonHelper() {
    }

    public static String escape(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }

    public static String studentToJson(Student s, String status) {
        return "{"
                + "\"studentId\":\"" + escape(s.getStudentId()) + "\","
                + "\"name\":\"" + escape(s.getName()) + "\","
                + "\"grade\":" + (int) s.getGrade() + ","
                + "\"status\":\"" + escape(status) + "\""
                + "}";
    }

    public static String studentsToJson(ArrayList<Student> students, int passingGrade) {
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            String status = s.getGrade() >= passingGrade ? "Pass" : "Fail";
            if (i > 0) {
                json.append(",");
            }
            json.append(studentToJson(s, status));
        }
        json.append("]");
        return json.toString();
    }

    public static String mapToJson(Map<String, Object> map) {
        StringBuilder json = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (i++ > 0) {
                json.append(",");
            }
            json.append("\"").append(escape(entry.getKey())).append("\":");
            Object value = entry.getValue();
            if (value instanceof String) {
                json.append("\"").append(escape((String) value)).append("\"");
            } else {
                json.append(value);
            }
        }
        json.append("}");
        return json.toString();
    }

    /** Parse simple JSON bodies: {"studentId":"...","name":"...","grade":85} */
    public static String extractString(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex == -1) {
            return null;
        }
        int colon = json.indexOf(':', keyIndex);
        int firstQuote = json.indexOf('"', colon + 1);
        int secondQuote = json.indexOf('"', firstQuote + 1);
        if (firstQuote == -1 || secondQuote == -1) {
            return null;
        }
        return json.substring(firstQuote + 1, secondQuote);
    }

    public static int extractInt(String json, String key) {
        String pattern = "\"" + key + "\"";
        int keyIndex = json.indexOf(pattern);
        if (keyIndex == -1) {
            return -1;
        }
        int colon = json.indexOf(':', keyIndex);
        int end = colon + 1;
        while (end < json.length() && (json.charAt(end) == ' ' || json.charAt(end) == '\t')) {
            end++;
        }
        StringBuilder number = new StringBuilder();
        while (end < json.length() && (Character.isDigit(json.charAt(end)) || json.charAt(end) == '-')) {
            number.append(json.charAt(end));
            end++;
        }
        if (number.length() == 0) {
            return -1;
        }
        return Integer.parseInt(number.toString());
    }
}
