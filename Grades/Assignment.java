public class Assignment {
    private String name;
    private Category category;
    private double pointsEarned;
    private double pointsPossible;

    public Assignment(String name, Category category, double pointsEarned, double pointsPossible) {
        this.name = name;
        this.category = category;
        this.pointsEarned = pointsEarned;
        this.pointsPossible = pointsPossible;
    }

    public String getName() {
        return name;
    }

    public Category getCategory() {
        return category;
    }

    public double getPointsEarned() {
        return pointsEarned;
    }
    public double getPointsPossible() {
        return pointsPossible;
    }
    public void setPointsPossible(double pointsPossible) {
        this.pointsPossible = pointsPossible;
    }
    public void setPointsEarned(double pointsEarned) {
        this.pointsEarned = pointsEarned;
    }
    public void setName(String name) {
        this.name = name;
    }   
    public void setCategory(Category category) {
        this.category = category;
    }
}