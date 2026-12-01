import 'dart:io';

class Student {
  static const double eligibilityCgpaThreshold = 7.5;

  int rollNumber;
  String studentName;
  double Cgpa;
  double aptitudeScore;

  Student({
    this.rollNumber = 0,
    this.studentName = '',
    this.Cgpa = 0.0,
    this.aptitudeScore = 0.0,
  });

  /// Reads student details from standard input (or injected I/O callbacks).
  void inputData({String? Function()? readLine, void Function(String)? write}) {
    final read = readLine ?? stdin.readLineSync;
    final prompt = write ?? stdout.write;

    rollNumber = _readInt(
      promptText: 'Enter Roll Number: ',
      read: read,
      prompt: prompt,
      min: 1,
    );

    studentName = _readNonEmptyString(
      promptText: 'Enter Student Name: ',
      read: read,
      prompt: prompt,
    );

    Cgpa = _readDouble(
      promptText: 'Enter CGPA (0.0 - 10.0): ',
      read: read,
      prompt: prompt,
      min: 0.0,
      max: 10.0,
    );

    aptitudeScore = _readDouble(
      promptText: 'Enter Aptitude Score (0.0 - 100.0): ',
      read: read,
      prompt: prompt,
      min: 0.0,
      max: 100.0,
    );
  }

  /// Displays formatted student details and placement eligibility status.
  void displayData({void Function(Object?)? output}) {
    final emit = output ?? print;
    final status = checkEligibility() ? 'Eligible' : 'Not Eligible';
    emit(
      'Roll No: $rollNumber | '
      'Name: $studentName | '
      'CGPA: ${Cgpa.toStringAsFixed(2)} | '
      'Aptitude: ${aptitudeScore.toStringAsFixed(1)} | '
      'Status: $status',
    );
  }

  /// Returns true if the student meets the placement CGPA criterion (>= 7.5).
  bool checkEligibility() => Cgpa >= eligibilityCgpaThreshold;

  @override
  String toString() =>
      'Student(rollNumber: $rollNumber, studentName: $studentName, '
      'Cgpa: ${Cgpa.toStringAsFixed(2)}, '
      'aptitudeScore: ${aptitudeScore.toStringAsFixed(1)})';

  static int _readInt({
    required String promptText,
    required String? Function() read,
    required void Function(String) prompt,
    int? min,
  }) {
    while (true) {
      prompt(promptText);
      final line = read();
      if (line == null) {
        throw StateError('Unexpected end of input while reading integer.');
      }
      final parsed = int.tryParse(line.trim());
      if (parsed != null && (min == null || parsed >= min)) {
        return parsed;
      }
      prompt(
        'Invalid input. Please enter an integer${min != null ? ' >= $min' : ''}.\n',
      );
    }
  }

  static double _readDouble({
    required String promptText,
    required String? Function() read,
    required void Function(String) prompt,
    double? min,
    double? max,
  }) {
    while (true) {
      prompt(promptText);
      final line = read();
      if (line == null) {
        throw StateError(
          'Unexpected end of input while reading decimal value.',
        );
      }
      final parsed = double.tryParse(line.trim());
      final withinBounds =
          parsed != null &&
          (min == null || parsed >= min) &&
          (max == null || parsed <= max);
      if (withinBounds) {
        return parsed;
      }
      prompt('Invalid input. Please enter a number between $min and $max.\n');
    }
  }

  static String _readNonEmptyString({
    required String promptText,
    required String? Function() read,
    required void Function(String) prompt,
  }) {
    while (true) {
      prompt(promptText);
      final line = read();
      if (line == null) {
        throw StateError('Unexpected end of input while reading text.');
      }
      final trimmed = line.trim();
      if (trimmed.isNotEmpty) {
        return trimmed;
      }
      prompt('Invalid input. Value cannot be empty.\n');
    }
  }
}
