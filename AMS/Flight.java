package  AMS;
import java.util.*;
class Flight{
    private String FlightID;
    private Type type;
    private Journey journey;
    private int seats;
    private double baseFare;
    public Flight(){
        this.seats=type.getPax();
    }
    public void setFare(double val){
        this.baseFare=val;
    }
    public String getFlightID(){
        return this.FlightID;
    }
    public String getSource(){
        return journey.getS();
    }
    public String getDestination(){
        return journey.getDest();
    }
    public int getSeats(){
        return this.seats;
    }
    public void setSeats(int count){
        this.seats=count;
    }
    public double getPrice(Seat seat){
        switch(seat){
            case Seat.ECONOMY :
            return baseFare;

            case Seat.BUSINESS :
            return baseFare*2;

            case Seat.ELITE :
            return baseFare*2.5;

            default:
            return 0;
        }
    }
}