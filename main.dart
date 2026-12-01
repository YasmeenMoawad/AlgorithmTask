import 'dart:io';

import 'placement.dart';
import 'student.dart';

void main(List<String> args) {
  final interactive = args.contains('--interactive') || args.contains('-i');

  print('=== Challenge 3: College Placement Eligibility Tracker ===\n');

  final students = interactive
      ? _readStudentsInteractively()
      : _sampleStudents();
  final placement = Placement(students);

  // Task 1: Display all created Student objects
  print(
    '--- Task 1: Student Records (${placement.students.length} students) ---',
  );
  for (final student in placement.students) {
    student.displayData();
  }
  print('');

  // Task 2: Search a student using Linear Search (unsorted records)
  print('--- Task 2: Linear Search (Unsorted Records) ---');
  final linearTarget = interactive
      ? _promptRollNumber('Enter roll number to search via Linear Search: ')
      : 104;
  _printSearchResult(
    'Linear Search',
    linearTarget,
    placement.linearSearch(linearTarget),
  );
  if (!interactive) {
    _printSearchResult('Linear Search', 999, placement.linearSearch(999));
  }
  print('');

  // Task 3: Sort students by roll number and perform Binary Search
  print('--- Task 3: Sort by Roll Number & Binary Search ---');
  placement.sortByRollNumber();
  print('Students sorted by roll number:');
  for (final student in placement.students) {
    student.displayData();
  }
  final binaryTarget = interactive
      ? _promptRollNumber('\nEnter roll number to search via Binary Search: ')
      : 105;
  _printSearchResult(
    'Binary Search',
    binaryTarget,
    placement.binarySearch(binaryTarget),
  );
  if (!interactive) {
    _printSearchResult('Binary Search', 200, placement.binarySearch(200));
  }
  print('');

  // Task 4: Count eligible students (CGPA >= 7.5) recursively
  print('--- Task 4: Eligible Student Count (Recursive, CGPA >= 7.5) ---');
  final eligibleCount = placement.countEligible();
  print(
    'Total Eligible Students: $eligibleCount / ${placement.students.length}',
  );
  print('');

  // Task 5: Calculate average CGPA recursively
  print('--- Task 5: Average CGPA (Recursive) ---');
  final averageCgpa = placement.calculateAverageCGPA();
  print('Average CGPA: ${averageCgpa.toStringAsFixed(2)}');
  print('');

  // Task 6: Identify the student with the highest CGPA recursively
  print('--- Task 6: Highest CGPA Student (Recursive) ---');
  final topStudent = placement.findHighestCGPA();
  if (topStudent != null) {
    topStudent.displayData();
  } else {
    print('No student records available.');
  }
}

List<Student> _sampleStudents() => [
  Student(
    rollNumber: 105,
    studentName: 'Aarav Sharma',
    Cgpa: 8.4,
    aptitudeScore: 88,
  ),
  Student(
    rollNumber: 102,
    studentName: 'Diya Patel',
    Cgpa: 7.2,
    aptitudeScore: 76,
  ),
  Student(
    rollNumber: 108,
    studentName: 'Kabir Verma',
    Cgpa: 9.1,
    aptitudeScore: 94,
  ),
  Student(
    rollNumber: 101,
    studentName: 'Meera Nair',
    Cgpa: 7.5,
    aptitudeScore: 81,
  ),
  Student(
    rollNumber: 104,
    studentName: 'Rohan Gupta',
    Cgpa: 6.8,
    aptitudeScore: 70,
  ),
  Student(
    rollNumber: 103,
    studentName: 'Ananya Iyer',
    Cgpa: 8.6,
    aptitudeScore: 90,
  ),
];

List<Student> _readStudentsInteractively() {
  var count = 5;
  while (true) {
    stdout.write('Enter number of students (minimum 5, press Enter for 5): ');
    final line = stdin.readLineSync();
    if (line == null || line.trim().isEmpty) {
      count = 5;
      break;
    }
    final parsed = int.tryParse(line.trim());
    if (parsed != null && parsed >= 5) {
      count = parsed;
      break;
    }
    print('Please enter an integer of at least 5.');
  }

  final students = <Student>[];
  for (var i = 0; i < count; i++) {
    print('\nStudent ${i + 1} of $count:');
    final student = Student();
    student.inputData();
    students.add(student);
  }
  print('');
  return students;
}

int _promptRollNumber(String prompt) {
  while (true) {
    stdout.write(prompt);
    final line = stdin.readLineSync();
    if (line == null) {
      throw StateError('Unexpected end of input while reading roll number.');
    }
    final parsed = int.tryParse(line.trim());
    if (parsed != null && parsed >= 1) {
      return parsed;
    }
    print('Please enter a valid positive integer roll number.');
  }
}

void _printSearchResult(String method, int rollNumber, Student? result) {
  if (result != null) {
    stdout.write('$method for Roll No $rollNumber -> Found: ');
    result.displayData();
  } else {
    print('$method for Roll No $rollNumber -> Student not found.');
  }
}
