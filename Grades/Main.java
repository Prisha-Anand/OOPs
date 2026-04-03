public class Main {
    public static void main(String[] args) {
        GradeBook gradeBook = new GradeBook();
        gradeBook.addStudent("12345", "Alice");
        gradeBook.enrolInCourse("12345", "Math", 3); 
        gradeBook.addAssignment("12345", "Math", new Assignment("Homework 1", Category.HOMEWORK, 90, 100));
        gradeBook.addAssignment("12345", "Math", new Assignment("Quiz 1", Category.QUIZZES, 85, 100));
        gradeBook.addAssignment("12345", "Math", new Assignment("Midterm", Category.MIDTERM, 88, 100));
        gradeBook.getCategoryAverage("12345", "Math", Category.HOMEWORK);
        gradeBook.getCategoryAverage("12345", "Math", Category.QUIZZES);
        gradeBook.getCategoryAverage("12345", "Math", Category.MIDTERM);
        GradeObj courseGrade = gradeBook.getCourseGrade("12345", "Math");
        System.out.println("Final Grade: " + courseGrade.getGrade() + " (" + courseGrade.getPercentage() + "%)");
        gradeBook.generateTranscript("12345");
    }
}