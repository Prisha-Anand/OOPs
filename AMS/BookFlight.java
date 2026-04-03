package AMS;

import java.util.HashMap;

public class BookFlight extends Flights {
    private Passenger pax;

    public BookFlight(Passenger pax){
        this.pax=pax;
    }

    public void book(String source,String dest,String date,Seat seat,Anc anc){
        Flight flight = new Flight();
        for(Flight f:h.values()){
            if(f.getSource().matches(source) && f.getDestination().matches(dest)){
                flight = f;
                break;
            }
        }
        if(pay(seat,anc,flight)){
            flight.setSeats(flight.getSeats()-1);
        }
    }
    public boolean pay(Seat seat,Anc anc,Flight flight){
        double price = flight.getPrice(seat);
        double anc_p = anc.getPrice();
        double tot = price + anc_p;
        System.out.println("deducting"+tot+"from account");
        Payment p = new Payment(pax);
        p.setAmount(tot);
        return p.deduct();
    }
}
