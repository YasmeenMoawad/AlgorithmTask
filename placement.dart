import 'student.dart';

class Placement {
  final List<Student> students;

  Placement([List<Student>? students])
    : students = List<Student>.from(students ?? const []);

  void addStudent(Student student) {
    students.add(student);
  }

  /// Sorts student records in ascending order by roll number.
  void sortByRollNumber() {
    students.sort((a, b) => a.rollNumber.compareTo(b.rollNumber));
  }

  /// Searches for a student by roll number using Linear Search.
  Student? linearSearch(int targetRollNumber) {
    for (final student in students) {
      if (student.rollNumber == targetRollNumber) {
        return student;
      }
    }
    return null;
  }

  /// Searches for a student by roll number using Binary Search.
  ///
  /// Requires [students] to be sorted in ascending order by roll number
  /// (for example, by calling [sortByRollNumber] first).
  Student? binarySearch(int targetRollNumber) {
    var low = 0;
    var high = students.length - 1;

    while (low <= high) {
      final mid = low + (high - low) ~/ 2;
      final midRoll = students[mid].rollNumber;

      if (midRoll == targetRollNumber) {
        return students[mid];
      } else if (midRoll < targetRollNumber) {
        low = mid + 1;
      } else {
        high = mid - 1;
      }
    }

    return null;
  }

  /// Counts eligible students (CGPA >= 7.5) recursively.
  int countEligible([int index = 0]) {
    RangeError.checkNotNegative(index, 'index');
    if (index >= students.length) {
      return 0;
    }
    final isEligible = students[index].checkEligibility() ? 1 : 0;
    return isEligible + countEligible(index + 1);
  }

  /// Calculates the average CGPA of all students recursively.
  ///
  /// Returns `0.0` if there are no student records.
  double calculateAverageCGPA() {
    if (students.isEmpty) {
      return 0.0;
    }
    return _sumCgpa(0) / students.length;
  }

  double _sumCgpa(int index) {
    if (index >= students.length) {
      return 0.0;
    }
    return students[index].Cgpa + _sumCgpa(index + 1);
  }

  /// Finds the student with the highest CGPA recursively.
  ///
  /// Returns `null` if there are no student records.
  /// When multiple students share the highest CGPA, returns the first match.
  Student? findHighestCGPA([int index = 0]) {
    RangeError.checkNotNegative(index, 'index');
    if (students.isEmpty || index >= students.length) {
      return null;
    }
    if (index == students.length - 1) {
      return students[index];
    }

    final current = students[index];
    final bestInRest = findHighestCGPA(index + 1)!;
    return current.Cgpa >= bestInRest.Cgpa ? current : bestInRest;
  }
}
