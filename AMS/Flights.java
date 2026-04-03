package AMS;

import java.util.HashMap;

abstract class Flights {
    protected HashMap<String,Flight> h;
    public HashMap<String,Flight> getMap(){
        return this.h;
    }
}
