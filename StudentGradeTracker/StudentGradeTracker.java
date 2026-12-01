import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Scanner;

public class StudentGradeTracker {

    static Scanner sc = new Scanner(System.in);

    static ArrayList<Student> students = new ArrayList<>();

    static final Path DATA_FILE = Path.of("students.txt");

    // Student class
    static class Student {
        String name;
        int marks;

        Student(String name, int marks) {
            this.name = name;
            this.marks = marks;
        }

        String getGrade() {
            if (marks >= 90) return "A";
            else if (marks >= 80) return "B";
            else if (marks >= 70) return "C";
            else if (marks >= 60) return "D";
            else return "F";
        }
    }

    // Read valid integer input
    static int readNumber(String message, int min, int max) {

        while (true) {
            System.out.print(message);

            try {
                int number = Integer.parseInt(sc.nextLine());

                if (number >= min && number <= max) {
                    return number;
                }

                System.out.println("Enter a number between "
                        + min + " and " + max);

            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
            }
        }
    }

    // Add student
    static void addStudent() {

        System.out.println("\n===== ADD STUDENT =====");

        String name;

        while (true) {
            System.out.print("Enter student name: ");
            name = sc.nextLine().trim();

            if (!name.isEmpty() && !name.contains("|")) {
                break;
            }

            System.out.println("Invalid name! Try again.");
        }

        int marks = readNumber("Enter marks (0-100): ", 0, 100);

        students.add(new Student(name, marks));

        saveStudents();

        System.out.println("\nStudent added successfully!");
    }

    // View all students
    static void viewStudents() {

        System.out.println("\n===== ALL STUDENTS =====");

        if (students.isEmpty()) {
            System.out.println("No student records found.");
            return;
        }

        System.out.printf("%-20s %-10s %-10s%n",
                "NAME", "MARKS", "GRADE");

        System.out.println("------------------------------------------");

        for (Student s : students) {
            System.out.printf("%-20s %-10d %-10s%n",
                    s.name, s.marks, s.getGrade());
        }
    }

    // Search student
    static void searchStudent() {

        System.out.print("\nEnter student name to search: ");

        String search = sc.nextLine().trim();

        boolean found = false;

        for (Student s : students) {

            if (s.name.toLowerCase().contains(
                    search.toLowerCase())) {

                System.out.println("\nStudent Found!");
                System.out.println("Name: " + s.name);
                System.out.println("Marks: " + s.marks);
                System.out.println("Grade: " + s.getGrade());

                found = true;
            }
        }

        if (!found) {
            System.out.println("Student not found!");
        }
    }

    // Calculate summary
    static void showSummary() {

        System.out.println("\n===== GRADE SUMMARY =====");

        if (students.isEmpty()) {
            System.out.println("No records available.");
            return;
        }

        int total = 0;

        Student highest = students.get(0);
        Student lowest = students.get(0);

        for (Student s : students) {

            total += s.marks;

            if (s.marks > highest.marks) {
                highest = s;
            }

            if (s.marks < lowest.marks) {
                lowest = s;
            }
        }

        double average = (double) total / students.size();

        System.out.println("Total Students: " + students.size());

        System.out.printf("Average Marks: %.2f%n", average);

        System.out.println("Highest Marks: "
                + highest.marks + " (" + highest.name + ")");

        System.out.println("Lowest Marks: "
                + lowest.marks + " (" + lowest.name + ")");
    }

    // Save records to file
    static void saveStudents() {

        ArrayList<String> lines = new ArrayList<>();

        for (Student s : students) {
            lines.add(s.name + "|" + s.marks);
        }

        try {
            Files.write(DATA_FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Error saving student records!");
        }
    }

    // Load records from file
    static void loadStudents() {

        if (!Files.exists(DATA_FILE)) {
            return;
        }

        try {
            for (String line : Files.readAllLines(
                    DATA_FILE, StandardCharsets.UTF_8)) {

                String[] data = line.split("\\|", -1);

                if (data.length == 2) {
                    try {
                        int marks = Integer.parseInt(data[1]);

                        if (!data[0].isEmpty()
                                && marks >= 0 && marks <= 100) {

                            students.add(new Student(data[0], marks));
                        }
                    } catch (NumberFormatException e) {
                        System.out.println("Skipping invalid record.");
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading student records!");
        }
    }

    // Main method
    public static void main(String[] args) {

        loadStudents();

        System.out.println("==================================");
        System.out.println("      STUDENT GRADE TRACKER");
        System.out.println("==================================");

        System.out.println("Loaded students: " + students.size());

        while (true) {

            System.out.println("\n========== MAIN MENU ==========");
            System.out.println("1. Add Student");
            System.out.println("2. View All Students");
            System.out.println("3. Search Student");
            System.out.println("4. Grade Summary");
            System.out.println("5. Exit");
            System.out.println("===============================");

            int choice = readNumber("Enter your choice: ", 1, 5);

            switch (choice) {

                case 1:
                    addStudent();
                    break;

                case 2:
                    viewStudents();
                    break;

                case 3:
                    searchStudent();
                    break;

                case 4:
                    showSummary();
                    break;

                case 5:
                    saveStudents();
                    System.out.println("Thank you for using Student Grade Tracker!");
                    sc.close();
                    return;
            }
        }
    }
}