import java.io.PrintStream;
import java.util.Locale;
import java.util.Scanner;

public class Student {
    public static final double ELIGIBILITY_CGPA_THRESHOLD = 7.5;

    int rollNumber;
    String studentName;
    double Cgpa;
    double aptitudeScore;

    public Student() {
        this(0, "", 0.0, 0.0);
    }

    public Student(int rollNumber, String studentName, double Cgpa, double aptitudeScore) {
        this.rollNumber = rollNumber;
        this.studentName = studentName;
        this.Cgpa = Cgpa;
        this.aptitudeScore = aptitudeScore;
    }

    public int getRollNumber() {
        return rollNumber;
    }

    public String getStudentName() {
        return studentName;
    }

    public double getCgpa() {
        return Cgpa;
    }

    public double getAptitudeScore() {
        return aptitudeScore;
    }

    /**
     * Reads student details from standard input.
     */
    public void inputData() {
        inputData(new Scanner(System.in), System.out);
    }

    /**
     * Reads student details using a shared Scanner.
     */
    public void inputData(Scanner scanner) {
        inputData(scanner, System.out);
    }

    /**
     * Reads and validates student details using injectable Scanner and PrintStream.
     */
    public void inputData(Scanner scanner, PrintStream out) {
        this.rollNumber = readInt(scanner, out, "Enter Roll Number: ", 1);
        this.studentName = readNonEmptyString(scanner, out, "Enter Student Name: ");
        this.Cgpa = readDouble(scanner, out, "Enter CGPA (0.0 - 10.0): ", 0.0, 10.0);
        this.aptitudeScore = readDouble(scanner, out, "Enter Aptitude Score (0.0 - 100.0): ", 0.0, 100.0);
    }

    /**
     * Displays formatted student details and placement eligibility status.
     */
    public void displayData() {
        displayData(System.out);
    }

    /**
     * Displays formatted student details and eligibility status to the given stream.
     */
    public void displayData(PrintStream out) {
        String status = checkEligibility() ? "Eligible" : "Not Eligible";
        out.printf(
                Locale.US,
                "Roll No: %d | Name: %s | CGPA: %.2f | Aptitude: %.1f | Status: %s%n",
                rollNumber,
                studentName,
                Cgpa,
                aptitudeScore,
                status
        );
    }

    /**
     * Returns true if the student meets the placement CGPA criterion (>= 7.5).
     */
    public boolean checkEligibility() {
        return Cgpa >= ELIGIBILITY_CGPA_THRESHOLD;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "Student(rollNumber=%d, studentName=%s, Cgpa=%.2f, aptitudeScore=%.1f)",
                rollNumber,
                studentName,
                Cgpa,
                aptitudeScore
        );
    }

    private static int readInt(Scanner scanner, PrintStream out, String prompt, int min) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Unexpected end of input while reading integer.");
            }
            String line = scanner.nextLine().trim();
            try {
                int parsed = Integer.parseInt(line);
                if (parsed >= min) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            out.printf("Invalid input. Please enter an integer >= %d.%n", min);
        }
    }

    private static double readDouble(Scanner scanner, PrintStream out, String prompt, double min, double max) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Unexpected end of input while reading decimal value.");
            }
            String line = scanner.nextLine().trim();
            try {
                double parsed = Double.parseDouble(line);
                if (!Double.isNaN(parsed) && parsed >= min && parsed <= max) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // Re-prompt below.
            }
            out.printf(Locale.US, "Invalid input. Please enter a number between %.1f and %.1f.%n", min, max);
        }
    }

    private static String readNonEmptyString(Scanner scanner, PrintStream out, String prompt) {
        while (true) {
            out.print(prompt);
            if (!scanner.hasNextLine()) {
                throw new IllegalStateException("Unexpected end of input while reading text.");
            }
            String trimmed = scanner.nextLine().trim();
            if (!trimmed.isEmpty()) {
                return trimmed;
            }
            out.println("Invalid input. Value cannot be empty.");
        }
    }
}
