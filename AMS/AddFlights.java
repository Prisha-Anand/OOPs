package AMS;

import java.util.HashMap;

public class AddFlights extends Flights {
    public void add(Flight flight){
        h.put(flight.getFlightID(),flight);
    }

}
