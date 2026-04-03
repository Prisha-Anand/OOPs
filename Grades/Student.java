import java.util.*;
public class Student{
    private String StudentID;
    private String name;
    private Map<String, Course> courses;

    public Student(String studentID, String name) {
        StudentID = studentID;
        this.name = name;
        this.courses = new HashMap<>();
    }

    public void setStudentID(String studentID) {
        StudentID = studentID;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void addCourse(Course course) {
        this.courses.put(course.getCourseName(), course);
    }

    public Course getCourse(String courseName) {
        return this.courses.get(courseName);
    }

    public Collection<Course> getCourses() {
        return this.courses.values();
    }

    public String getStudentID() {
        return StudentID;
    }

    public String getName() {
        return name;
    }
}