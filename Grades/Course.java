import java.util.*;
public class Course {
    private String courseName;
    private int creditHours;
    private Map<Category, Double> weights=new HashMap<>();
    private List<Assignment> assignments;

    public Course(String courseName, int creditHours) {
        this.courseName = courseName;
        this.creditHours = creditHours;
        this.weights = new HashMap<>();
        weights.put(Category.HOMEWORK, 0.2);
        weights.put(Category.QUIZZES, 0.2);
        weights.put(Category.MIDTERM, 0.25);
        weights.put(Category.FINAL_EXAM, 0.35);
        this.assignments = new ArrayList<>();
    }
    public String getCourseName() {
        return courseName;
    }
    public int getCreditHours() {
        return creditHours;
    }
    public Map<Category, Double> getWeights() {
        return weights;
    }
    public List<Assignment> getAssignments() {
        return assignments;
    }
    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }
    public void setCreditHours(int creditHours) {
        this.creditHours = creditHours;
    }
    public void setWeights(Map<Category, Double> weights) {
        this.weights = weights;
    }
    public void addAssignment(Assignment assignment) {
        this.assignments.add(assignment);
    }

}