import java.util.*;

public class GradeBook{
    List<Category> categories = Arrays.asList(Category.HOMEWORK, Category.QUIZZES, Category.FINAL_EXAM, Category.MIDTERM);
    HashMap<String, Student> students;
    public GradeBook() {
        this.students = new HashMap<>();
    }
    public void addStudent(String StudentID, String name) {
        if(!students.containsKey(StudentID)){
            System.out.println("Student added: " + name + " (ID: " + StudentID + ")");
        } else {
            System.out.println("Student with ID " + StudentID + " already exists. Skipping addition.");
            return;
        }
        Student student = new Student(StudentID, name);
        students.put(StudentID, student);
    }
    public void enrolInCourse(String StudentID, String courseName,int creditHours) {
        Student student = students.get(StudentID);
        if(student == null){
            System.out.println("Student with ID " + StudentID + " not found. Cannot enroll in course.");
            return;
        }
        Course existing = student.getCourse(courseName);
        if (existing != null) {
            System.out.println("Student " + student.getName() + " is already enrolled in " + courseName + ". Skipping enrollment.");
            return;
        }
        student.addCourse(new Course(courseName, creditHours));
    }
    public void addAssignment(String StudentID, String courseName, Assignment assignment) {
        Student student = students.get(StudentID);
        if (student == null) {
            System.out.println("Student with ID " + StudentID + " not found. Cannot add assignment.");
            return;
        }
        Course course = student.getCourse(courseName);
        if (course == null) {
            System.out.println("Course " + courseName + " not found for student " + StudentID + ". Cannot add assignment.");
            return;
        }
        course.addAssignment(assignment);
    }
    public double getCategoryAverage(String StudentID, String courseName, Category category) {
        Student student = students.get(StudentID);
        if (student != null) {
            Course course = student.getCourse(courseName);
            if (course != null) {
                double total = 0;
                int count = 0;
                for (Assignment assignment : course.getAssignments()) {
                    if (assignment.getCategory() == category) {
                        if(assignment.getPointsPossible() <= 0){
                            continue;
                        }
                        total += (assignment.getPointsEarned()/assignment.getPointsPossible())*100;
                        count++;
                    }
                }
                double average = count > 0 ? total / count : 0;
                //System.out.println("Average for " + category + ": " + average);
                return average;
            }
        }
        return 0;
    }
    public GradeObj getCourseGrade(String StudentID, String courseName) {
        GradeObj gradeObj = new GradeObj(Grade.F, 0);
        Student student = students.get(StudentID);
        if (student != null) {
            Course course = student.getCourse(courseName);
            if (course != null) {
                // Build per-category totals and counts once to ensure categories with "0" average are still counted if they have assignments.
                Map<Category, double[]> categoryStats = new HashMap<>();
                for (Assignment assignment : course.getAssignments()) {
                    Category category = assignment.getCategory();
                    double[] stat = categoryStats.getOrDefault(category, new double[2]);
                    if(assignment.getPointsPossible() <= 0){
                        continue;
                    }
                    stat[0] += (assignment.getPointsEarned() / assignment.getPointsPossible()) * 100;
                    stat[1] += 1;
                    categoryStats.put(category, stat);
                }

                double totalPercentage = 0;
                double weightSum = 0;

                for (Category category : categories) {
                    double[] stat = categoryStats.get(category);
                    if (stat != null && stat[1] > 0) {
                        double categoryAvg = stat[0] / stat[1];
                        double weight = course.getWeights().get(category);
                        totalPercentage += categoryAvg * weight;
                        weightSum += weight;
                    }
                }

                double finalPercentage = weightSum > 0 ? totalPercentage / weightSum : 0;
                Grade grade;
                if (finalPercentage >= 90) {
                    grade = Grade.A;
                } else if (finalPercentage >= 80) {
                    grade = Grade.B;
                } else if (finalPercentage >= 70) {
                    grade = Grade.C;
                } else if (finalPercentage >= 60) {
                    grade = Grade.D;
                } else {
                    grade = Grade.F;
                }
                gradeObj.setGrade(grade);
                gradeObj.setPercentage(finalPercentage);
            }
        }
        return gradeObj;
    }
    public String calculateGPA(String StudentID) {
        Student student = students.get(StudentID);
        if (student != null) {
            double totalPoints = 0;
            int totalCreditHours = 0;
            for (Course course : student.getCourses()) {
                GradeObj gradeObj = getCourseGrade(StudentID, course.getCourseName());
                double gradePoints;
                switch (gradeObj.getGrade()) {
                    case A: gradePoints = 4.0; break;
                    case B: gradePoints = 3.0; break;
                    case C: gradePoints = 2.0; break;
                    case D: gradePoints = 1.0; break;
                    default: gradePoints = 0.0; break;
                }
                totalPoints += gradePoints * course.getCreditHours();
                totalCreditHours += course.getCreditHours();
            }
            double gpa = totalCreditHours > 0 ? totalPoints / totalCreditHours : 0;
            return String.format("GPA for %s: %.2f", student.getName(), gpa);
        }
        return "Student not found.";
    }

    public void generateTranscript(String StudentID) {
        Student student = students.get(StudentID);
        if (student != null) {
            System.out.println("Transcript for " + student.getName() + " (ID: " + student.getStudentID() + "):");
            System.out.println();
            for (Course course : student.getCourses()) {
                GradeObj gradeObj = getCourseGrade(StudentID, course.getCourseName());
                System.out.println(String.format("%s - Grade: %s, Percentage: %.2f%%", course.getCourseName(), gradeObj.getGrade(), gradeObj.getPercentage()));
            }
            System.out.println();
            System.out.println(calculateGPA(StudentID));
        } else {
            System.out.println("Student not found.");
        }
    }
    
}