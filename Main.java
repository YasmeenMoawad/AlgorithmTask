import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        boolean interactive = false;
        for (String arg : args) {
            if ("--interactive".equals(arg) || "-i".equals(arg)) {
                interactive = true;
                break;
            }
        }

        System.out.println("=== Challenge 3: College Placement Eligibility Tracker ===\n");

        Scanner scanner = interactive ? new Scanner(System.in) : null;
        List<Student> students = interactive ? readStudentsInteractively(scanner) : sampleStudents();
        Placement placement = new Placement(students);

        // Task 1: Display all created Student objects
        System.out.printf("--- Task 1: Student Records (%d students) ---%n", placement.getStudents().size());
        for (Student student : placement.getStudents()) {
            student.displayData();
        }
        System.out.println();

        // Task 2: Search a student using Linear Search (unsorted records)
        System.out.println("--- Task 2: Linear Search (Unsorted Records) ---");
        int linearTarget = interactive
                ? promptRollNumber(scanner, "Enter roll number to search via Linear Search: ")
                : 104;
        printSearchResult("Linear Search", linearTarget, placement.linearSearch(linearTarget));
        if (!interactive) {
            printSearchResult("Linear Search", 999, placement.linearSearch(999));
        }
        System.out.println();

        // Task 3: Sort students by roll number and perform Binary Search
        System.out.println("--- Task 3: Sort by Roll Number & Binary Search ---");
        placement.sortByRollNumber();
        System.out.println("Students sorted by roll number:");
        for (Student student : placement.getStudents()) {
            student.displayData();
        }
        int binaryTarget = interactive
                ? promptRollNumber(scanner, "\nEnter roll number to search via Binary Search: ")
                : 105;
        printSearchResult("Binary Search", binaryTarget, placement.binarySearch(binaryTarget));
        if (!interactive) {
            printSearchResult("Binary Search", 200, placement.binarySearch(200));
        }
        System.out.println();

        // Task 4: Count eligible students (CGPA >= 7.5) recursively
        System.out.println("--- Task 4: Eligible Student Count (Recursive, CGPA >= 7.5) ---");
        int eligibleCount = placement.countEligible();
        System.out.printf("Total Eligible Students: %d / %d%n%n", eligibleCount, placement.getStudents().size());

        // Task 5: Calculate average CGPA recursively
        System.out.println("--- Task 5: Average CGPA (Recursive) ---");
        double averageCgpa = placement.calculateAverageCGPA();
        System.out.printf(Locale.US, "Average CGPA: %.2f%n%n", averageCgpa);

        // Task 6: Identify the student with the highest CGPA recursively
        System.out.println("--- Task 6: Highest CGPA Student (Recursive) ---");
        Student topStudent = placement.findHighestCGPA();
        if (topStudent != null) {
            topStudent.displayData();
        } else {
            System.out.println("No student records available.");
        }
    }

    private static List<Student> sampleStudents() {
        return Arrays.asList(
                new Student(105, "Aarav Sharma", 8.4, 88.0),
                new Student(102, "Diya Patel", 7.2, 76.0),
                new Student(108, "Kabir Verma", 9.1, 94.0),
                new Student(101, "Meera Nair", 7.5, 81.0),
                new Student(104, "Rohan Gupta", 6.8, 70.0),
                new Student(103, "Ananya Iyer", 8.6, 90.0)
        );
    }

    private static List<Student> readStudentsInteractively(Scanner scanner) {
        int count = 5;
        while (true) {
            System.out.print("Enter number of students (minimum 5, press Enter for 5): ");
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Unexpected end of input while reading student count.");
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                count = 5;
                break;
            }
            try {
                int parsed = Integer.parseInt(line);
                if (parsed >= 5) {
                    count = parsed;
                    break;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            System.out.println("Please enter an integer of at least 5.");
        }

        List<Student> students = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            System.out.printf("%nStudent %d of %d:%n", i + 1, count);
            Student student = new Student();
            student.inputData(scanner);
            students.add(student);
        }
        System.out.println();
        return students;
    }

    private static int promptRollNumber(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Unexpected end of input while reading roll number.");
            }
            String line = scanner.nextLine().trim();
            try {
                int parsed = Integer.parseInt(line);
                if (parsed >= 1) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            System.out.println("Please enter a valid positive integer roll number.");
        }
    }

    private static void printSearchResult(String method, int rollNumber, Student result) {
        if (result != null) {
            System.out.printf("%s for Roll No %d -> Found: ", method, rollNumber);
            result.displayData();
        } else {
            System.out.printf("%s for Roll No %d -> Student not found.%n", method, rollNumber);
        }
    }
}
