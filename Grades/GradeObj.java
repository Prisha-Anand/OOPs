public class GradeObj {
    private Grade grade;
    private double Percentage;
    public GradeObj(Grade grade, double percentage) {
        this.grade = grade;
        this.Percentage = percentage;
    }
    public Grade getGrade() {
        return grade;
    }
    public double getPercentage() {
        return Percentage;
    }
    public void setGrade(Grade grade) {
        this.grade = grade;
    }
    public void setPercentage(double percentage) {
        this.Percentage = percentage;
    }
}