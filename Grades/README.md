# Grades System

A comprehensive student gradebook system implemented in Java, utilizing object-oriented programming principles with efficient enum usage for type safety and maintainability.

## Table of Contents
- [Overview](#overview)
- [OOP Design Principles](#oop-design-principles)
- [Enum Usage](#enum-usage)
- [Core Functionalities in GradeBook](#core-functionalities-in-gradebook)
- [GradesTest Scenarios](#gradestest-scenarios)
- [Usage](#usage)
- [Dependencies](#dependencies)

## Overview

The Grades system manages student enrollments, assignments, and grade calculations across multiple courses. It supports weighted category-based grading and GPA computation, with robust handling of edge cases like missing assignments and partial category completion.

## OOP Design Principles

The system follows SOLID principles with clear separation of concerns:

- **`Assignment`**: Encapsulates individual assignment details (name, category, points earned/possible). Provides getters/setters for all fields.
- **`Category`**: Enum representing assignment categories (HOMEWORK, QUIZZES, MIDTERM, FINAL_EXAM).
- **`Course`**: Manages course information including name, credit hours, category weights (Map<Category, Double>), and assignments list.
- **`Grade`**: Enum for letter grades (A, B, C, D, F).
- **`GradeObj`**: Container for grade letter and percentage score.
- **`Student`**: Represents a student with ID, name, and enrolled courses list.
- **`GradeBook`**: Central controller managing students, enrollments, assignments, and calculations.

This design promotes encapsulation, single responsibility, and easy extensibility.

## Enum Usage

Enums are used efficiently for type safety and to prevent invalid values:

- **`Category`**: Defines fixed assignment categories. Used in `Course.weights` map for weighted grading and in `Assignment.category` for classification. Ensures only valid categories are used, preventing typos and invalid inputs.
- **`Grade`**: Represents letter grades. Used in `GradeObj` for final course grades and GPA calculations. Provides type safety over string comparisons and enables easy grade point conversions.

Enums improve code maintainability by centralizing constants and enabling compile-time checks.

## Core Functionalities in GradeBook

### Key Methods and Formulae

- **`addStudent(String studentID, String name)`**: Registers a new student.
- **`enrolInCourse(String studentID, String courseName, int creditHours)`**: Enrolls student in a course with default weights (HOMEWORK: 20%, QUIZZES: 20%, MIDTERM: 25%, FINAL_EXAM: 35%).
- **`addAssignment(String studentID, String courseName, Assignment assignment)`**: Adds an assignment to a student's course.
- **`getCategoryAverage(String studentID, String courseName, Category category)`**: Calculates category average.
  - **Formula**: `(Σ (pointsEarned / pointsPossible) * 100) / count` for assignments in the category.
  - Returns 0 if no assignments in category.
- **`getCourseGrade(String studentID, String courseName)`**: Computes final course grade.
  - **Formula**: Weighted sum of category averages: `Σ (categoryAvg * weight) / Σ weights` for categories with assignments.
  - Categories with no assignments are excluded from weighting.
  - Letter grade mapping: A (≥90%), B (≥80%), C (≥70%), D (≥60%), F (<60%).
- **`calculateGPA(String studentID)`**: Computes GPA across all courses.
  - **Formula**: `(Σ (gradePoints * creditHours)) / Σ creditHours`
  - Grade points: A=4.0, B=3.0, C=2.0, D=1.0, F=0.0
- **`generateTranscript(String studentID)`**: Prints formatted transcript with course grades and GPA.

## GradesTest Scenarios

The `GradesTest.java` file provides comprehensive test coverage:

### Test Scenarios
- **3 Students**: Alice (2 courses), Bob (3 courses), Carol (2 courses) with varying assignment loads.
- **Multiple Assignments per Category**: Tests averaging within categories (e.g., multiple homeworks).
- **Weighted Grading**: Verifies correct application of category weights in final grade calculation.
- **GPA Calculation**: Tests credit-weighted GPA across multiple courses.
- **Transcript Generation**: Validates formatted output with grades and percentages.

### Edge Cases Handled
- **Missing Assignments**: Courses with no assignments score 0% (F grade).
- **Partial Category Completion**: Categories with assignments contribute to weighted average; missing categories are excluded.
- **Zero Scores**: Assignments with 0 points correctly affect category averages.
- **Single Assignment Categories**: Courses with only one category (e.g., FINAL_EXAM) use that category's score.
- **Invalid Inputs**: Methods handle non-existent students/courses gracefully.

### Assertion-Based Validation
Tests include assertions for:
- Category averages (e.g., Alice Math HOMEWORK: 87.5%)
- Course grades (e.g., Alice Math: C 77.5%)
- GPA calculations (e.g., Alice: 1.43)

## Usage

```java
// Initialize gradebook
GradeBook gradeBook = new GradeBook();

// Add student and enroll in courses
gradeBook.addStudent("12345", "Alice");
gradeBook.enrolInCourse("12345", "Math", 3);
gradeBook.enrolInCourse("12345", "Science", 4);

// Add assignments
gradeBook.addAssignment("12345", "Math", new Assignment("Homework 1", Category.HOMEWORK, 90, 100));
gradeBook.addAssignment("12345", "Math", new Assignment("Quiz 1", Category.QUIZZES, 85, 100));

// Calculate grades
double homeworkAvg = gradeBook.getCategoryAverage("12345", "Math", Category.HOMEWORK);
GradeObj courseGrade = gradeBook.getCourseGrade("12345", "Math");
String gpa = gradeBook.calculateGPA("12345");

// Generate transcript
gradeBook.generateTranscript("12345");
```

## Dependencies

- Java 8+ (utilizes collections and streams)
- No external libraries required

## Running the Tests

Compile and run from the Grades directory:

```bash
javac *.java
java GradesTest
```

The test suite runs assertions and prints transcripts for validation.