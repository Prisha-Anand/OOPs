public class GradesTest {
    public static void main(String[] args) {
        GradeBook gradeBook = new GradeBook();

        //testcase for categ with no assignments
        gradeBook.addStudent("00000", "Test Student");
        gradeBook.enrolInCourse("00000", "Test Course", 3);
        gradeBook.addAssignment("00000", "Test Course", new Assignment("Homework 1", Category.HOMEWORK, 0, 0)); // Should be ignored in average calculations
        gradeBook.enrolInCourse("00000", "Test Course 2", 3); // No assignments at all for this course
        gradeBook.generateTranscript("00000");

        //single categ only
        gradeBook.addStudent("11111", "Single Category Student");
        gradeBook.enrolInCourse("11111", "Single Category Course", 3);
        gradeBook.addAssignment("11111", "Single Category Course", new Assignment("Homework 1", Category.HOMEWORK, 80, 100));
        gradeBook.addAssignment("11111", "Single Category Course", new Assignment("Homework 2", Category.HOMEWORK, 90, 100));
        gradeBook.generateTranscript("11111");

        //no student found
        gradeBook.addAssignment("99999", "Nonexistent Course", new Assignment("Homework 1", Category.HOMEWORK, 80, 100));
        gradeBook.enrolInCourse("99999", "Nonexistent Course", 3);
        gradeBook.generateTranscript("99999");


        // ---------- Student 1: Alice ----------
        gradeBook.addStudent("12345", "Alice");
        gradeBook.enrolInCourse("12345", "Math", 3);
        gradeBook.enrolInCourse("12345", "Science", 4);

        gradeBook.addAssignment("12345", "Math", new Assignment("Homework 1", Category.HOMEWORK, 90, 100));
        gradeBook.addAssignment("12345", "Math", new Assignment("Homework 2", Category.HOMEWORK, 85, 100));
        gradeBook.addAssignment("12345", "Math", new Assignment("Quiz 1", Category.QUIZZES, 85, 100));
        gradeBook.addAssignment("12345", "Math", new Assignment("Midterm", Category.MIDTERM, 88, 100));
        gradeBook.addAssignment("12345", "Math", new Assignment("Final Exam", Category.FINAL_EXAM, 60, 100));

        gradeBook.addAssignment("12345", "Science", new Assignment("Homework 1", Category.HOMEWORK, 5, 10));
        gradeBook.addAssignment("12345", "Science", new Assignment("Quiz 1", Category.QUIZZES, 80, 100));
        gradeBook.addAssignment("12345", "Science", new Assignment("Midterm", Category.MIDTERM, 75, 100));
        gradeBook.addAssignment("12345", "Science", new Assignment("Final Exam", Category.FINAL_EXAM, 60, 100));

        // ---------- Student 2: Bob ----------
        gradeBook.addStudent("23456", "Bob");
        gradeBook.enrolInCourse("23456", "History", 3);
        gradeBook.enrolInCourse("23456", "Math", 3);
        gradeBook.enrolInCourse("23456", "Science", 4);

        gradeBook.addAssignment("23456", "History", new Assignment("Homework 1", Category.HOMEWORK, 80, 100));
        gradeBook.addAssignment("23456", "History", new Assignment("Midterm", Category.MIDTERM, 70, 100));
        gradeBook.addAssignment("23456", "History", new Assignment("Final Exam", Category.FINAL_EXAM, 65, 100));

        gradeBook.addAssignment("23456", "Math", new Assignment("Homework 1", Category.HOMEWORK, 85, 100));
        gradeBook.addAssignment("23456", "Math", new Assignment("Homework 2", Category.HOMEWORK, 80, 100));
        gradeBook.addAssignment("23456", "Math", new Assignment("Quiz 1", Category.QUIZZES, 90, 100));
        gradeBook.addAssignment("23456", "Math", new Assignment("Midterm", Category.MIDTERM, 80, 100));
        gradeBook.addAssignment("23456", "Math", new Assignment("Final Exam", Category.FINAL_EXAM, 75, 100));

        gradeBook.addAssignment("23456", "Science", new Assignment("Homework 1", Category.HOMEWORK, 7, 10));
        gradeBook.addAssignment("23456", "Science", new Assignment("Quiz 1", Category.QUIZZES, 75, 100));
        gradeBook.addAssignment("23456", "Science", new Assignment("Midterm", Category.MIDTERM, 80, 100));
        gradeBook.addAssignment("23456", "Science", new Assignment("Final Exam", Category.FINAL_EXAM, 85, 100));

        // ---------- Student 3: Carol ----------
        gradeBook.addStudent("34567", "Carol");
        gradeBook.enrolInCourse("34567", "History", 3);
        gradeBook.enrolInCourse("34567", "Science", 4);

        gradeBook.addAssignment("34567", "History", new Assignment("Homework 1", Category.HOMEWORK, 95, 100));
        gradeBook.addAssignment("34567", "History", new Assignment("Midterm", Category.MIDTERM, 0, 100)); // 0 score should still influence the overall.
        gradeBook.addAssignment("34567", "History", new Assignment("Final Exam", Category.FINAL_EXAM, 92, 100));

        gradeBook.addAssignment("34567", "Science", new Assignment("Homework 1", Category.HOMEWORK, 6, 10));
        gradeBook.addAssignment("34567", "Science", new Assignment("Quiz 1", Category.QUIZZES, 86, 100));
        gradeBook.addAssignment("34567", "Science", new Assignment("Midterm", Category.MIDTERM, 70, 100));
        gradeBook.addAssignment("34567", "Science", new Assignment("Final Exam", Category.FINAL_EXAM, 60, 100));


        // --- Run checks ---
        runAssertions(gradeBook);

        // Prints useful output for manual inspection too
        gradeBook.generateTranscript("12345");
        gradeBook.generateTranscript("23456");
        gradeBook.generateTranscript("34567");
    }

    private static void runAssertions(GradeBook gradeBook) {
        // Alice
        assertCategoryAverage(gradeBook, "12345", "Math", Category.HOMEWORK, 87.5);
        assertCategoryAverage(gradeBook, "12345", "Math", Category.QUIZZES, 85.0);
        assertCategoryAverage(gradeBook, "12345", "Math", Category.MIDTERM, 88.0);
        assertCategoryAverage(gradeBook, "12345", "Math", Category.FINAL_EXAM, 60.0);
        assertCourseGrade(gradeBook, "12345", "Math", Grade.C, 77.5);
        assertCourseGrade(gradeBook, "12345", "Science", Grade.D, 65.75);
        assertGPA(gradeBook, "12345", 1.43);

        // Bob
        assertCourseGrade(gradeBook, "23456", "History", Grade.C, 70.3125);
        assertCourseGrade(gradeBook, "23456", "Math", Grade.B, 80.75);
        assertCourseGrade(gradeBook, "23456", "Science", Grade.C, 78.75);
        assertGPA(gradeBook, "23456", 2.30);

        // Carol
        assertCourseGrade(gradeBook, "34567", "History", Grade.D, 64.0);
        assertCourseGrade(gradeBook, "34567", "Science", Grade.D, 67.7);
        assertGPA(gradeBook, "34567", 1.00);

        System.out.println("All assertions passed.");
    }

    private static void assertCategoryAverage(GradeBook gradeBook, String studentId, String course, Category category, double expected) {
        double actual = gradeBook.getCategoryAverage(studentId, course, category);
        assertAlmostEqual(expected, actual, 0.001, String.format("Category average (%s, %s, %s)", studentId, course, category));
    }

    private static void assertCourseGrade(GradeBook gradeBook, String studentId, String course, Grade expectedGrade, double expectedPercent) {
        GradeObj actual = gradeBook.getCourseGrade(studentId, course);
        assertEquals(expectedGrade, actual.getGrade(), String.format("Course grade (%s, %s)", studentId, course));
        assertAlmostEqual(expectedPercent, actual.getPercentage(), 0.01, String.format("Course percent (%s, %s)", studentId, course));
    }

    private static void assertGPA(GradeBook gradeBook, String studentId, double expectedGpa) {
        String gpaString = gradeBook.calculateGPA(studentId);
        double actual = parseGpaFromString(gpaString);
        assertAlmostEqual(expectedGpa, actual, 0.01, "GPA for " + studentId);
    }

    private static double parseGpaFromString(String gpaString) {
        // Expects format: "GPA for <name>: <value>"
        String[] parts = gpaString.split(":");
        if (parts.length < 2) return 0;
        try {
            return Double.parseDouble(parts[1].trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual)) {
            throw new AssertionError(String.format("Assertion failed (%s): expected=%s actual=%s", message, expected, actual));
        }
    }

    private static void assertAlmostEqual(double expected, double actual, double tolerance, String message) {
        if (Math.abs(expected - actual) > tolerance) {
            throw new AssertionError(String.format("Assertion failed (%s): expected=%.6f actual=%.6f", message, expected, actual));
        }
    }
}
