import 'dart:io';

import 'placement.dart';
import 'student.dart';

int _passed = 0;
int _failed = 0;

void _test(String name, void Function() body) {
  try {
    body();
    _passed++;
    print('PASS: $name');
  } catch (e, st) {
    _failed++;
    print('FAIL: $name\n  $e\n$st');
  }
}

void _expectEqual<T>(T actual, T expected, [String? reason]) {
  if (actual != expected) {
    throw AssertionError(
      '${reason != null ? '$reason: ' : ''}expected <$expected> but got <$actual>',
    );
  }
}

void _expectClose(double actual, double expected, {double tolerance = 1e-9}) {
  if ((actual - expected).abs() > tolerance) {
    throw AssertionError(
      'expected <$expected> (+/- $tolerance) but got <$actual>',
    );
  }
}

void _expectThrows<E extends Object>(void Function() action, [String? reason]) {
  try {
    action();
  } on E {
    return;
  } catch (e) {
    throw AssertionError(
      '${reason != null ? '$reason: ' : ''}expected $E but got ${e.runtimeType}: $e',
    );
  }
  throw AssertionError(
    '${reason != null ? '$reason: ' : ''}expected $E to be thrown, but nothing was thrown',
  );
}

List<Student> _buildSampleStudents() => [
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

void main() {
  _test('Student.checkEligibility enforces CGPA >= 7.5 boundary', () {
    _expectEqual(Student(Cgpa: 7.49).checkEligibility(), false);
    _expectEqual(Student(Cgpa: 7.5).checkEligibility(), true);
    _expectEqual(Student(Cgpa: 7.51).checkEligibility(), true);
    _expectEqual(Student(Cgpa: 0.0).checkEligibility(), false);
    _expectEqual(Student(Cgpa: 10.0).checkEligibility(), true);
  });

  _test('Student.inputData parses valid input and retries invalid input', () {
    final inputs = <String>[
      'abc',
      '-5',
      '107',
      '   ',
      'Neha Joshi',
      '12.5',
      '8.75',
      '-1',
      '92.5',
    ];
    var cursor = 0;
    final prompts = <String>[];

    final student = Student();
    student.inputData(
      readLine: () => cursor < inputs.length ? inputs[cursor++] : null,
      write: prompts.add,
    );

    _expectEqual(student.rollNumber, 107);
    _expectEqual(student.studentName, 'Neha Joshi');
    _expectClose(student.Cgpa, 8.75);
    _expectClose(student.aptitudeScore, 92.5);
    _expectEqual(student.checkEligibility(), true);
  });

  _test('Student.inputData throws StateError on unexpected EOF', () {
    final student = Student();
    _expectThrows<StateError>(
      () => student.inputData(readLine: () => null, write: (_) {}),
    );
  });

  _test(
    'Student.displayData formats student fields and eligibility status',
    () {
      final lines = <Object?>[];
      final eligibleStudent = Student(
        rollNumber: 101,
        studentName: 'Meera Nair',
        Cgpa: 7.5,
        aptitudeScore: 81,
      );
      eligibleStudent.displayData(output: lines.add);

      _expectEqual(lines.length, 1);
      _expectEqual(
        lines.single,
        'Roll No: 101 | Name: Meera Nair | CGPA: 7.50 | Aptitude: 81.0 | Status: Eligible',
      );

      final ineligibleLines = <Object?>[];
      Student(
        rollNumber: 104,
        studentName: 'Rohan Gupta',
        Cgpa: 6.8,
        aptitudeScore: 70,
      ).displayData(output: ineligibleLines.add);
      _expectEqual(
        ineligibleLines.single,
        'Roll No: 104 | Name: Rohan Gupta | CGPA: 6.80 | Aptitude: 70.0 | Status: Not Eligible',
      );
    },
  );

  _test(
    'Placement.linearSearch finds students in unsorted list and handles misses',
    () {
      final placement = Placement(_buildSampleStudents());

      _expectEqual(placement.linearSearch(105)?.studentName, 'Aarav Sharma');
      _expectEqual(placement.linearSearch(104)?.studentName, 'Rohan Gupta');
      _expectEqual(placement.linearSearch(103)?.studentName, 'Ananya Iyer');
      _expectEqual(placement.linearSearch(999), null);
      _expectEqual(Placement().linearSearch(101), null);
    },
  );

  _test(
    'Placement.sortByRollNumber and binarySearch locate sorted students',
    () {
      final placement = Placement(_buildSampleStudents());
      placement.sortByRollNumber();

      final sortedRolls = placement.students.map((s) => s.rollNumber).toList();
      _expectEqual(sortedRolls.join(','), '101,102,103,104,105,108');

      _expectEqual(placement.binarySearch(101)?.studentName, 'Meera Nair');
      _expectEqual(placement.binarySearch(104)?.studentName, 'Rohan Gupta');
      _expectEqual(placement.binarySearch(108)?.studentName, 'Kabir Verma');
      _expectEqual(placement.binarySearch(100), null);
      _expectEqual(placement.binarySearch(106), null);
      _expectEqual(placement.binarySearch(200), null);
      _expectEqual(Placement().binarySearch(101), null);

      final single = Placement([
        Student(rollNumber: 42, studentName: 'Solo', Cgpa: 8.0),
      ]);
      _expectEqual(single.binarySearch(42)?.studentName, 'Solo');
      _expectEqual(single.binarySearch(41), null);
    },
  );

  _test(
    'Placement.countEligible recursively counts students with CGPA >= 7.5',
    () {
      final placement = Placement(_buildSampleStudents());
      _expectEqual(placement.countEligible(), 4);

      _expectEqual(Placement().countEligible(), 0);
      _expectEqual(
        Placement([
          Student(rollNumber: 1, Cgpa: 6.0),
          Student(rollNumber: 2, Cgpa: 7.49),
        ]).countEligible(),
        0,
      );
      _expectEqual(
        Placement([
          Student(rollNumber: 1, Cgpa: 7.5),
          Student(rollNumber: 2, Cgpa: 9.8),
        ]).countEligible(),
        2,
      );
    },
  );

  _test('Placement.calculateAverageCGPA computes average recursively', () {
    final placement = Placement(_buildSampleStudents());
    // (8.4 + 7.2 + 9.1 + 7.5 + 6.8 + 8.6) / 6 = 47.6 / 6
    _expectClose(placement.calculateAverageCGPA(), 47.6 / 6);

    _expectClose(Placement().calculateAverageCGPA(), 0.0);
    _expectClose(
      Placement([Student(rollNumber: 1, Cgpa: 8.25)]).calculateAverageCGPA(),
      8.25,
    );
  });

  _test(
    'Placement.findHighestCGPA identifies highest CGPA student recursively',
    () {
      final placement = Placement(_buildSampleStudents());
      final top = placement.findHighestCGPA();
      _expectEqual(top?.rollNumber, 108);
      _expectEqual(top?.studentName, 'Kabir Verma');
      _expectClose(top!.Cgpa, 9.1);

      // Highest at first position
      final firstTop = Placement([
        Student(rollNumber: 1, studentName: 'First', Cgpa: 9.9),
        Student(rollNumber: 2, studentName: 'Second', Cgpa: 8.1),
      ]).findHighestCGPA();
      _expectEqual(firstTop?.studentName, 'First');

      // Highest at last position
      final lastTop = Placement([
        Student(rollNumber: 1, studentName: 'First', Cgpa: 7.0),
        Student(rollNumber: 2, studentName: 'Last', Cgpa: 9.5),
      ]).findHighestCGPA();
      _expectEqual(lastTop?.studentName, 'Last');

      // Tie returns first encountered
      final tieTop = Placement([
        Student(rollNumber: 1, studentName: 'TieA', Cgpa: 9.0),
        Student(rollNumber: 2, studentName: 'TieB', Cgpa: 9.0),
      ]).findHighestCGPA();
      _expectEqual(tieTop?.studentName, 'TieA');

      // Single student & empty list
      final single = Placement([
        Student(rollNumber: 7, studentName: 'Only', Cgpa: 7.8),
      ]);
      _expectEqual(single.findHighestCGPA()?.studentName, 'Only');
      _expectEqual(Placement().findHighestCGPA(), null);
    },
  );

  print('\nSummary: $_passed passed, $_failed failed.');
  if (_failed > 0) {
    exitCode = 1;
  }
}
