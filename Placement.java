import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Placement {
    private final List<Student> students;

    public Placement() {
        this.students = new ArrayList<>();
    }

    public Placement(List<Student> students) {
        this.students = students == null ? new ArrayList<>() : new ArrayList<>(students);
    }

    public Placement(Student[] students) {
        this.students = students == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(students));
    }

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null.");
        }
        students.add(student);
    }

    public List<Student> getStudents() {
        return Collections.unmodifiableList(students);
    }

    /**
     * Sorts student records in ascending order by roll number.
     */
    public void sortByRollNumber() {
        students.sort(Comparator.comparingInt(s -> s.rollNumber));
    }

    /**
     * Searches for a student by roll number using Linear Search.
     */
    public Student linearSearch(int targetRollNumber) {
        for (Student student : students) {
            if (student.rollNumber == targetRollNumber) {
                return student;
            }
        }
        return null;
    }

    /**
     * Searches for a student by roll number using Binary Search.
     *
     * Requires student records to be sorted in ascending order by roll number
     * (for example, by calling {@link #sortByRollNumber()} first).
     */
    public Student binarySearch(int targetRollNumber) {
        int low = 0;
        int high = students.size() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midRoll = students.get(mid).rollNumber;

            if (midRoll == targetRollNumber) {
                return students.get(mid);
            } else if (midRoll < targetRollNumber) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }

        return null;
    }

    /**
     * Counts eligible students (CGPA >= 7.5) recursively.
     */
    public int countEligible() {
        return countEligible(0);
    }

    /**
     * Recursive helper starting from {@code index}.
     */
    public int countEligible(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Index must be non-negative: " + index);
        }
        if (index >= students.size()) {
            return 0;
        }
        int currentEligible = students.get(index).checkEligibility() ? 1 : 0;
        return currentEligible + countEligible(index + 1);
    }

    /**
     * Calculates the average CGPA of all students recursively.
     *
     * Returns {@code 0.0} if there are no student records.
     */
    public double calculateAverageCGPA() {
        if (students.isEmpty()) {
            return 0.0;
        }
        return sumCgpa(0) / students.size();
    }

    private double sumCgpa(int index) {
        if (index >= students.size()) {
            return 0.0;
        }
        return students.get(index).Cgpa + sumCgpa(index + 1);
    }

    /**
     * Finds the student with the highest CGPA recursively.
     *
     * Returns {@code null} if there are no student records.
     * When multiple students share the highest CGPA, returns the first match.
     */
    public Student findHighestCGPA() {
        return findHighestCGPA(0);
    }

    /**
     * Recursive helper starting from {@code index}.
     */
    public Student findHighestCGPA(int index) {
        if (index < 0) {
            throw new IllegalArgumentException("Index must be non-negative: " + index);
        }
        if (students.isEmpty() || index >= students.size()) {
            return null;
        }
        if (index == students.size() - 1) {
            return students.get(index);
        }

        Student current = students.get(index);
        Student bestInRest = findHighestCGPA(index + 1);
        return current.Cgpa >= bestInRest.Cgpa ? current : bestInRest;
    }
}
