package AMS;

public enum Anc {
    SEATS(200),
    LEG(200),
    FOOD_VEG(100),
    FOOD_NON(200);

    private double price;

    private Anc(double price){
        this.price=price;
    }
    public double getPrice(){
        return this.price;
    }
}
