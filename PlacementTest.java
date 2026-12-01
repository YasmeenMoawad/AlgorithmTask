import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;
import java.util.stream.Collectors;

public class PlacementTest {
    private static int passed = 0;
    private static int failed = 0;

    private static void test(String name, Runnable body) {
        try {
            body.run();
            passed++;
            System.out.println("PASS: " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL: " + name);
            t.printStackTrace(System.out);
        }
    }

    private static <T> void expectEqual(T actual, T expected, String message) {
        if (!Objects.equals(actual, expected)) {
            throw new AssertionError(
                    (message != null ? message + ": " : "")
                            + "expected <" + expected + "> but got <" + actual + ">"
            );
        }
    }

    private static <T> void expectEqual(T actual, T expected) {
        expectEqual(actual, expected, null);
    }

    private static void expectClose(double actual, double expected) {
        double tolerance = 1e-9;
        if (Math.abs(actual - expected) > tolerance) {
            throw new AssertionError(
                    "expected <" + expected + "> (+/- " + tolerance + ") but got <" + actual + ">"
            );
        }
    }

    private static void expectThrows(Class<? extends Throwable> expectedType, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (expectedType.isInstance(t)) {
                return;
            }
            throw new AssertionError(
                    "expected " + expectedType.getSimpleName() + " but got " + t.getClass().getSimpleName(),
                    t
            );
        }
        throw new AssertionError("expected " + expectedType.getSimpleName() + " to be thrown, but nothing was thrown");
    }

    private static List<Student> buildSampleStudents() {
        return Arrays.asList(
                new Student(105, "Aarav Sharma", 8.4, 88.0),
                new Student(102, "Diya Patel", 7.2, 76.0),
                new Student(108, "Kabir Verma", 9.1, 94.0),
                new Student(101, "Meera Nair", 7.5, 81.0),
                new Student(104, "Rohan Gupta", 6.8, 70.0),
                new Student(103, "Ananya Iyer", 8.6, 90.0)
        );
    }

    public static void main(String[] args) {
        test("Student.checkEligibility enforces CGPA >= 7.5 boundary", () -> {
            expectEqual(new Student(1, "A", 7.49, 80).checkEligibility(), false);
            expectEqual(new Student(2, "B", 7.5, 80).checkEligibility(), true);
            expectEqual(new Student(3, "C", 7.51, 80).checkEligibility(), true);
            expectEqual(new Student(4, "D", 0.0, 50).checkEligibility(), false);
            expectEqual(new Student(5, "E", 10.0, 100).checkEligibility(), true);
        });

        test("Student.inputData parses valid input and retries invalid input", () -> {
            String rawInput = String.join(
                    "\n",
                    "abc",
                    "-5",
                    "107",
                    "   ",
                    "Neha Joshi",
                    "12.5",
                    "8.75",
                    "-1",
                    "92.5"
            ) + "\n";

            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
            Student student = new Student();
            student.inputData(new Scanner(rawInput), out);

            expectEqual(student.getRollNumber(), 107);
            expectEqual(student.getStudentName(), "Neha Joshi");
            expectClose(student.getCgpa(), 8.75);
            expectClose(student.getAptitudeScore(), 92.5);
            expectEqual(student.checkEligibility(), true);
        });

        test("Student.inputData throws IllegalStateException on unexpected EOF", () -> {
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            PrintStream out = new PrintStream(buffer, true, StandardCharsets.UTF_8);
            Student student = new Student();
            expectThrows(IllegalStateException.class, () -> student.inputData(new Scanner(""), out));
        });

        test("Student.displayData formats student fields and eligibility status", () -> {
            ByteArrayOutputStream eligibleBuf = new ByteArrayOutputStream();
            new Student(101, "Meera Nair", 7.5, 81.0)
                    .displayData(new PrintStream(eligibleBuf, true, StandardCharsets.UTF_8));
            expectEqual(
                    eligibleBuf.toString(StandardCharsets.UTF_8).trim(),
                    "Roll No: 101 | Name: Meera Nair | CGPA: 7.50 | Aptitude: 81.0 | Status: Eligible"
            );

            ByteArrayOutputStream ineligibleBuf = new ByteArrayOutputStream();
            new Student(104, "Rohan Gupta", 6.8, 70.0)
                    .displayData(new PrintStream(ineligibleBuf, true, StandardCharsets.UTF_8));
            expectEqual(
                    ineligibleBuf.toString(StandardCharsets.UTF_8).trim(),
                    "Roll No: 104 | Name: Rohan Gupta | CGPA: 6.80 | Aptitude: 70.0 | Status: Not Eligible"
            );
        });

        test("Placement.linearSearch finds students in unsorted list and handles misses", () -> {
            Placement placement = new Placement(buildSampleStudents());

            expectEqual(placement.linearSearch(105).getStudentName(), "Aarav Sharma");
            expectEqual(placement.linearSearch(104).getStudentName(), "Rohan Gupta");
            expectEqual(placement.linearSearch(103).getStudentName(), "Ananya Iyer");
            expectEqual(placement.linearSearch(999), null);
            expectEqual(new Placement().linearSearch(101), null);
        });

        test("Placement.sortByRollNumber and binarySearch locate sorted students", () -> {
            Placement placement = new Placement(buildSampleStudents());
            placement.sortByRollNumber();

            String sortedRolls = placement.getStudents().stream()
                    .map(s -> String.valueOf(s.getRollNumber()))
                    .collect(Collectors.joining(","));
            expectEqual(sortedRolls, "101,102,103,104,105,108");

            expectEqual(placement.binarySearch(101).getStudentName(), "Meera Nair");
            expectEqual(placement.binarySearch(104).getStudentName(), "Rohan Gupta");
            expectEqual(placement.binarySearch(108).getStudentName(), "Kabir Verma");
            expectEqual(placement.binarySearch(100), null);
            expectEqual(placement.binarySearch(106), null);
            expectEqual(placement.binarySearch(200), null);
            expectEqual(new Placement().binarySearch(101), null);

            Placement single = new Placement(Collections.singletonList(new Student(42, "Solo", 8.0, 80.0)));
            expectEqual(single.binarySearch(42).getStudentName(), "Solo");
            expectEqual(single.binarySearch(41), null);
        });

        test("Placement.countEligible recursively counts students with CGPA >= 7.5", () -> {
            Placement placement = new Placement(buildSampleStudents());
            expectEqual(placement.countEligible(), 4);

            expectEqual(new Placement().countEligible(), 0);
            expectEqual(
                    new Placement(Arrays.asList(
                            new Student(1, "Low1", 6.0, 70),
                            new Student(2, "Low2", 7.49, 75)
                    )).countEligible(),
                    0
            );
            expectEqual(
                    new Placement(Arrays.asList(
                            new Student(1, "Boundary", 7.5, 70),
                            new Student(2, "High", 9.8, 95)
                    )).countEligible(),
                    2
            );
        });

        test("Placement.calculateAverageCGPA computes average recursively", () -> {
            Placement placement = new Placement(buildSampleStudents());
            // (8.4 + 7.2 + 9.1 + 7.5 + 6.8 + 8.6) / 6 = 47.6 / 6
            expectClose(placement.calculateAverageCGPA(), 47.6 / 6.0);

            expectClose(new Placement().calculateAverageCGPA(), 0.0);
            expectClose(
                    new Placement(Collections.singletonList(new Student(1, "One", 8.25, 80))).calculateAverageCGPA(),
                    8.25
            );
        });

        test("Placement.findHighestCGPA identifies highest CGPA student recursively", () -> {
            Placement placement = new Placement(buildSampleStudents());
            Student top = placement.findHighestCGPA();
            expectEqual(top.getRollNumber(), 108);
            expectEqual(top.getStudentName(), "Kabir Verma");
            expectClose(top.getCgpa(), 9.1);

            Student firstTop = new Placement(Arrays.asList(
                    new Student(1, "First", 9.9, 90),
                    new Student(2, "Second", 8.1, 80)
            )).findHighestCGPA();
            expectEqual(firstTop.getStudentName(), "First");

            Student lastTop = new Placement(Arrays.asList(
                    new Student(1, "First", 7.0, 70),
                    new Student(2, "Last", 9.5, 95)
            )).findHighestCGPA();
            expectEqual(lastTop.getStudentName(), "Last");

            Student tieTop = new Placement(Arrays.asList(
                    new Student(1, "TieA", 9.0, 80),
                    new Student(2, "TieB", 9.0, 85)
            )).findHighestCGPA();
            expectEqual(tieTop.getStudentName(), "TieA");

            Student singleTop = new Placement(Collections.singletonList(new Student(7, "Only", 7.8, 82)))
                    .findHighestCGPA();
            expectEqual(singleTop.getStudentName(), "Only");
            expectEqual(new Placement().findHighestCGPA(), null);
        });

        System.out.printf("%nSummary: %d passed, %d failed.%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }
}
